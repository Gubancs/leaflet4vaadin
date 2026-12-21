package com.vaadin.addon.leaflet4vaadin.types;

import java.io.Serializable;
import java.util.List;

/** A box built from actual points. Empty bounds have no implicit origin. */
public final class LatLngBounds implements Serializable {
    private LatLng southWest;
    private LatLng northEast;

    public LatLngBounds() {}
    public LatLngBounds(LatLng... points) { extend(points); }
    public LatLngBounds(List<LatLng> points) { extend(points); }

    public void extend(LatLng... points) { extend(List.of(points)); }
    public void extend(LatLngBounds other) { extend(other.corners()); }

    public void extend(List<LatLng> points) {
        for (LatLng point : points) {
            if (isEmpty()) {
                southWest = northEast = new LatLng(point.lat(), point.lng());
            } else {
                southWest = new LatLng(Math.min(getSouth(), point.lat()), Math.min(getWest(), point.lng()));
                northEast = new LatLng(Math.max(getNorth(), point.lat()), Math.max(getEast(), point.lng()));
            }
        }
    }

    public boolean isEmpty() { return southWest == null; }

    private void requirePoint() {
        if (isEmpty()) throw new IllegalStateException("Bounds must contain at least one point");
    }

    public LatLng getSouthWest() { requirePoint(); return southWest; }
    public LatLng getNorthEast() { requirePoint(); return northEast; }
    public double getWest() { return getSouthWest().lng(); }
    public double getSouth() { return getSouthWest().lat(); }
    public double getEast() { return getNorthEast().lng(); }
    public double getNorth() { return getNorthEast().lat(); }
    public LatLng getNorthWest() { return new LatLng(getNorth(), getWest()); }
    public LatLng getSouthEast() { return new LatLng(getSouth(), getEast()); }
    public List<LatLng> corners() { return List.of(getSouthWest(), getNorthEast()); }

    public LatLng getCenter() {
        return new LatLng((getNorth() + getSouth()) / 2, getWest() / 2 + getEast() / 2);
    }

    public boolean contains(LatLng point) {
        return !isEmpty() && point.lat() >= getSouth() && point.lat() <= getNorth()
                && point.lng() >= getWest() && point.lng() <= getEast();
    }
}
