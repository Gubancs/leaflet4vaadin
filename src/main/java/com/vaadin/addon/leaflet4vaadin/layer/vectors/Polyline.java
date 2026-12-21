package com.vaadin.addon.leaflet4vaadin.layer.vectors;

import com.vaadin.addon.leaflet4vaadin.types.LatLng;
import com.vaadin.addon.leaflet4vaadin.types.LatLngBounds;
import java.util.List;

public class Polyline extends Path {
    private final List<LatLng> points;

    public Polyline(LatLng... points) { this(List.of(points)); }
    public Polyline(List<LatLng> points) { this("polyline", points, 2); }

    protected Polyline(String type, List<LatLng> points, int minimum) {
        super(type);
        this.points = points(points, minimum);
    }

    public LatLngBounds getBounds() { return new LatLngBounds(points); }
    public List<LatLng> getLatlngs() { return points; }
}
