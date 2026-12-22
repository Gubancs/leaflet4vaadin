# Vaadin Directory publication

## Leaflet4Vaadin

**Short description**

Interactive Leaflet maps for Vaadin Flow. Add draggable markers, Flow popups, GeoJSON, WMS, clusters and heatmaps in Java.

**Description**

Start with a location and a marker. Bind a Vaadin component to show the selected record, listen for a drag to update its coordinates, or fit the map to a collection of places. Keep your application data on the server and use ordinary Flow listeners for map interactions.

Combine your own XYZ tiles or a local illustration with WMS overlays, GeoJSON features, KMZ placemarks and vector shapes. Import GPX data, measure disconnected tracks, display a heading or place a video on the map. Add a legend and a live coordinate readout. Switch on a layer selector, localize the controls and keep the map responsive when the surrounding layout changes.

Search visible markers by name, connect a cached ArcGIS MapServer, customize marker clusters, draw a line or polygon and drag its vertices. Read distances and GeoJSON from Java, or bind custom actions to the map’s context menu.

The Budapest playground has six examples with Java snippets. Follow a five-stop walk along the Danube, drop a pin, compare a sample boundary with 220 m circles, or explore the same 300 observations as clusters and a heatmap. The illustrated basemap works without a tile service. OpenStreetMap is an optional alternative.

**Example**

```java
var map = new LeafletMap();
var parliament = new LatLng(47.5072, 19.0457);
map.setBaseUrl(TileLayer.OPEN_STREET_MAP);
map.setView(parliament, 15);
var pin = new Marker(parliament);
pin.setTitle("Parliament");
pin.bindPopup("Budapest, Hungary");
map.addLayer(pin);
add(map);
```

## Release notes for 1.1.0

- Added GPX import, segmented polylines, video overlays, marker rotation, legends and live coordinates.
- The Directory artifact keeps Leaflet 1.9.4 and all existing integrations. A separate experimental build for Leaflet 2 is available from source.

## Release notes for 1.0.0

- Rebuilt the Flow integration with a native custom element and bundled frontend styles.
- Integrated the Leaflet.draw toolbar, cached ArcGIS tiles and adjustable marker cluster badges.
- Added marker search, custom context actions and an editable measuring tool with GeoJSON output.
- Added component popups, server-only layer data, translated controls, WMS overlays and typed layer events.
- Corrected popup opening, altitude mapping, bounds expansion, multipolygon extents and permanent tooltips. Default pins no longer require application-hosted marker images.
- Updated the Leaflet and clustering dependencies. Maps observe layout changes and release their resources on detach.
- Breaking changes include immutable coordinates, explicit layer refresh, plain-text labels and stream-based KMZ imports. Review the migration guide before upgrading from 0.5.

## Listing fields

| Field | Value |
| --- | --- |
| Artifact | `com.vaadin:leaflet4vaadin:1.1.0` |
| Source | https://github.com/Gubancs/leaflet4vaadin |
| Examples | https://github.com/Gubancs/leaflet4vaadin-demo |
| Playground | https://leaflet4vaadin.gaborkokeny.com/playground |
| Drawing editor | https://leaflet4vaadin.gaborkokeny.com/editor |
| Release notes | https://leaflet4vaadin.gaborkokeny.com/#release-notes |
| Migration guide | https://github.com/Gubancs/leaflet4vaadin/blob/master/docs/MIGRATION.md |
| Bug reports | https://github.com/Gubancs/leaflet4vaadin/issues |
| Tags | leaflet, maps, GIS, GPX, GeoJSON, WMS, marker clustering, heatmap, Flow |
| Code license | Apache License 2.0 |

## Gallery captions

1. [Danube walk](gallery/route.jpg) — Five landmarks connected by a styled polyline.
2. [Castle Hill](gallery/geojson.jpg) — A GeoJSON polygon and three 220 m circles.
3. [Clustering](gallery/clusters.jpg) — 300 sample points grouped at city scale.
4. [Night heatmap](gallery/heat.jpg) — The same sample locations visualized as density.
5. [Drop a pin](gallery/markers.jpg) — Numbered, draggable markers on a local illustration.

## Maintainer checklist

These are map exports. Use the production demo's Playwright screenshots for full views of the UI.

1. Check both repositories' workflows on the release commits. Validate the public demo over HTTPS, including mobile navigation. Only select Vaadin versions verified in those runs.
2. Build with the default BOM using `mvn clean verify -Pdirectory` and run `python3 scripts/check-directory.py`. Use the default build artifact, never a compatibility job's archive.
3. Under the existing [Directory component](https://vaadin.com/directory/component/leaflet4vaadin), upload the verified ZIP as a new version. Review the metadata, links and gallery before publishing.
4. Verify the new version is downloadable in a clean Maven project via the Vaadin add-ons repository. Link the matching GitHub releases and remove candidate status from both READMEs.
