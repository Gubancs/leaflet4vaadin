package com.vaadin.addon.leaflet4vaadin.types;

import java.io.Serializable;

/** Geographic coordinates in degrees, in Leaflet order. Longitudes may cross the antimeridian. */
public record LatLng(double lat, double lng, Double alt) implements Serializable {
    public LatLng {
        if (!Double.isFinite(lat) || Math.abs(lat) > 90 || !Double.isFinite(lng)
                || (alt != null && !Double.isFinite(alt))) {
            throw new IllegalArgumentException("Invalid geographic coordinate");
        }
    }

    public LatLng(double lat, double lng) {
        this(lat, lng, null);
    }

    public static LatLng latlng(double lat, double lng) {
        return new LatLng(lat, lng);
    }

    public static LatLng latlng(double lat, double lng, double altitude) {
        return new LatLng(lat, lng, altitude);
    }

    public double getLat() { return lat; }
    public double getLng() { return lng; }
    public double getAltitude() { return alt == null ? 0 : alt; }
    public double getAlt() { return getAltitude(); }

    /** Great-circle distance in metres, using Leaflet's mean Earth radius. */
    public double distanceTo(LatLng point) {
        double dy = Math.sin(Math.toRadians(point.lat - lat) / 2);
        double dx = Math.sin(Math.toRadians(point.lng - lng) / 2);
        double h = dy * dy + Math.cos(Math.toRadians(lat)) * Math.cos(Math.toRadians(point.lat)) * dx * dx;
        return 12_742_000 * Math.asin(Math.min(1, Math.sqrt(h)));
    }
}
