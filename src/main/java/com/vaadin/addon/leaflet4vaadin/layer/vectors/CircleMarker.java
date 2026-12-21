package com.vaadin.addon.leaflet4vaadin.layer.vectors;

import com.vaadin.addon.leaflet4vaadin.types.LatLng;
import java.util.Objects;

/** Screen-space circle with radius in pixels. */
public class CircleMarker extends Path {
    private final LatLng point;
    private double radius;

    public CircleMarker(LatLng point, double radius) { this("circleMarker", point, radius); }

    protected CircleMarker(String type, LatLng point, double radius) {
        super(type);
        this.point = Objects.requireNonNull(point);
        setRadius(radius);
    }

    public final void setRadius(double value) { radius = positive(value); }
    public double getRadius() { return radius; }
    public LatLng getLatLng() { return point; }
}
