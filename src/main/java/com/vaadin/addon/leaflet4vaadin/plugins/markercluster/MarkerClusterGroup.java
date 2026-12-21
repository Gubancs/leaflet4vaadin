package com.vaadin.addon.leaflet4vaadin.plugins.markercluster;

import com.vaadin.addon.leaflet4vaadin.layer.groups.LayerGroup;
import com.vaadin.addon.leaflet4vaadin.layer.ui.marker.Marker;

public final class MarkerClusterGroup extends LayerGroup {
    public MarkerClusterGroup(Marker... markers) { super("cluster", markers); }
}
