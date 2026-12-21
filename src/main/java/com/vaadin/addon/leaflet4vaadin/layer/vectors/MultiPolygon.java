package com.vaadin.addon.leaflet4vaadin.layer.vectors;

import com.vaadin.addon.leaflet4vaadin.types.LatLng;
import com.vaadin.addon.leaflet4vaadin.types.LatLngBounds;
import java.util.List;

/** Several exterior rings styled as one layer. Use GeoJSON for multipart polygons with holes. */
public final class MultiPolygon extends Path {
    private final List<List<LatLng>> rings;

    public MultiPolygon(List<List<LatLng>> polygons) {
        super("multiPolygon");
        if (polygons.isEmpty()) throw new IllegalArgumentException("Empty multipolygon");
        rings = polygons.stream().map(ring -> points(ring, 3)).toList();
    }

    public LatLngBounds getBounds() {
        var bounds = new LatLngBounds();
        rings.forEach(bounds::extend);
        return bounds;
    }
}
