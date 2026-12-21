package com.vaadin.addon.leaflet4vaadin.layer.vectors;

import com.vaadin.addon.leaflet4vaadin.types.LatLng;
import java.util.List;

public final class Polygon extends Polyline {
    private final List<List<LatLng>> holes;

    public Polygon(LatLng... ring) { this(List.of(ring)); }
    public Polygon(List<LatLng> ring) { this(ring, List.of()); }

    public Polygon(List<LatLng> ring, List<List<LatLng>> holes) {
        super("polygon", ring, 3);
        this.holes = holes.stream().map(hole -> points(hole, 3)).toList();
    }
}
