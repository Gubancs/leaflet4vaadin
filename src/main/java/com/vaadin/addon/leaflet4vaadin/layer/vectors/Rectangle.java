package com.vaadin.addon.leaflet4vaadin.layer.vectors;

import com.vaadin.addon.leaflet4vaadin.types.LatLng;
import com.vaadin.addon.leaflet4vaadin.types.LatLngBounds;
import java.util.List;

public final class Rectangle extends Path {
    private final List<LatLng> bounds;

    public Rectangle(LatLngBounds bounds) {
        super("rectangle");
        this.bounds = bounds.corners();
    }
}
