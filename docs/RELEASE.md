Build interactive maps with a native Flow component for Vaadin 24 and 25.

[Live Java demo](https://leaflet4vaadin.gaborkokeny.com/playground) · [Drawing editor](https://leaflet4vaadin.gaborkokeny.com/editor) · [Six examples with Java source](https://leaflet4vaadin.gaborkokeny.com/#examples) · [Vaadin Directory](https://vaadin.com/directory/component/leaflet4vaadin)

### New in 1.0

- Search visible markers, bind context actions and receive edited lines and polygons as GeoJSON.
- Enable Leaflet.draw for a full toolbar with rectangle editing and deletion.
- Place Vaadin components inside popups and associate server-side data with individual layers.
- Add WMS and cached ArcGIS tiles, customize marker clusters and display GeoJSON or KMZ data.
- Use translated controls, dark mode and typed events. Resize and detach handling has been rebuilt.

### Fixes

Bounds include all polygon rings, dragged markers retain their altitude and popup commands wait for their target. Default markers no longer require a separate image path. Map panes stay behind dialogs and navigation drawers.

### Upgrade

This release changes the Java API. Read the [migration guide](https://github.com/Gubancs/leaflet4vaadin/blob/master/docs/MIGRATION.md) before upgrading a 0.5 application. Use Java 21 for Vaadin 25. The 24.x compatibility jobs use Java 17.
