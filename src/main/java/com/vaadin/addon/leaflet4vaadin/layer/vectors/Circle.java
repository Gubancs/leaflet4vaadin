package com.vaadin.addon.leaflet4vaadin.layer.vectors;

import com.vaadin.addon.leaflet4vaadin.types.LatLng;

/** Geographic circle with radius in metres. */
public final class Circle extends CircleMarker {
    public Circle(LatLng point, double metres) { super("circle", point, metres); }
}
