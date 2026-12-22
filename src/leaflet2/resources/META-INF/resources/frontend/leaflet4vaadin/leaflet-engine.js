import * as Leaflet from 'leaflet';
import 'leaflet/dist/leaflet.css';

// Use a plain object for optional 1.x plugin checks, without installing window.L.
export const L = {...Leaflet};
