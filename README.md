# Leaflet4Vaadin

Build interactive maps in Java with [Vaadin Flow](https://vaadin.com/docs/latest/) and [Leaflet](https://leafletjs.com/). Put a Vaadin component inside a marker popup, react to a drag on the server, or plot a GeoJSON boundary next to thousands of clustered points.

[Sponsor](https://gaborkokeny.com/leaflet4vaadin/#sponsor) · [Release notes](https://gaborkokeny.com/leaflet4vaadin/#release-notes) · [Vaadin Directory](https://vaadin.com/directory/component/leaflet4vaadin) · [Playground source](https://github.com/Gubancs/leaflet4vaadin-demo) · [Migration from 0.5](docs/MIGRATION.md) · [Community requests](docs/COMMUNITY.md) · [Report a bug](https://github.com/Gubancs/leaflet4vaadin/issues/new/choose)

![Five numbered stops on a walking route along the Danube in Budapest](docs/gallery/route.jpg)

**1.0.0 is a release candidate in this branch.** The current public artifact is listed in the Directory. Try the [interactive examples](https://gaborkokeny.com/leaflet4vaadin/#examples) and download a complete Java view for each map.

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

## Try it locally

Use JDK 21, Maven 3.9+ and Node.js 26 for the default build. Install the candidate from this checkout until it is published.

```sh
mvn clean install -Pdirectory
python3 scripts/check-directory.py
```

Add the repository and dependency to an existing Flow application that manages Vaadin with its own BOM.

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

## Work with layer data

- Add layers together with `map.addLayers(...)`. After editing attached layers, call `map.refresh()` once. The browser keeps unchanged top-level Leaflet instances.
- Use `map.onClick(event -> ...)` for map and layer clicks. Check `event.getLayer().isEmpty()` to listen only to the map background. `map.on(MapEvent.Type.DRAG_END, listener)` receives the updated marker position.
- Store serializable business keys with `map.setLayerData(pin, key)`. These keys stay on the server. Always check application permissions before acting on a map event.
- Display points, lines, circles, polygons with holes, multipolygons, rectangles, GeoJSON, KMZ placemarks, WMS and XYZ tiles. Add a `MarkerClusterGroup` or `HeatLayer` for dense datasets.
- Use `map.setI18n(...)` for control labels. Change `--l4v-surface`, `--l4v-ink` and `--l4v-background` for your theme. Give the component a nonzero height.

| GeoJSON and 220 m circles | 300 simulated observations |
| --- | --- |
| ![Castle Hill with a sample district and three circular areas](docs/gallery/geojson.jpg) | ![Heatmap of sample data in night mode](docs/gallery/heat.jpg) |

The gallery shows illustrated map exports from the playground. [More markers](docs/gallery/markers.jpg) · [Clustering](docs/gallery/clusters.jpg)

## Compatibility and checks

| Target | Build |
| --- | --- |
| Vaadin 25.4.0, JDK 21 | Default verification and playground target |
| Vaadin 24.10.0 and 24.4.13, JDK 17 | Additional add-on compilation and test jobs |
| Leaflet 1.9.4 | Flow installs Leaflet, MarkerCluster 1.5.3 and Leaflet.heat 0.2.0 through npm |

The matrix lists build targets. Check the [workflow results](https://github.com/Gubancs/leaflet4vaadin/actions) before relying on a given combination. The add-on compiles to Java 17 bytecode. The host application's Vaadin version determines its runtime requirements.

`mvn clean verify` runs JUnit and enforces 90% line and 80% branch coverage on the add-on's Java code. Open `target/site/jacoco/index.html` for details. Use `-Dvaadin.version=24.4.13 -Dservlet.version=6.0.0` for a 24.x build. Production browser checks and screenshot capture live in the [demo repository](https://github.com/Gubancs/leaflet4vaadin-demo).

## Project

Maintained by Gábor Kökény. See [LICENSE](LICENSE) for code and documentation terms. Leaflet and its plugins retain their respective licenses. [Report an issue](https://github.com/Gubancs/leaflet4vaadin/issues) with a small reproducer, your Flow version and the browser and device you used.
