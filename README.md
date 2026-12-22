<div align="center">

# Leaflet4Vaadin

**Interactive Leaflet maps for Vaadin Flow, built in Java**

[![Build status](https://github.com/Gubancs/leaflet4vaadin/actions/workflows/verify.yml/badge.svg?branch=master)](https://github.com/Gubancs/leaflet4vaadin/actions/workflows/verify.yml)
[![Flow](https://img.shields.io/badge/Vaadin_Flow-24_%7C_25-006fbe)](https://vaadin.com/directory/component/leaflet4vaadin)
[![Leaflet](https://img.shields.io/badge/Leaflet-1.9.4-00775b)](https://leafletjs.com/)
[![License](https://img.shields.io/badge/License-Apache_2.0-374c5b)](LICENSE)
[![Sponsor](https://img.shields.io/badge/♡_Sponsor-Leaflet4Vaadin-b63a61)](https://leaflet4vaadin.gaborkokeny.com/#sponsor)

[**Open Vaadin demo**](https://leaflet4vaadin.gaborkokeny.com/playground) · [**Drawing editor**](https://leaflet4vaadin.gaborkokeny.com/editor) · [Java examples](https://leaflet4vaadin.gaborkokeny.com/) · [Quickstart](#try-it-locally) · [Release notes](https://leaflet4vaadin.gaborkokeny.com/#release-notes) · [Migration guide](docs/MIGRATION.md) · [Vaadin Directory](https://vaadin.com/directory/component/leaflet4vaadin)

</div>

Build a field survey, a service-area editor or a map of customer locations. Display a Flow form inside a marker, capture a route as GeoJSON and keep business identifiers on the server.

[![Walk through Budapest on a detailed illustrated map with five interactive landmarks](docs/gallery/route.jpg)](https://leaflet4vaadin.gaborkokeny.com/#route)

## Explore six interactive examples

Each map includes a short snippet and a complete Java view you can copy or download. The illustrated basemap runs without an API key.

| Try it | What to do | Java API |
| --- | --- | --- |
| [Walking route](https://leaflet4vaadin.gaborkokeny.com/#route) | Select the numbered stops along the Danube. | `Polyline`, permanent tooltips |
| [Markers](https://leaflet4vaadin.gaborkokeny.com/#markers) | Place a pin and drag it to its new location. | `onClick`, `DRAG_END` |
| [GeoJSON](https://leaflet4vaadin.gaborkokeny.com/#geojson) | Compare a district outline with three 220 m circles. | `GeoJSON`, `Circle` |
| [Clusters](https://leaflet4vaadin.gaborkokeny.com/#clusters) | Zoom into 300 observations grouped by proximity. | `MarkerClusterGroup` |
| [Map tools](https://leaflet4vaadin.gaborkokeny.com/#tools) | Search for Castle, draw a polygon and edit its perimeter. | `onDrawing`, `addContextAction` |
| [Heatmap](https://leaflet4vaadin.gaborkokeny.com/#heat) | See how the same observations form hotspots. | `HeatLayer` |

> [**1.0.0**](https://github.com/Gubancs/leaflet4vaadin/releases/tag/v1.0.0) · The Java API has breaking changes. Follow the [0.5 migration steps](docs/MIGRATION.md) and check the [Directory listing](https://vaadin.com/directory/component/leaflet4vaadin) for published artifacts.

## 1.1 beta for Leaflet 2

[**1.1.0-beta.1**](https://github.com/Gubancs/leaflet4vaadin/releases/tag/v1.1.0-beta.1) targets **Leaflet 2.0.0-beta.6**. Pin `com.vaadin:leaflet4vaadin:1.1.0-beta.1` in your application and rebuild its frontend. For a source build, run `mvn clean install -Pleaflet2`. See [choosing an engine](docs/LEAFLET2.md) for a complete example.

The [stable 1.0.0 release](#try-it-locally) uses Leaflet 1.9.4. Keep that version if you need MarkerCluster, Leaflet.heat or Leaflet.draw. The beta includes the built-in drawing editor, local search and context actions. To use the 1.1 APIs with the older engine, build this branch locally with `mvn clean install`.

### Plot a recorded trip

```java
// Inside a method that handles IOException. GpxLayer closes the input stream.
var trip = new GpxLayer(Files.newInputStream(Path.of("ride.gpx")));
map.addLayer(trip);
map.fitBounds(trip.getBounds());
map.setCoordinateControl(new CoordinateControl(5));
map.setLegend(new Legend("Ride", new Legend.Entry("GPS track", "#006cfa")));
double metres = trip.length();
```

`plugins.gpx.GpxLayer` accepts GPX 1.0, 1.1 and unqualified GPX. It reads waypoint names and elevations, routes and multi-segment tracks. Each route or track becomes a `layer.vectors.MultiPolyline`. Gaps contribute no distance. A segment needs two points. A file with no drawable geometry raises `IOException`. The reader rejects DTDs and limits input to 2 MiB, 50,000 points and 5,000 layers. It ignores external links, timestamps and extensions.

### Show a heading and a video overlay

```java
var start = new LatLng(47.489, 19.040);
var end = new LatLng(47.498, 19.055);
var vehicle = new Marker(start);
vehicle.setLabel("↑");
vehicle.setRotation(55);
var clip = new VideoOverlay(List.of("/radar.webm", "/radar.mp4"),
        new LatLngBounds(start, end));
clip.setOpacity(0.7);
map.addLayers(clip, vehicle);
```

Use `layer.raster.VideoOverlay` for video aligned to geographic bounds. Video starts paused and muted, loops and shows native controls by default. Call `map.refresh()` after changing an attached layer. Headings are clockwise degrees. The controls in `control` can be removed with `map.setLegend(null)` and `map.setCoordinateControl(null)`. Pointer movement stays in the browser. The readout shows the map centre during keyboard navigation and accepts zero to eight decimal places.

## New in 1.0

- Native Flow component with responsive resizing, translated controls and support for light and dark themes.
- Editable sketches, a Leaflet.draw toolbar, local marker search and custom menu actions.
- Component popups and typed events for navigation, clicks, drag completion and layer changes.
- WMS, cached ArcGIS tiles, custom GeoJSON icons, marker cluster styling and KMZ import.
- Fixes for popup timing, missing marker images, drag altitude and bounds spanning multiple polygons.

[Community feedback](docs/COMMUNITY.md) · [Fork review](docs/FORKS.md) · [Demo source](https://github.com/Gubancs/leaflet4vaadin-demo)

## Try it locally

Use JDK 21, Maven 3.9+ and Node.js 26 for the Vaadin 25 demo. Merge the following repository and dependency into your application’s POM. Keep your existing Vaadin BOM. The [published POM](https://maven.vaadin.com/vaadin-addons/com/vaadin/leaflet4vaadin/1.0.0/leaflet4vaadin-1.0.0.pom) is available in the Vaadin add-ons repository.

```xml
<repositories>
  <repository>
    <id>vaadin-addons</id>
    <url>https://maven.vaadin.com/vaadin-addons</url>
  </repository>
</repositories>

<dependencies>
  <dependency>
    <groupId>com.vaadin</groupId>
    <artifactId>leaflet4vaadin</artifactId>
    <version>1.0.0</version>
  </dependency>
</dependencies>
```

For a ready-to-run example, download the JAR from the [playground release](https://github.com/Gubancs/leaflet4vaadin-demo/releases/latest), run it with Java 21 and visit [the local playground](http://localhost:8080/playground).

## A map in one view

```java
import com.vaadin.addon.leaflet4vaadin.LeafletMap;
import com.vaadin.addon.leaflet4vaadin.layer.raster.TileLayer;
import com.vaadin.addon.leaflet4vaadin.layer.ui.marker.Marker;
import com.vaadin.addon.leaflet4vaadin.types.LatLng;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.router.Route;

@Route("map")
public class MapView extends Div {
    public MapView() {
        var parliament = new LatLng(47.5072, 19.0457);
        var map = new LeafletMap();
        map.setHeight("60vh");
        map.setBaseUrl(TileLayer.OPEN_STREET_MAP);
        map.setView(parliament, 15);

        var pin = new Marker(parliament);
        pin.setTitle("Parliament");
        pin.setLabel("1");
        pin.bindTooltip("Budapest", true, "landmark");
        map.addLayer(pin);
        map.bindPopup(pin, new Span("Hungarian Parliament Building"));
        add(map);
    }
}
```

No base tiles are requested until you choose a provider. The example uses the public OpenStreetMap tile service. Check the [tile usage policy](https://operations.osmfoundation.org/policies/tiles/), keep attribution visible and choose a suitable provider for your traffic. For an offline background use an `ImageOverlay` with a local asset.

## Search, edit and measure

Enable the controls independently. Search matches visible marker titles locally. A long press or right-click opens your registered actions. Choose Line or Polygon, place points, finish and drag a handle to edit. The editor keeps one sketch of up to 512 vertices. Persist the result in your own listener if it should survive a reload.

```java
map.setMarkerSearch(true);
map.addContextAction("Centre here", event -> map.panTo(event.getLatLng()));
map.setDrawingEnabled(true);
map.onDrawing(event -> {
    var drawing = event.getDrawing();
    String geometry = drawing.toGeoJson();
    double metres = drawing.length();
});
```

A clear event returns an empty geometry collection. Treat coordinates as user input and check application-specific boundaries and permissions before saving. These controls use the Leaflet API directly.

### Use Leaflet.draw

For a traditional toolbar, replace `map.setDrawingEnabled(true)` with `map.setLeafletDrawEnabled(true)`. The Leaflet.draw module loads on demand. Draw a line, polygon or rectangle, then use Edit or Delete. The same listener receives the updated geometry. Rectangles are polygons. Enable one editor per map.

### Style clustered markers

```java
var group = new MarkerClusterGroup(
        new Marker(new LatLng(47.501, 19.041)),
        new Marker(new LatLng(47.502, 19.042)));
group.setClusterIcon("#006d5b", 42);
group.setClusterRadius(68);
map.addLayer(group);
```

### Connect a tile provider

```java
// Replace the example URLs, layer names and attribution with your provider's values.
map.setBaseLayer(TileLayer.arcGis(
        "https://maps.example.org/streets/MapServer", "City GIS"));
var districts = new WmsLayer("https://maps.example.org/wms", "city:districts", "City GIS");
districts.setVersion("1.3.0");
districts.setOpacity(0.65);
map.addLayer(districts);
```

Use a cached ArcGIS MapServer with a Web Mercator tiling scheme. The helper supplies the provider's level, row and column order. Treat all URLs sent to the browser as public. Keep private credentials on the server.

### Troubleshooting

| Symptom | First check |
| --- | --- |
| The map area is empty | Set a height and add a base layer or local image. Use `invalidateSize()` after a custom layout animation. |
| A shape appears on another continent | Java takes latitude first. GeoJSON stores longitude first. |
| A marker update is missing | Configure the marker before adding it, or call `refresh()` after a batch of changes. |
| The popup is already attached | Create a fresh Flow component for each marker and add the marker before binding it. |
| No clusters appear | Supply nearby points and check the zoom and grouping radius. |

## Work with layer data

- Add layers together with `map.addLayers(...)`. After editing attached layers, call `map.refresh()` once. The browser keeps unchanged top-level Leaflet instances.
- Use `map.onClick(event -> ...)` for map and layer clicks. Check `event.getLayer().isEmpty()` to listen only to the map background. `map.on(MapEvent.Type.DRAG_END, listener)` receives the updated marker position.
- Store serializable business keys with `map.setLayerData(pin, key)`. These keys stay on the server. Always check application permissions before acting on a map event.
- Display points, lines, circles, polygons with holes, multipolygons, rectangles, GeoJSON, KMZ placemarks, WMS and XYZ tiles. Add a `MarkerClusterGroup` or `HeatLayer` for dense datasets.
- Use `map.setI18n(...)` for control labels. Change `--l4v-surface`, `--l4v-ink` and `--l4v-background` for your theme. Give the component a nonzero height.

| GeoJSON and 220 m circles | 300 simulated observations |
| --- | --- |
| ![Castle Hill with a sample district and three circular areas](docs/gallery/geojson.jpg) | ![Heatmap of sample data in night mode](docs/gallery/heat.jpg) |
| ![Draggable markers on the Danube](docs/gallery/markers.jpg) | ![Groups of nearby markers](docs/gallery/clusters.jpg) |

The gallery shows illustrated map exports from the playground. [Download the desktop and mobile screenshots](https://github.com/Gubancs/leaflet4vaadin-demo/releases/download/v1.0.0/gallery.zip) from the production browser tests.

## Compatibility and checks

| Target | Build |
| --- | --- |
| Vaadin 25.4.0, JDK 21 | Default verification and playground target |
| Vaadin 24.10.0 and 24.4.13, JDK 17 | Additional add-on compilation and test jobs |
| Leaflet 1.9.4 | Flow installs Leaflet, MarkerCluster 1.5.3, Leaflet.draw 1.0.4 and Leaflet.heat 0.2.0 through npm |
| Leaflet 2.0.0-beta.6 | Optional Maven profile `leaflet2`. Use the built-in editor. Clustering, heatmaps and Leaflet.draw require the default engine. |

The matrix lists build targets. Check the [workflow results](https://github.com/Gubancs/leaflet4vaadin/actions) before relying on a given combination. The add-on compiles to Java 17 bytecode. The host application's Vaadin version determines its runtime requirements.

`mvn clean verify` runs JUnit and enforces 90% line and 80% branch coverage on the add-on's Java code. Open `target/site/jacoco/index.html` for details. Use `-Dvaadin.version=24.4.13 -Dservlet.version=6.0.0` for a 24.x build. Production browser checks and screenshot capture live in the [demo repository](https://github.com/Gubancs/leaflet4vaadin-demo).

To build the add-on locally and check the publishable ZIP, run these commands from the add-on checkout.

```sh
mvn clean install -Pdirectory
python3 scripts/check-directory.py
```

## Contributing and sponsorship

Start with the [open issues](https://github.com/Gubancs/leaflet4vaadin/issues). For a bug fix, include a regression test. For a new layer, include a short Java example and a browser test in the demo project.

[Support ongoing development](https://leaflet4vaadin.gaborkokeny.com/#sponsor) · [Discuss a feature](https://github.com/Gubancs/leaflet4vaadin/discussions)

## Project

Maintained by Gábor Kökény. See [LICENSE](LICENSE) for code and documentation terms. Leaflet and its plugins retain their respective licenses. [Report an issue](https://github.com/Gubancs/leaflet4vaadin/issues) with a small reproducer, your Flow version and the browser and device you used.
