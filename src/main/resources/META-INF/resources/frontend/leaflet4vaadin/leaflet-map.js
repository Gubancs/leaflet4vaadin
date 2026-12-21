import L from 'leaflet';
import { createMapTools } from './map-tools.js';
import 'leaflet/dist/leaflet.css';
import 'leaflet.markercluster';
import 'leaflet.markercluster/dist/MarkerCluster.css';
import 'leaflet.markercluster/dist/MarkerCluster.Default.css';
import 'leaflet.heat';
import './leaflet-map.css';

function text(value) {
  const span = document.createElement('span');
  span.textContent = value;
  return span;
}

function imageIcon({url, width, height, anchorX, anchorY}) {
  return L.icon({iconUrl: url, iconSize: [width, height], iconAnchor: [anchorX, anchorY], popupAnchor: [0, -anchorY]});
}

function attribution(value) {
  if (value !== '© OpenStreetMap contributors') return text(value).innerHTML;
  return '© <a href="https://www.openstreetmap.org/copyright">OpenStreetMap contributors</a>';
}

function marker(spec) {
  const pin = text(spec.label);
  pin.style.backgroundColor = spec.color;
  const icon = spec.icon ? imageIcon(spec.icon) : L.divIcon({
    className: 'l4v-pin', html: pin, iconSize: [32, 32], iconAnchor: [16, 16], popupAnchor: [0, -18]
  });
  const result = L.marker(spec.point, {
    icon, title: spec.title, alt: spec.title, draggable: spec.draggable, opacity: spec.opacity
  });
  result.on('add', () => result.getElement()?.setAttribute('aria-label', spec.title));
  return result;
}

function vectorStyle(s) {
  const {color, weight, opacity, fillColor, fillOpacity, dashArray, interactive, radius} = s;
  return {color, weight, opacity, fillColor, fillOpacity, dashArray, interactive, radius, bubblingMouseEvents: false};
}

function cluster(spec, children) {
  const options = {showCoverageOnHover: false, maxClusterRadius: spec.clusterRadius ?? 80};
  if (spec.clusterColor) {
    options.iconCreateFunction = group => {
      const badge = text(String(group.getChildCount()));
      badge.style.backgroundColor = spec.clusterColor;
      return L.divIcon({className: 'marker-cluster l4v-cluster', html: badge,
        iconSize: [spec.clusterSize, spec.clusterSize]});
    };
  }
  return L.markerClusterGroup(options).addLayers(children);
}

// Deliberately keep the wire protocol independent of JS constructor names.
const factories = {
  marker,
  circle: s => L.circle(s.point, vectorStyle(s)),
  circleMarker: s => L.circleMarker(s.point, vectorStyle(s)),
  polyline: s => L.polyline(s.points, vectorStyle(s)),
  polygon: s => L.polygon([s.points, ...s.holes], vectorStyle(s)),
  multiPolygon: s => L.polygon(s.rings.map(ring => [ring]), vectorStyle(s)),
  wms: s => L.tileLayer.wms(s.url, {
    layers: s.layers, styles: s.styles, version: s.version, format: s.format,
    transparent: s.transparent, attribution: attribution(s.attribution), opacity: s.opacity
  }),
  rectangle: s => L.rectangle(s.bounds, vectorStyle(s)),
  image: s => L.imageOverlay(s.url, s.bounds, {opacity: s.opacity}),
  tiles: s => L.tileLayer(s.url, {attribution: attribution(s.attribution), opacity: s.opacity}),
  geojson: s => L.geoJSON(JSON.parse(s.data), {
    style: () => vectorStyle(s),
    pointToLayer: (_, point) => s.icon ? L.marker(point, {icon: imageIcon(s.icon)}) : L.circleMarker(point, {...vectorStyle(s), radius: 7})
  }),
  heat: s => L.heatLayer(s.points.map(p => [p.lat, p.lng, 1]), {radius: s.radius}),
  group: (_, children) => L.featureGroup(children),
  cluster
};

