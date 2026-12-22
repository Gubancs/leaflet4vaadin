# Choosing a Leaflet engine

Both 1.1 builds expose the same Java types. A build contains one engine adapter and one set of npm annotations. Choose one artifact for the entire application.

| | Default | Experimental |
| --- | --- | --- |
| Maven build in the add-on checkout | `mvn clean install` | `mvn clean install -Pleaflet2` |
| Version in your application's dependency | `1.1.0` | `1.1.0-beta.1` |
| Leaflet package | 1.9.4 | [2.0.0-beta.6](https://github.com/Leaflet/Leaflet/releases/tag/v2.0.0-beta.6) |
| GPX, segmented paths, video, headings, legend and coordinates | Yes | Yes |
| Built-in drawing, marker search and context actions | Yes | Yes |
| MarkerCluster, Leaflet.heat, external Leaflet.draw toolbar | Yes | Unavailable |

The [1.1.0-beta.1 release](https://github.com/Gubancs/leaflet4vaadin/releases/tag/v1.1.0-beta.1) includes the beta JAR and Maven POM. Keep your existing Vaadin BOM. Add the [Vaadin add-ons repository](../README.md#try-it-locally) or install the beta locally from the tag with `mvn clean install -Pleaflet2`. Select the beta in your application's POM.

```xml
<dependency>
  <groupId>com.vaadin</groupId>
  <artifactId>leaflet4vaadin</artifactId>
  <version>1.1.0-beta.1</version>
</dependency>
```

Rebuild the application's production frontend when changing versions. Remove direct pins to other versions of Leaflet in your application's npm configuration. Check the installed version with `npm ls leaflet`. To switch back, pin the stable add-on version `1.0.0` and rebuild the frontend. Remove calls to the new 1.1 APIs first, or build the default 1.1 artifact locally to keep those APIs with Leaflet 1.9.4.

## Existing applications

The beta uses ES module exports, pointer events and native marker rotation. Custom JavaScript should use the map instance and the module provided by the component's `leaflet-ready` event. Code relying on `window.L` or Leaflet 1 factory functions needs updating. See the [upstream migration guide](https://github.com/Leaflet/Leaflet/blob/main/MIGRATION.md).

Use the built-in editor when running on either engine. To select the more extensive toolbar when available, check the installed build.

```java
if (LeafletMap.supportsLegacyPlugins()) {
    map.setLeafletDrawEnabled(true);
} else {
    map.setDrawingEnabled(true);
}
```

Enabling the external toolbar or adding a heat layer or cluster group on the beta throws `UnsupportedOperationException`. A rejected batch leaves the map untouched, including when a group contains an unsupported child. Use ordinary markers or circle markers for small data sets. For large clustered or density maps, keep the default engine.

## Run the browser fixture

Use JDK 21, Maven 3.9+ and Node.js 26. Install the selected add-on first. The following example starts the beta fixture on loopback.

```sh
mvn clean install -Pleaflet2
mvn -f browser/pom.xml clean package -Pproduction -Dleaflet4vaadin.version=1.1.0-beta.1
java -jar browser/target/leaflet4vaadin-probe.jar --server.address=127.0.0.1 --server.port=8181
```

In a second terminal, from the checkout root, run the browser checks. The production fixture uses local geometry and no external map tiles. Its video test inspects the media element and controls with a stubbed media URL. Codec playback depends on the client browser.

```sh
npm install --prefix browser/target/tools --no-audit --no-fund playwright@1.65.2
browser/target/tools/node_modules/.bin/playwright install chromium webkit
NODE_PATH="$PWD/browser/target/tools/node_modules" node browser/probe.cjs 2.0.0-beta.6
```

For the default build, omit `-Pleaflet2` and the fixture version override, then pass `1.9.4` to the browser check. [Compare both builds on GitHub Actions](https://github.com/Gubancs/leaflet4vaadin/actions/workflows/leaflet.yml).
