# Community feedback for 1.0

Review snapshot, 21 December 2026. The review covered [16 open and 15 closed issues](https://github.com/Gubancs/leaflet4vaadin/issues?q=is%3Aissue), related pull requests, the [playground tracker](https://github.com/Gubancs/leaflet4vaadin-demo/issues) and 47 posts in the [Vaadin Directory discussion](https://vaadin.com/directory/component/leaflet4vaadin). This document records implementation and test status. See the linked reports for their current status.

## Add-on reports reviewed

| Report | Change in this branch | Verification or remaining work |
| --- | --- | --- |
| [#44](https://github.com/Gubancs/leaflet4vaadin/issues/44), [#20](https://github.com/Gubancs/leaflet4vaadin/issues/20) | Replaced the Polymer connector with an ES module that defines `leaflet-map` and upgrades properties set before registration. | Module packaging and DOM lifecycle tested. The production Vaadin 25 Chromium and WebKit suites passed. |
| [#43](https://github.com/Gubancs/leaflet4vaadin/issues/43) | Declared Leaflet 1.9.4 and MarkerCluster 1.5.3 through Flow. | Flow detected the npm coordinates. The production build installed the pinned versions and exercised 300 clustered points. |
| [#33](https://github.com/Gubancs/leaflet4vaadin/issues/33) | Split `openPopup` and `closePopup` and queue opens until the layer exists. | The DOM test opens two distinct landmarks by tap-style click and ID. |
| [#32](https://github.com/Gubancs/leaflet4vaadin/issues/32), [#16](https://github.com/Gubancs/leaflet4vaadin/issues/16) | Bounds grow on every edge from the first actual point. Multipart geometry includes every ring. | Geometry tests cover negative coordinates, bounds merging and a European multipolygon excluding the origin. |
| [#31](https://github.com/Gubancs/leaflet4vaadin/issues/31) | Read and write `alt` and preserve altitude when a pin is dragged. | Coordinate serialization and drag regression tests. |
| [#30](https://github.com/Gubancs/leaflet4vaadin/issues/30), [#24](https://github.com/Gubancs/leaflet4vaadin/issues/24) | Isolated the stacking context on the map host. The playground uses a native modal dialog. | CSS packaging checked. The editor suite opens an AppLayout drawer and a real Vaadin Dialog in Chromium and mobile WebKit. |
| [#29](https://github.com/Gubancs/leaflet4vaadin/issues/29), [#19](https://github.com/Gubancs/leaflet4vaadin/issues/19) | Default markers use styled elements. Use an application-relative or HTTPS `Icon` for custom PNG and SVG. | Default pins rendered. Java tests cover custom marker and GeoJSON image configuration. |
| [#26](https://github.com/Gubancs/leaflet4vaadin/issues/26) | Listen to `CONTEXT_MENU` with coordinates and the originating layer. | Register menu commands with `addContextAction`. The client sends an action ID and coordinates. Java rejects removed IDs and stale views. |
| [#25](https://github.com/Gubancs/leaflet4vaadin/issues/25) | `map.bindPopup(marker, component)` keeps the component attached to Flow until unbound or removed. | Java ownership and DOM open, close and Escape tested separately. A server-side button in the live editor popup opens a Dialog with the selected coordinates. |
| [#22](https://github.com/Gubancs/leaflet4vaadin/issues/22) | Use typed `LAYER_ADD` and `LAYER_REMOVE` events. | Server origin, identity and duplicate registration cases tested. |
| [#14](https://github.com/Gubancs/leaflet4vaadin/issues/14) | Call `setLeafletDrawEnabled(true)` to load the Leaflet.draw toolbar on demand. | The built-in line and polygon editor returns validated vertices, distances and GeoJSON via `onDrawing`. |
| [#8](https://github.com/Gubancs/leaflet4vaadin/issues/8) | Standard Leaflet interactions and a touch-enabled WebKit test for marker taps and pin creation. | The WebKit touch checks passed. Physical iPhone and iPad coverage remains outside CI. |

## Previously closed reports and pull requests

| Reports | How 1.0 handles them |
| --- | --- |
| [#34](https://github.com/Gubancs/leaflet4vaadin/issues/34), [#2](https://github.com/Gubancs/leaflet4vaadin/issues/2), [#5](https://github.com/Gubancs/leaflet4vaadin/issues/5) | Public Flow APIs and JSON strings replace internal serialization. Production CI uses an executable JAR. Legacy Vaadin 15 and external WAR deployments are outside this matrix. |
| [#27](https://github.com/Gubancs/leaflet4vaadin/issues/27), [#15](https://github.com/Gubancs/leaflet4vaadin/issues/15) | Permanent tooltip classes, pin labels and colors, custom icons and Flow content cover common styling cases. Raw HTML marker labels are intentionally excluded. |
| [#13](https://github.com/Gubancs/leaflet4vaadin/issues/13), [#7](https://github.com/Gubancs/leaflet4vaadin/issues/7) | View revisions discard stale updates. Maps wait for a nonzero layout size and observe resizing. |
| [#12](https://github.com/Gubancs/leaflet4vaadin/issues/12), [#11](https://github.com/Gubancs/leaflet4vaadin/issues/11), [#10](https://github.com/Gubancs/leaflet4vaadin/issues/10), [#9](https://github.com/Gubancs/leaflet4vaadin/issues/9), [#6](https://github.com/Gubancs/leaflet4vaadin/issues/6) | Fullscreen, heatmaps, layer controls, clusters and tile overlays are available. Fullscreen depends on browser support. |
| [#3](https://github.com/Gubancs/leaflet4vaadin/issues/3), [#1](https://github.com/Gubancs/leaflet4vaadin/issues/1), [#17](https://github.com/Gubancs/leaflet4vaadin/issues/17) | Packaged CSS, theme variables and a rewritten installation example. |
| [PR 4](https://github.com/Gubancs/leaflet4vaadin/pull/4) | Read the current zoom and associate serializable user data with a marker on the server. |
| [PR 46](https://github.com/Gubancs/leaflet4vaadin/pull/46) | The obsolete direct logging test dependency and its configuration have been removed. |

The demo tracker had no reported issues at review time. Its earlier [dependency PR 2](https://github.com/Gubancs/leaflet4vaadin-demo/pull/2) and [PR 4](https://github.com/Gubancs/leaflet4vaadin-demo/pull/4) target earlier platform generations. The new demo follows the add-on's Vaadin 25 target.

## Directory and forum requests

| Conversation | Result |
| --- | --- |
| [WMS layers](https://vaadin.com/forum/t/176945) | Added `WmsLayer`. A DOM test inspects the generated 1.3.0 tile URL for the qualified layer name, version and CRS. A live provider is outside the test. |
| [Vaadin 24](https://vaadin.com/forum/t/176944) | Added 24.x compatibility jobs alongside the 25.x target. |
| [Directions](https://vaadin.com/forum/t/176943) | The walk example renders a supplied route with a cased polyline. Obtaining directions from a routing provider remains the application's responsibility. |
| [Permanent tooltips and altitude](https://vaadin.com/forum/t/176942), [popup](https://vaadin.com/forum/t/176941) | The route uses named permanent tooltips. Popups support safe text or a Flow component. |
| [GeoJSON icons](https://vaadin.com/forum/t/176940) | `GeoJSON.setIcon` supplies the image for point features. |
| [Empty bounds](https://vaadin.com/forum/t/176938) | Public no-argument constructor, explicit empty state and tests for the first extension. |
| [Localization and KMZ](https://vaadin.com/forum/t/176937) | `LeafletI18n` now supplies per-map labels without a missing JSON resource. The bounded KMZ reader loads the original five-city sample. See [import limits](MIGRATION.md). |

## Reproduce the checks

Run `mvn clean verify -Pdirectory` and `python3 scripts/check-directory.py` in the add-on. The Java suites include `MapToolsTest`, `CommunityRegressionTest`, `GeometryTest`, `KmzLayerTest`, `LayerTest` and `LeafletMapTest`. See the [demo repository](https://github.com/Gubancs/leaflet4vaadin-demo) for the Java-generated DOM fixture and production browser checks. Run those checks against the same add-on revision before marking device or bundling reports resolved.
