package com.vaadin.addon.leaflet4vaadin;

import static org.junit.jupiter.api.Assertions.*;

import com.google.gson.JsonParser;
import com.vaadin.addon.leaflet4vaadin.layer.groups.GeoJSON;
import com.vaadin.addon.leaflet4vaadin.layer.raster.ImageOverlay;
import com.vaadin.addon.leaflet4vaadin.layer.raster.TileLayer;
import com.vaadin.addon.leaflet4vaadin.layer.ui.marker.Marker;
import com.vaadin.addon.leaflet4vaadin.layer.vectors.*;
import com.vaadin.addon.leaflet4vaadin.plugins.heatmap.HeatLayer;
import com.vaadin.addon.leaflet4vaadin.plugins.markercluster.MarkerClusterGroup;
import com.vaadin.addon.leaflet4vaadin.types.LatLng;
import com.vaadin.addon.leaflet4vaadin.types.LatLngBounds;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class LayerTest {
    private final LatLng a = new LatLng(47, 19);
    private final LatLng b = new LatLng(48, 18);
    private final LatLng c = new LatLng(47, 21);

    @Test void layersHaveDistinctWireTypesAndSnapshots() {
        var map = new LeafletMap();
        var circle = new Circle(a, 200);
        assertEquals(200, circle.getRadius());
        assertEquals(a, circle.getLatLng());
        circle.setColor("#30ad67");
        circle.setFillColor("white");
        circle.setWeight(4);
        circle.setOpacity(.8);
        circle.setInteractive(false);
        circle.setFillOpacity(.3);
        circle.setDashArray("4 8");
        var points = new ArrayList<>(List.of(a,b));
        var line = new Polyline(points);
        points.clear();
        assertEquals(2, line.getLatlngs().size());
        assertTrue(line.getBounds().contains(a));
        var bounds = new LatLngBounds(a,b);
        var tiles = new TileLayer("https://example.org/{z}/{x}/{y}", "Provider");
        tiles.setOpacity(.5);
        var image = new ImageOverlay("./map.svg", bounds);
        image.setOpacity(.7);
        map.addLayers(circle, new CircleMarker(b, 5), line, new Polygon(a,b,c), new Rectangle(bounds),
                tiles, image,
                new Polygon(List.of(a,b,c), List.of(List.of(a,b,c))));
        var cluster = new MarkerClusterGroup(new Marker(a));
        var heat = new HeatLayer(List.of(a,b), 10);
        if (LeafletMap.supportsLegacyPlugins()) map.addLayers(cluster, heat);
        else {
            assertThrows(UnsupportedOperationException.class, () -> map.addLayer(heat));
            assertThrows(UnsupportedOperationException.class, () -> map.addLayer(cluster));
        }
        var specs = JsonParser.parseString(map.getElement().getProperty("mapLayers")).getAsJsonArray();
        assertEquals(LeafletMap.supportsLegacyPlugins() ? 10 : 8, specs.size());
        assertEquals("circle", specs.get(0).getAsJsonObject().get("type").getAsString());
        assertEquals("circleMarker", specs.get(1).getAsJsonObject().get("type").getAsString());
        assertEquals(1, specs.get(7).getAsJsonObject().getAsJsonArray("holes").size());
    }

    @Test void malformedDataIsRejectedBeforeItEntersTheScene() {
        assertThrows(IllegalArgumentException.class, () -> new Polygon(a,b));
        assertThrows(IllegalArgumentException.class, () -> new Polyline(a));
        assertThrows(IllegalArgumentException.class, () -> new Circle(a, -1));
        assertThrows(IllegalArgumentException.class, () -> new CircleMarker(a, Double.NaN));
        var line = new Polyline(a,b);
        assertThrows(IllegalArgumentException.class, () -> line.setDashArray("url()"));
        assertThrows(IllegalArgumentException.class, () -> line.setColor("url(https://example.org)"));
        assertThrows(IllegalArgumentException.class, () -> line.setOpacity(1.1));
        assertThrows(IllegalArgumentException.class, () -> line.setOpacity(-.1));
        assertThrows(IllegalArgumentException.class, () -> new TileLayer("javascript:alert(1)", ""));
        assertThrows(IllegalArgumentException.class, () -> new TileLayer("//example.org", ""));
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "{\"type\":\"Point\",\"coordinates\":[19,91]}",
        "{\"type\":\"LineString\",\"coordinates\":[[1,2]]}",
        "{\"type\":\"Polygon\",\"coordinates\":[[[0,0],[0,1],[1,1]]]}",
        "{\"type\":\"Polygon\",\"coordinates\":[[[0,0],[0,1],[1,1],[2,2]]]}",
        "{\"type\":\"FeatureCollection\",\"features\":[{\"type\":\"Point\",\"coordinates\":[19,47]}]}",
        "{\"type\":\"Feature\",\"geometry\":{\"type\":\"FeatureCollection\",\"features\":[]}}",
        "{\"type\":\"GeometryCollection\",\"geometries\":[{\"type\":\"FeatureCollection\",\"features\":[]}]}",
        "[]", "{}", "{\"type\":[]}", "{\"type\":\"Unknown\"}", "{\"type\":\"Feature\"}",
        "{\"type\":\"Feature\",\"geometry\":false}", "{\"type\":\"FeatureCollection\"}",
        "{\"type\":\"GeometryCollection\",\"geometries\":{}}", "{\"type\":\"FeatureCollection\",\"features\":[1]}",
        "{\"type\":\"Point\"}", "{\"type\":\"Point\",\"coordinates\":{}}",
        "{\"type\":\"LineString\",\"coordinates\":[0,1]}", "{\"type\":\"Point\",\"coordinates\":[1]}",
        "{\"type\":\"Point\",\"coordinates\":[1,{}]}", "{\"type\":\"Point\",\"coordinates\":[1,true]}",
        "{\"type\":\"Point\",\"coordinates\":[1,1e999]}"
    })
    void invalidGeoJsonFailsFast(String value) {
        assertThrows(IllegalArgumentException.class, () -> new GeoJSON(value));
    }

    @Test void nestedGeoJsonKeepsLongitudeFirstAndPropertiesIntact() {
        var layer = new GeoJSON("""
                {"type":"FeatureCollection","features":[
                  {"type":"Feature","properties":{"name":"A"},"geometry":{"type":"GeometryCollection","geometries":[
                    {"type":"Point","coordinates":[19,47]},
                    {"type":"LineString","coordinates":[[19,47],[18,48]]},
                    {"type":"Polygon","coordinates":[[[0,0],[1,1],[1,0],[0,0]]]},
                    {"type":"MultiPolygon","coordinates":[[[[0,0],[1,1],[1,0],[0,0]]]]}
                  ]}}
                ]}
                """);
        var map = new LeafletMap();
        map.addLayer(layer);
        assertTrue(map.getElement().getProperty("mapLayers").contains("[19,47]"));
    }
}