class LeafletMapElement extends HTMLElement {
  #tools;
  #options;
  #activeOptions;
  #config;
  #labels;
  #view;
  #scene = [];
  #tiles;
  #map;
  #observer;
  #frame;
  #base;
  #control;
  #entries = new Map();
  #lookup = new Map();
  #activeView;
  #activeTiles;
  #activeScene;
  #pendingPopup;
  #pendingLocate = false;
  #ready = false;
  #card;
  #dismiss = event => {
    if (event.key === 'Escape' || event.target.closest?.('[data-l4v-close]')) this.hidePopup();
  };

  set mapTools(value) { this.#options = JSON.parse(value); this.#schedule(); }
  set mapConfig(value) { this.#config = JSON.parse(value); this.#schedule(); }
  set mapLabels(value) { this.#labels = JSON.parse(value); this.#labelControls(); }
  set mapView(value) { this.#view = JSON.parse(value); this.#schedule(); }
  set mapLayers(value) { this.#scene = JSON.parse(value); this.#schedule(); }
  set baseTiles(value) { this.#tiles = JSON.parse(value); this.#schedule(); }

  connectedCallback() {
    // Flow can set properties before a lazy-loaded custom element is defined.
    for (const key of ['mapTools', 'mapConfig', 'mapLabels', 'mapView', 'mapLayers', 'baseTiles']) {
      if (Object.hasOwn(this, key)) {
        const value = this[key];
        delete this[key];
        this[key] = value;
      }
    }
    this.addEventListener('keydown', this.#dismiss);
    this.addEventListener('click', this.#dismiss);
    this.#observer = new ResizeObserver(() => this.resizeMap());
    this.#observer.observe(this);
    this.#schedule();
  }

  disconnectedCallback() {
    this.removeEventListener('keydown', this.#dismiss);
    this.removeEventListener('click', this.#dismiss);
    this.#observer?.disconnect();
    cancelAnimationFrame(this.#frame);
    this.#frame = undefined;
    if (this.#ready && this.#view === this.#activeView) {
      // Preserve the last user navigation when the same element is reattached.
      this.#view = {center:this.#map.getCenter(), zoom:this.#map.getZoom(), revision:this.#view.revision};
    }
    this.#ready = false;
    this.#hideCard();
    const host = this.#map?.getContainer();
    this.#tools?.remove();
    this.#tools = this.#activeOptions = undefined;
    this.#map?.remove().off();
    host?.remove();
    this.#map = this.#control = this.#base = undefined;
    this.#activeView = this.#activeTiles = this.#activeScene = undefined;
    this.#entries.clear();
    this.#lookup.clear();
  }

  #labelControls() {
    if (!this.#map || !this.#labels) return;
    const host = this.#map.getContainer();
    host.setAttribute('aria-label', this.#labels.map);
    for (const [selector, label] of Object.entries({
      '.leaflet-control-zoom-in': 'zoomIn', '.leaflet-control-zoom-out': 'zoomOut',
      '.leaflet-control-layers-toggle': 'layers', '.l4v-fullscreen': 'fullscreen',
      '.leaflet-popup-close-button': 'close'
    })) {
      const control = host.querySelector(selector);
      if (control) {
        control.title = this.#labels[label];
        control.setAttribute('aria-label', this.#labels[label]);
      }
    }
  }

  #schedule() {
    if (!this.isConnected || this.#frame !== undefined) return;
    this.#frame = requestAnimationFrame(() => {
      this.#frame = undefined;
      if (!this.#config || !this.#view || !this.clientWidth || !this.clientHeight) return;
      if (!this.#map) this.#initialize();
      this.#render();
    });
  }

  #initialize() {
    const host = L.DomUtil.create('div', 'l4v-surface', this);
    host.setAttribute('aria-label', this.getAttribute('aria-label') || 'Map');
    const map = this.#map = L.map(host, this.#config);
    if (this.#config.scaleControl) L.control.scale({imperial: false}).addTo(map);
    if (this.#config.layersControl) this.#control = L.control.layers().addTo(map);
    if (this.#config.fullScreenControl && document.fullscreenEnabled) {
      const control = new L.Control({position: 'topright'});
      control.onAdd = () => {
        const box = L.DomUtil.create('div', 'leaflet-bar');
        const button = L.DomUtil.create('button', 'l4v-fullscreen', box);
        button.type = 'button';
        button.title = button.ariaLabel = 'Toggle fullscreen';
        button.textContent = '⛶';
        L.DomEvent.disableClickPropagation(box);
        button.onclick = () => document.fullscreenElement ? document.exitFullscreen() : this.requestFullscreen();
        return box;
      };
      control.addTo(map);
    }
    for (const [name, type] of Object.entries({
      click: 'CLICK', dblclick: 'DOUBLE_CLICK', contextmenu: 'CONTEXT_MENU',
      moveend: 'MOVE_END', zoomend: 'ZOOM_END', locationfound: 'LOCATION', locationerror: 'LOCATION_ERROR'
    })) {
      map.on(name, e => this.#send(type, null, e.latlng));
    }
    map.on('click popupopen', () => this.#hideCard());
    map.on('popupopen', () => this.#labelControls());
    this.#labelControls();
    map.on('move zoom resize', () => this.#positionCard());
    map.on('overlayadd overlayremove', e => {
      const spec = this.#scene.find(s => this.#entries.get(s.id)?.layer === e.layer);
      if (spec && spec.visible !== (e.type === 'overlayadd')) {
        spec.visible = e.type === 'overlayadd';
        this.#send(spec.visible ? 'SHOW' : 'HIDE', spec.id);
      }
    });
  }

  #send(type, id, point) {
    if (!this.isConnected || !this.#ready) return;
    if (type === 'CLICK' && this.#tools?.drawing()) return;
    const {lat, lng} = point ?? this.#map.getCenter();
    const zoom = this.#map.getZoom();
    this.dispatchEvent(new CustomEvent('leaflet-event', {bubbles: true, detail: {type, id, lat, lng, zoom}}));
    this.$server?.report(type, id ?? "", lat, lng, zoom, this.#activeView.revision);
  }

  #make(spec, ids) {
    const children = spec.children?.filter(child => child.visible).map(child => this.#make(child, ids));
    const layer = factories[spec.type](spec, children);
    ids.push(spec.id);
    this.#lookup.set(spec.id, layer);
    if (spec.tooltip) layer.bindTooltip(text(spec.tooltip), {
      permanent: spec.permanent, className: spec.tooltipClass, direction: 'top', offset: [0, -14]
    });
    if (spec.popup) {
      layer.bindPopup(text(spec.popup));
      layer.on('popupopen', e => this.#send('POPUP_OPEN', spec.id, e.popup.getLatLng()));
      layer.on('popupclose', e => this.#send('POPUP_CLOSE', spec.id, e.popup.getLatLng()));
    }
    if (spec.type === 'marker') {
      layer.on('click', () => this.#openCard(spec.id, layer));
      layer.on('remove', () => {
        if (this.#card?.id === spec.id) this.#hideCard();
      });
    }
    if (spec.draggable) layer.on('dragend', () => this.#send('DRAG_END', spec.id, layer.getLatLng()));
    if (spec.type === 'tiles' || spec.type === 'wms') layer.once('tileerror', () => this.#send('TILE_ERROR', spec.id));
    if (!spec.children) {
      for (const [name, type] of [['click', 'CLICK'], ['dblclick', 'DOUBLE_CLICK'], ['contextmenu', 'CONTEXT_MENU']]) {
        layer.on(name, e => this.#send(type, spec.id, e.latlng));
      }
    }
    return layer;
  }

  #syncLayers() {
    const next = new Map(this.#scene.map(spec => [spec.id, JSON.stringify(spec)]));
    for (const [id, entry] of this.#entries) {
      if (next.get(id) === entry.key) continue;
      this.#entries.delete(id);
      this.#control?.removeLayer(entry.layer);
      entry.layer.remove();
      entry.ids.forEach(child => this.#lookup.delete(child));
    }
    for (const spec of this.#scene) {
      if (this.#entries.has(spec.id)) continue;
      const ids = [];
      const layer = this.#make(spec, ids);
      this.#entries.set(spec.id, {key: next.get(spec.id), layer, ids});
      if (spec.visible) layer.addTo(this.#map);
      if (spec.name) this.#control?.addOverlay(layer, text(spec.name).innerHTML);
    }
    this.#activeScene = this.#scene;
  }

  #render() {
    const map = this.#map;
    if (this.#activeView !== this.#view) {
      const {bounds, padding, center, zoom, animate} = this.#view;
      if (this.#ready) map.stop();
      this.#activeView = this.#view;
      if (bounds) map.fitBounds(bounds, {padding: [padding, padding], animate: false});
      else if (animate && this.#ready && !matchMedia('(prefers-reduced-motion: reduce)').matches) map.flyTo(center, zoom);
      else map.setView(center, zoom, {animate: false});
    }
    if (this.#tiles !== this.#activeTiles) {
      this.#base?.remove();
      this.#base = this.#tiles ? factories.tiles(this.#tiles).addTo(map).bringToBack() : undefined;
      this.#base?.once('tileerror', () => this.#send('TILE_ERROR', null));
      this.#activeTiles = this.#tiles;
    }
    if (this.#scene !== this.#activeScene) this.#syncLayers();
    if (this.#activeOptions !== this.#options) {
      this.#tools?.remove();
      this.#tools = undefined;
      const opts = this.#activeOptions = this.#options;
      if (opts && (opts.search || opts.draw || Object.keys(opts.actions).length)) {
        this.#tools = createMapTools(L, map, this, opts, this.#lookup, () => this.#activeView.revision);
      }
    }
    if (!this.#ready) {
      this.#ready = true;
      this.#send('READY', null);
      this.dispatchEvent(new CustomEvent('leaflet-ready', {detail: {map, leaflet: L}}));
    }
    if (this.#pendingPopup) {
      const target = this.#lookup.get(this.#pendingPopup);
      if (target && !this.#openCard(this.#pendingPopup, target)) target.openPopup();
    }
    this.#pendingPopup = undefined;
    if (this.#pendingLocate) map.locate({setView: true, maxZoom: 16});
    this.#pendingLocate = false;
  }

  #openCard(id, layer) {
    const node = Array.from(this.children).find(child => child.dataset.popupFor === id);
    if (!node || !layer.getLatLng) return false;
    this.hidePopup();
    this.#card = {id, layer, node};
    node.setAttribute('data-open', '');
    this.#positionCard();
    this.#send('POPUP_OPEN', id, layer.getLatLng());
    return true;
  }

  #positionCard() {
    if (!this.#card) return;
    const {node, layer} = this.#card;
    const {x, y} = this.#map.latLngToContainerPoint(layer.getLatLng());
    const half = node.offsetWidth / 2 + 6;
    node.style.left = Math.max(half, Math.min(this.clientWidth - half, x)) + 'px';
    const below = y < node.offsetHeight + 24;
    node.style.top = (below ? y + 22 : y - 22) + 'px';
    node.style.transform = below ? 'translateX(-50%)' : 'translate(-50%, -100%)';
  }

  #hideCard() {
    if (!this.#card) return;
    const {node, id, layer} = this.#card;
    node.removeAttribute('data-open');
    this.#card = undefined;
    this.#send('POPUP_CLOSE', id, layer.getLatLng());
  }

  hidePopup() {
    this.#pendingPopup = undefined;
    this.#hideCard();
    this.#map?.closePopup();
  }
  showPopup(id) { this.#pendingPopup = id; this.#schedule(); }
  locateUser() { this.#pendingLocate = true; this.#schedule(); }
  resizeMap() {
    if (this.clientWidth && this.clientHeight) {
      this.#map?.invalidateSize({pan: false, debounceMoveend: true});
      this.#schedule();
    }
  }
}

if (!customElements.get('leaflet-map')) customElements.define('leaflet-map', LeafletMapElement);
