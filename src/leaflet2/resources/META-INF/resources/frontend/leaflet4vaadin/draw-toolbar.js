// Guard against incompatible or stale client state. Java rejects this option before rendering.
export function mountDrawToolbar() {
  throw new Error('Leaflet.draw requires Leaflet 1.9.4. Use the built-in editor.');
}
