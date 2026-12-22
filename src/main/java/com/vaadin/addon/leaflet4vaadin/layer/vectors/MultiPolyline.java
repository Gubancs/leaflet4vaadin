package com.vaadin.addon.leaflet4vaadin.layer.vectors;

import com.vaadin.addon.leaflet4vaadin.types.LatLng;
import com.vaadin.addon.leaflet4vaadin.types.LatLngBounds;
import java.util.List;

/** A single styled path with independent segments. Gaps do not contribute to distance. */
public final class MultiPolyline extends Path {
    private final List<List<LatLng>> segments;

    public MultiPolyline(List<List<LatLng>> segments) {
        super("multiPolyline");
        if (segments.isEmpty()) throw new IllegalArgumentException("Expected one or more segments");
        this.segments = segments.stream().map(segment -> points(segment, 2)).toList();
    }

    public List<List<LatLng>> getSegments() { return segments; }

    public LatLngBounds getBounds() {
        var bounds = new LatLngBounds();
        segments.forEach(bounds::extend);
        return bounds;
    }

    /** Sum of horizontal great-circle distances, in metres. */
    public double length() {
        double total = 0;
        for (var segment : segments) {
            for (int i = 1; i < segment.size(); i++) total += segment.get(i - 1).distanceTo(segment.get(i));
        }
        return total;
    }
}
