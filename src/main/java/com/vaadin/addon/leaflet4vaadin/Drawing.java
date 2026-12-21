package com.vaadin.addon.leaflet4vaadin;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.vaadin.addon.leaflet4vaadin.types.LatLng;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** The map editor's current sketch. Polygon vertices omit the repeated closing point. */
public record Drawing(Kind kind, List<LatLng> vertices) implements Serializable {
    public enum Kind { LINE, POLYGON, CLEAR }
    static final int LIMIT = 512;
    private static final Gson JSON = new Gson();

    public Drawing {
        Objects.requireNonNull(kind);
        vertices = List.copyOf(vertices);
        int size = vertices.size();
        if (size > LIMIT || switch (kind) {
            case LINE -> size < 2;
            case POLYGON -> size < 3;
            case CLEAR -> size != 0;
        }) throw new IllegalArgumentException("Invalid number of vertices");
    }

    /** Great-circle length or closed perimeter, in metres. */
    public double length() {
        double metres = 0;
        for (int i = 1; i < vertices.size(); i++) metres += vertices.get(i - 1).distanceTo(vertices.get(i));
        if (kind == Kind.POLYGON) metres += vertices.get(vertices.size() - 1).distanceTo(vertices.get(0));
        return metres;
    }

    /** A GeoJSON geometry, or an empty geometry collection when the user removes a sketch. */
    public String toGeoJson() {
        if (kind == Kind.CLEAR) return "{\"type\":\"GeometryCollection\",\"geometries\":[]}";
        var path = new ArrayList<List<Double>>();
        for (LatLng point : vertices) path.add(List.of(point.lng(), point.lat()));
        if (kind == Kind.LINE) return JSON.toJson(Map.of("type", "LineString", "coordinates", path));
        path.add(path.get(0));
        return JSON.toJson(Map.of("type", "Polygon", "coordinates", List.of(path)));
    }

    static Drawing parse(String name, String coordinates) {
        if (name == null || coordinates == null || coordinates.length() > 32768) return null;
        try {
            var points = JSON.fromJson(coordinates, Double[][].class);
            if (points == null || points.length > LIMIT) return null;
            var vertices = new ArrayList<LatLng>();
            for (var pair : points) {
                if (pair == null || pair.length != 2 || pair[0] == null || pair[1] == null) return null;
                vertices.add(new LatLng(pair[0], pair[1]));
            }
            return new Drawing(Kind.valueOf(name), vertices);
        } catch (IllegalArgumentException | JsonParseException invalid) {
            return null;
        }
    }
}
