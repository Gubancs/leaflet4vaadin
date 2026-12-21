package com.vaadin.addon.leaflet4vaadin.layer.groups;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.vaadin.addon.leaflet4vaadin.types.Icon;
import com.vaadin.addon.leaflet4vaadin.layer.vectors.Path;
import java.util.Set;

/** GeoJSON uses longitude first. Properties are never interpreted as HTML. */
public final class GeoJSON extends Path {
    private static final Set<String> TYPES = Set.of("Feature", "FeatureCollection", "GeometryCollection",
            "Point", "MultiPoint", "LineString", "MultiLineString", "Polygon", "MultiPolygon");
    // Gson's tree types cannot be serialized with a passivated Vaadin session.
    private final String data;

    private Icon icon;

    public void setIcon(Icon icon) { this.icon = icon; }

    public GeoJSON(String geoJson) {
        super("geojson");
        var json = JsonParser.parseString(geoJson);
        if (!json.isJsonObject()) throw new IllegalArgumentException("Expected a GeoJSON object");
        validate(json.getAsJsonObject(), 0);
        data = json.toString();
    }

    private static void validate(JsonObject object, int depth) {
        var type = object.get("type");
        if (depth > 32 || type == null || !type.isJsonPrimitive() || !TYPES.contains(type.getAsString())) {
            throw new IllegalArgumentException("Unsupported or deeply nested GeoJSON");
        }
        String kind = type.getAsString();
        switch (kind) {
            case "FeatureCollection", "GeometryCollection" -> {
                boolean features = kind.equals("FeatureCollection");
                String key = features ? "features" : "geometries";
                if (!object.has(key) || !object.get(key).isJsonArray()) throw new IllegalArgumentException(key);
                for (var entry : object.getAsJsonArray(key)) {
                    if (!entry.isJsonObject()) throw new IllegalArgumentException("Invalid member");
                    var item = entry.getAsJsonObject();
                    validate(item, depth + 1);
                    String child = item.get("type").getAsString();
                    if (features ? !child.equals("Feature") : child.startsWith("Feature")) {
                        throw new IllegalArgumentException("Invalid member in " + kind);
                    }
                }
            }
            case "Feature" -> {
                var geometry = object.get("geometry");
                if (geometry == null || !geometry.isJsonObject()) throw new IllegalArgumentException("Invalid geometry");
                validate(geometry.getAsJsonObject(), depth + 1);
                if (geometry.getAsJsonObject().get("type").getAsString().startsWith("Feature")) {
                    throw new IllegalArgumentException("A feature must contain a geometry");
                }
            }
            default -> {
                var points = object.get("coordinates");
                if (points == null || !points.isJsonArray()) throw new IllegalArgumentException("Missing coordinates");
                int levels = switch (kind) {
                    case "Point" -> 0;
                    case "MultiPoint", "LineString" -> 1;
                    case "MultiLineString", "Polygon" -> 2;
                    default -> 3;
                };
                validateCoordinates(points.getAsJsonArray(), levels, kind);
            }
        }
    }

    private static void validateCoordinates(JsonArray values, int levels, String kind) {
        if (values.size() < (levels == 0 ? 2 : 1)) throw new IllegalArgumentException("Incomplete coordinates");
        if (levels == 1) {
            if (kind.endsWith("LineString") && values.size() < 2) throw new IllegalArgumentException("Short line");
            if (kind.endsWith("Polygon") && (values.size() < 4 || !values.get(0).equals(values.get(values.size() - 1)))) {
                throw new IllegalArgumentException("A polygon needs a closed ring");
            }
        }
        for (var value : values) {
            if (levels > 0) {
                if (!value.isJsonArray()) throw new IllegalArgumentException("Invalid coordinate array");
                validateCoordinates(value.getAsJsonArray(), levels - 1, kind);
            } else if (!value.isJsonPrimitive() || !value.getAsJsonPrimitive().isNumber()
                    || !Double.isFinite(value.getAsDouble())) {
                throw new IllegalArgumentException("Invalid coordinate value");
            }
        }
        if (levels == 0 && Math.abs(values.get(1).getAsDouble()) > 90) {
            throw new IllegalArgumentException("Invalid latitude");
        }
    }
}
