## Try Leaflet 2 in a Vaadin Flow application

This prerelease targets [Leaflet 2.0.0-beta.6](https://github.com/Leaflet/Leaflet/releases/tag/v2.0.0-beta.6). It uses ES modules, pointer events and native marker rotation. The stable [1.0.0 release](https://github.com/Gubancs/leaflet4vaadin/releases/tag/v1.0.0) stays on Leaflet 1.9.4.

### New in this beta

- Load GPX 1.0 and 1.1 waypoints, routes and segmented tracks. Measure distance without counting GPS gaps.
- Style disconnected paths with `MultiPolyline` and rotate markers around their icon anchor.
- Add a georeferenced video, a legend and a live coordinate readout. Toggling these controls preserves an unfinished sketch.

### Install

Keep your application's Vaadin BOM. Use the [Vaadin add-ons repository](https://vaadin.com/directory/component/leaflet4vaadin) and select the exact version below. Rebuild the application's production frontend after switching versions.

```xml
<dependency>
  <groupId>com.vaadin</groupId>
  <artifactId>leaflet4vaadin</artifactId>
  <version>1.1.0-beta.1</version>
</dependency>
```

For a local installation, download the main JAR and matching POM from the assets below and run the following command in their directory.

```sh
mvn install:install-file -Dfile=leaflet4vaadin-1.1.0-beta.1.jar -DpomFile=leaflet4vaadin-1.1.0-beta.1.pom
```

When building from the source tag, use `mvn clean install -Pleaflet2`. The default Maven profile still selects Leaflet 1.9.4.

### Compatibility

The built-in drawing editor, local search and context actions work with Leaflet 2. Use `map.setDrawingEnabled(true)` to draw lines and polygons. MarkerCluster, Leaflet.heat and the external Leaflet.draw toolbar require Leaflet 1.9.4. The beta rejects those integrations explicitly.

[Engine guide](https://github.com/Gubancs/leaflet4vaadin/blob/v1.1.0-beta.1/docs/LEAFLET2.md) · [Examples](https://github.com/Gubancs/leaflet4vaadin/tree/v1.1.0-beta.1#11-beta-for-leaflet-2) · [Report a problem](https://github.com/Gubancs/leaflet4vaadin/issues)
