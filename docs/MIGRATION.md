# From Leaflet4Vaadin 0.5 to 1.0

This is a breaking rewrite. Existing applications should migrate one view at a time in a branch. Keep 0.5 for applications that still depend on the old Vaadin 14 component model. Use one version of the add-on per application.

## Upgrade in a small view first

1. Upgrade the host using the [Vaadin migration guide](https://vaadin.com/docs/latest/upgrading). Start a Vaadin 25 project on JDK 21 or later.
2. Use the [Vaadin add-ons repository](../README.md#try-it-locally) and set the Maven dependency version to `1.0.0`. Keep the existing `com.vaadin:leaflet4vaadin` coordinates.
3. Remove old Leaflet-specific Polymer imports and manual plugin scripts. The add-on supplies its ES module, styles and npm declarations. Rebuild the production frontend.
4. Set an explicit base layer and height. Application-relative paths such as `./images/pin.png` work under a context path. Avoid hard-coded paths to files inside `node_modules`.
5. Exercise navigation away and back, hidden tabs, dialogs, mobile taps, popup actions and production bundling before switching the rest of the views.

## API changes

| Earlier usage | 1.0 equivalent |
| --- | --- |
| Mutable coordinate objects | Create a `new LatLng(latitude, longitude, altitude)`. The third argument is optional. GeoJSON and KML store longitude first. |
| Mutable options after creation | Configure `DefaultMapOptions` before constructing `LeafletMap`. Use `setView`, `panTo`, `flyTo`, `setZoom` or `fitBounds` to change the view later. |
| Reading the last client position | `getCenter()` and `getZoom()` reflect accepted view events. After `fitBounds`, read the computed zoom in `whenReady` or `MOVE_END`. |
| Bounds initialized with placeholder corners | `new LatLngBounds()` then `extend(...)`. Supply at least one point before fitting or reading corners. |
| Per-property remote calls | Configure layers before adding. After changes to attached objects, call `map.refresh()` once. Groups have fixed membership. Replace a group to change its members. |
| Raw HTML in icons, tooltips or popups | Use `setLabel`, `setColor`, `new Icon("./images/pin.png", 32, 40)` or an unattached Flow component. Text is rendered literally. |
| Marker popup methods | `pin.bindPopup("Text")` before adding or `map.bindPopup(pin, component)` after adding. Call `map.openPopup(pin)` and `map.closePopup()` separately. |
| Per-class event listeners | `map.on(MapEvent.Type.LAYER_ADD, e -> ...)` and `map.onClick(...)` return a Flow `Registration`. Use `getLayer()` to identify the source. |
| Java objects attached to markers | `map.setLayerData(pin, key)` and `map.getLayerData(pin, String.class)`. Removing a layer clears its data and Flow popup. |
| JSON-backed labels | `map.setI18n(new LeafletI18n("Map", "Zoom in", "Zoom out", "Layers", "Fullscreen", "Details", "Close"))`. |
| KMZ plugin with an arbitrary URL | Pass an application-supplied `InputStream` to `new KmzLayer(stream)`. Parsing closes the stream. See limits below. |

### Overlays

```java
var options = new DefaultMapOptions();
options.setLayersControl(true);
options.setScaleControl(true);
var map = new LeafletMap(options);
var overlay = new WmsLayer(serviceUrl, "AA:AAB", providerName);
overlay.setName("Districts");
overlay.setVersion("1.3.0");
overlay.setOpacity(0.65);
map.addLayer(overlay);
```

Use a service that supports the map projection. The standard map uses EPSG:3857. Set the WMS layer name separately from the service URL. Supply plain text attribution for your source.

### Plugin integration

Register a listener on the map element before it initializes. The event fires again when a new Leaflet instance is created after reattachment.

```js
element.addEventListener('leaflet-ready', ({detail: {map, leaflet}}) => {
  const scale = leaflet.control.scale({imperial: false}).addTo(map);
  map.once('unload', () => scale.remove());
});
```

Application-owned plugins manage their own client state. Use an application-specific validated Flow callback to persist edits. Direct Leaflet layers do not appear in `map.getLayers()`.

## Scope of this release

KMZ supports placemark names, points, lines and polygons with inner rings. The reader selects the first KML in the first 128 entries, with a 2 MiB expanded read budget, a depth limit of 48 and up to 5,000 geometries. Embedded styles, icons, external resources and network links are ignored. Use trusted, size-limited inputs.

Canvas rendering for vectors is available via `setPreferCanvas(true)`. The old canvas image-marker plugin has no direct replacement. Drawing tools, custom context menus and routing engines remain separate integrations. See the [request log](COMMUNITY.md) for validation still needed.
