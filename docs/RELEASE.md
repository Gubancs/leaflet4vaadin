## Leaflet4Vaadin 1.1.0

- Import GPX tracks, routes and waypoints with names and elevation. Measure independent track segments without counting gaps in GPS reception.
- Render several independent paths as one styled `MultiPolyline`.
- Rotate markers around their anchor and place a muted video over geographic bounds.
- Add a plain-text legend and a live coordinate readout. Changing either keeps an unfinished sketch intact.

### Compatibility

The default build continues to use Leaflet 1.9.4 with MarkerCluster, Leaflet.heat and Leaflet.draw. Existing 1.0 applications can keep their Java calls. Use Java 21 for Vaadin 25 or Java 17 for Vaadin 24.

A separate source build targets Leaflet 2.0.0-beta.6. It includes the built-in drawing editor. The three external plugins above require the default engine. See the [engine guide](https://github.com/Gubancs/leaflet4vaadin/blob/master/docs/LEAFLET2.md) for the Maven profile and limitations.

[Java playground](https://leaflet4vaadin.gaborkokeny.com/playground) · [Vaadin Directory](https://vaadin.com/directory/component/leaflet4vaadin) · [0.5 migration](https://github.com/Gubancs/leaflet4vaadin/blob/master/docs/MIGRATION.md)
