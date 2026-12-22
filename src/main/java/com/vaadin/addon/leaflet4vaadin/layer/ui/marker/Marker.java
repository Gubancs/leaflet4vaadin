package com.vaadin.addon.leaflet4vaadin.layer.ui.marker;

import com.vaadin.addon.leaflet4vaadin.types.Icon;
import com.vaadin.addon.leaflet4vaadin.layer.Layer;
import com.vaadin.addon.leaflet4vaadin.types.LatLng;
import java.util.Objects;

public final class Marker extends Layer {
    private LatLng point;
    private String title = "Marker";
    private String color = "#006cfa";
    private String label = "";
    private boolean draggable;
    private double opacity = 1;

    private double rotation;
    private Icon icon;

    /** Clockwise heading in degrees about the marker anchor. */
    public void setRotation(double degrees) {
        if (!Double.isFinite(degrees)) throw new IllegalArgumentException("Invalid heading");
        rotation = (degrees % 360 + 360) % 360;
    }

    public double getRotation() { return rotation; }

    public void setIcon(Icon icon) { this.icon = icon; }

    public Marker(LatLng point) {
        super("marker");
        setLatLng(point);
    }

    public LatLng getLatLng() { return point; }
    public void setLatLng(LatLng point) { this.point = Objects.requireNonNull(point); }
    public void setTitle(String title) { this.title = Objects.requireNonNull(title); }
    public void setColor(String color) { this.color = color(color); }
    public void setLabel(String label) { this.label = Objects.requireNonNull(label); }
    public void setOpacity(double opacity) { this.opacity = opacity(opacity); }
    public void setDraggable(boolean draggable) { this.draggable = draggable; }
    public boolean isDraggable() { return draggable; }
}
