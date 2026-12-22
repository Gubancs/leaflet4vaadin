// Optional Leaflet controls. Each map owns its controls, event subscriptions and sketch.
export function createMapTools(L, map, element, options, layers, revision) {
  const box = L.DomUtil.create('div', 'l4v-tools');
  const menu = L.DomUtil.create('div', 'l4v-actions', map.getContainer());
  const control = new L.Control({position: 'topleft'});
  const sketch = new L.LayerGroup().addTo(map);
  const buttons = (root, label, action) => {
    const button = L.DomUtil.create('button', '', root);
    button.type = 'button';
    button.textContent = label;
    button.onclick = action;
    return button;
  };
  for (const root of [box, menu]) {
    L.DomEvent.disableClickPropagation(root);
    L.DomEvent.disableScrollPropagation(root);
    L.DomEvent.on(root, 'keydown', L.DomEvent.stopPropagation);
  }
  control.onAdd = () => box;
  control.addTo(map);
  let mode, editing = false, points = [], results, refresh, shape;
  const close = () => {
    menu.hidden = true;
    results?.replaceChildren();
  };
  close();
  const escape = e => {
    if (e.key === 'Escape') {
      close();
      map.getContainer().focus();
    }
  };
  box.onkeydown = menu.onkeydown = escape;

  if (options.search) {
    const input = L.DomUtil.create('input', '', box);
    input.type = 'search';
    input.setAttribute('aria-label', input.placeholder = 'Find a marker');
    results = L.DomUtil.create('div', 'l4v-results', box);
    const normalize = s => s.normalize('NFD').replace(/\p{M}/gu,'').toLowerCase().trim();
    input.oninput = () => {
      close();
      const query = normalize(input.value);
      if (!query) return;
      for (const [id, layer] of layers) {
        const name = layer.options?.title;
        if (!(layer instanceof L.Marker) || !map.hasLayer(layer) || !name || !normalize(name).includes(query)) continue;
        buttons(results, name, () => {
          close();
          input.value = '';
          if (layers.get(id) !== layer || !map.hasLayer(layer)) return;
          map.panTo(layer.getLatLng(), {animate:false});
          element.showPopup(id);
          layer.getElement()?.focus({preventScroll:true});
        });
        if (results.childElementCount === 6) break;
      }
      if (!results.childElementCount) results.textContent = 'No matching markers';
    };
    input.onkeydown = e => {
      if (e.key === 'Enter') results.querySelector('button')?.click();
      if (e.key === 'ArrowDown') { e.preventDefault(); results.querySelector('button')?.focus(); }
    };
  }

  function context({detail:{type,id,lat,lng}}) {
    if (type !== 'CONTEXT_MENU' || !Object.keys(options.actions).length) return;
    close();
    menu.replaceChildren();
    for (const [key,label] of Object.entries(options.actions)) {
      buttons(menu, label, () => {
        close();
        element.$server?.runContextAction(key, id ?? '', lat, lng, revision());
        element.dispatchEvent(new CustomEvent('leaflet-action',{detail:{key,label,id,lat,lng}}));
      });
    }
    const p = map.latLngToContainerPoint([lat,lng]);
    menu.hidden = false;
    menu.style.left = Math.max(0, Math.min(p.x, map.getSize().x - menu.offsetWidth)) + 'px';
    menu.style.top = Math.max(0, Math.min(p.y, map.getSize().y - menu.offsetHeight)) + 'px';
    menu.firstChild.focus({preventScroll:true});
  }
  function report(kind) {
    const coordinates = points.map(p => [p.lat, p.lng]);
    element.$server?.reportDrawing(kind, JSON.stringify(coordinates), revision());
    element.dispatchEvent(new CustomEvent('leaflet-drawing',{detail:{kind, coordinates}}));
  }
  function addPoint({latlng}) {
    close();
    if (!editing || points.length >= options.limit) return;
    points.push(latlng);
    refresh();
  }
  let toolbar, removed = false;
  if (options.toolbar) {
    if (!options.search) box.hidden = true;
    import('./draw-toolbar.js').then(({mountDrawToolbar}) => {
      if (!removed) toolbar = mountDrawToolbar(L, map, options.limit, (kind, path) => {
        points = path;
        report(kind);
      });
    }).catch(error => {
      if (!removed) {
        box.hidden = false;
        box.append('Drawing tools could not load');
        element.dispatchEvent(new CustomEvent('leaflet-tool-error', {detail:error}));
      }
    });
  } else if (options.draw) {
    const bar = L.DomUtil.create('div', 'l4v-draw', box);
    const start = kind => { mode = kind; editing = true; refresh(); };
    const line = buttons(bar, 'Line', () => start('LINE'));
    const polygon = buttons(bar, 'Polygon', () => start('POLYGON'));
    const undo = buttons(bar, 'Undo', () => { points.pop(); refresh(); });
    const done = buttons(bar, 'Finish', () => { editing = false; refresh(); report(mode); });
    const clear = buttons(bar, 'Clear', () => {
      editing = false; mode = undefined; points = []; refresh(); report('CLEAR');
    });
    const distance = L.DomUtil.create('output', '', box);
    const redraw = () => {
      shape.setLatLngs(points);
      const path = mode === 'POLYGON' && points.length >= 3 ? [...points, points[0]] : points;
      const metres = path.slice(1).reduce((sum,point,i) => sum + map.distance(path[i],point), 0);
      distance.textContent = points.length + ' points · ' + (metres < 1000 ? Math.round(metres)+' m' : (metres / 1000).toFixed(2)+' km');
      if (points.length === options.limit) distance.textContent += ' · Limit reached';
    };
    refresh = () => {
      sketch.clearLayers();
      line.hidden = polygon.hidden = !!mode;
      done.hidden = undo.hidden = !editing;
      undo.disabled = points.length === 0;
      done.disabled = points.length < (mode === 'LINE' ? 2 : 3);
      clear.hidden = distance.hidden = !mode;
      if (!mode) return;
      shape = new (mode === 'POLYGON' ? L.Polygon : L.Polyline)([], {color:'#00775b',interactive:false}).addTo(sketch);
      redraw();
      points.forEach((point,i) => {
        const pin = new L.Marker(point, {icon:new L.DivIcon({className:'l4v-vertex',iconSize:[18,18]}),
          draggable:true, title:'Move vertex '+(i+1)}).addTo(sketch);
        pin.on('drag', () => { points[i] = pin.getLatLng(); redraw(); });
        pin.on('dragend', () => { if (!editing) report(mode); });
      });
    };
    refresh();
  }
  element.addEventListener('leaflet-event', context);
  map.on('click', addPoint).on('movestart', close);
  return {
    drawing: () => editing || toolbar?.active(),
    remove() {
      removed = true;
      toolbar?.remove();
      element.removeEventListener('leaflet-event', context);
      map.off('click', addPoint).off('movestart', close);
      sketch.remove();
      control.remove();
      menu.remove();
    }
  };
}
