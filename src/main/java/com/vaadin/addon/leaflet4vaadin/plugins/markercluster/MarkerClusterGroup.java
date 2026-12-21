package com.vaadin.addon.leaflet4vaadin.plugins.markercluster;

import com.vaadin.addon.leaflet4vaadin.layer.groups.LayerGroup;
import com.vaadin.addon.leaflet4vaadin.layer.ui.marker.Marker;

public final class MarkerClusterGroup extends LayerGroup {
    private String clusterColor;
    private int clusterSize = 42;
    private int clusterRadius = 80;

    /** Style count badges without executing caller-supplied JavaScript. */
    public void setClusterIcon(String background, int diameter) {
        if (diameter < 24 || diameter > 96) throw new IllegalArgumentException("Expected 24 to 96 pixels");
        clusterColor = color(background);
        clusterSize = diameter;
    }

    /** Maximum grouping distance in screen pixels. */
    public void setClusterRadius(int pixels) {
        if (pixels < 1 || pixels > 500) throw new IllegalArgumentException("Expected 1 to 500 pixels");
        clusterRadius = pixels;
    }

    public MarkerClusterGroup(Marker... markers) { super("cluster", markers); }
}
