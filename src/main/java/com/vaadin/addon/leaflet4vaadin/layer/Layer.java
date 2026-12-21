package com.vaadin.addon.leaflet4vaadin.layer;

import com.vaadin.addon.leaflet4vaadin.LeafletMap;
import com.vaadin.addon.leaflet4vaadin.types.LatLng;
import java.io.Serializable;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * A server-side layer description. Configure it before adding, then call
 * LeafletMap.refresh() after changing one or more attached layers.
 */
public abstract class Layer implements Serializable {
    private final String id = UUID.randomUUID().toString();
    private final String type;
    private String popup;
    private String tooltip;
    private boolean permanent;
    private String tooltipClass = "";
    private String name;
    private boolean visible = true;

    protected Layer(String type) { this.type = Objects.requireNonNull(type); }

    public final String getUuid() { return id; }
    public final void addTo(LeafletMap map) { map.addLayer(this); }
    public final void bindPopup(String text) { popup = Objects.requireNonNull(text); }
    public final void unbindPopup() { popup = null; }
    public final void bindTooltip(String text) { bindTooltip(text, false, ""); }

    public final void bindTooltip(String text, boolean permanent, String className) {
        if (!className.matches("[a-zA-Z0-9_ -]*")) throw new IllegalArgumentException("Invalid tooltip class");
        this.tooltip = Objects.requireNonNull(text);
        this.permanent = permanent;
        this.tooltipClass = className;
    }
    public final void unbindTooltip() { tooltip = null; }
    public final void setName(String name) { this.name = name; }
    public final void setVisible(boolean visible) { this.visible = visible; }
    public final boolean isVisible() { return visible; }
    public List<Layer> children() { return List.of(); }

    protected static List<LatLng> points(List<LatLng> points, int minimum) {
        if (points.size() < minimum) throw new IllegalArgumentException("Need at least " + minimum + " coordinates");
        return List.copyOf(points);
    }

    protected static double positive(double value) {
        if (!Double.isFinite(value) || value <= 0) throw new IllegalArgumentException("Expected a positive value");
        return value;
    }

    protected static double opacity(double value) {
        if (!(value >= 0 && value <= 1)) throw new IllegalArgumentException("Opacity must be between 0 and 1");
        return value;
    }

    protected static String color(String value) {
        if (!value.matches("#(?:[a-fA-F0-9]{3}|[a-fA-F0-9]{6}|[a-fA-F0-9]{8})|[a-zA-Z]{1,24}")) {
            throw new IllegalArgumentException("Use a named CSS color or hex value");
        }
        return value;
    }
}
