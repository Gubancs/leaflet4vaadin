import 'leaflet-draw';
import 'leaflet-draw/dist/leaflet.draw.css';

// Leaflet.draw edits features in a dedicated group. Keep only the latest sketch
// to match the one-drawing contract shared with the lightweight editor.
export function mountDrawToolbar(L, map, limit, changed) {
  const group = L.featureGroup().addTo(map);
  const control = new L.Control.Draw({
    draw: {circle:false, circlemarker:false, marker:false,
      // Leaflet.draw #1026 uses an undeclared variable in readableArea under strict mode.
      // Keep geometry editing and server-side measurements independent of that tooltip.
      rectangle:{showArea:false}, polyline:{maxPoints:limit},
      polygon:{maxPoints:limit,allowIntersection:false,showArea:false}},
    edit: {featureGroup:group}
  }).addTo(map);
  let busy = false;
  const start = () => { busy = true; };
  const stop = () => { busy = false; };
  let saved;
  const accept = layer => {
    const polygon = layer instanceof L.Polygon;
    const points = polygon ? layer.getLatLngs()[0] : layer.getLatLngs();
    if (points.length > limit) {
      if (group.hasLayer(layer)) layer.setLatLngs(saved);
      map.fire('drawinglimit', {limit});
      return;
    }
    saved = points.map(p => L.latLng(p.lat,p.lng));
    group.clearLayers().addLayer(layer);
    changed(polygon ? 'POLYGON' : 'LINE', points);
  };
  const events = {
    'draw:created': e => accept(e.layer),
    'draw:edited': e => e.layers.eachLayer(accept),
    'draw:deleted': () => { if (!group.getLayers().length) changed('CLEAR', []); },
    'draw:drawstart': start, 'draw:editstart': start, 'draw:deletestart': start,
    'draw:drawstop': stop, 'draw:editstop': stop, 'draw:deletestop': stop
  };
  map.on(events);
  return {
    active: () => busy,
    remove() {
      map.off(events);
      control.remove();
      group.remove();
    }
  };
}
