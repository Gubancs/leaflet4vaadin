package com.vaadin.addon.leaflet4vaadin.plugins.heatmap;

import com.vaadin.addon.leaflet4vaadin.layer.Layer;
import com.vaadin.addon.leaflet4vaadin.types.LatLng;
import java.util.List;

public final class HeatLayer extends Layer {
    private final List<LatLng> points;
    private final double radius;

    public HeatLayer(List<LatLng> points, double radius) {
        super("heat");
        this.points = points(points, 1);
        this.radius = positive(radius);
    }
}
