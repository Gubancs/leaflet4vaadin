package com.vaadin.addon.leaflet4vaadin;

import static org.junit.jupiter.api.Assertions.*;

import com.google.gson.JsonParser;
import com.vaadin.addon.leaflet4vaadin.layer.raster.TileLayer;
import com.vaadin.addon.leaflet4vaadin.layer.ui.marker.Marker;
import com.vaadin.addon.leaflet4vaadin.plugins.markercluster.MarkerClusterGroup;
import com.vaadin.addon.leaflet4vaadin.types.LatLng;
import org.junit.jupiter.api.Test;

class ForkRegressionTest {
    @Test void arcGisUsesRowBeforeColumnAndPreservesProvider() {
        var map = new LeafletMap();
        for (String end : new String[]{"/MapServer", "/MapServer/"}) {
            map.setBaseLayer(TileLayer.arcGis("https://maps.example.org/streets" + end, "Provider"));
            var config = JsonParser.parseString(map.getElement().getProperty("baseTiles")).getAsJsonObject();
            assertEquals("https://maps.example.org/streets/MapServer/tile/{z}/{y}/{x}", config.get("url").getAsString());
            assertEquals("Provider", config.get("attribution").getAsString());
        }
        assertThrows(IllegalArgumentException.class, () -> TileLayer.arcGis("/maps/FeatureServer",""));
        assertThrows(IllegalArgumentException.class, () -> TileLayer.arcGis("/maps/MapServer?key=value",""));
    }

    @Test void styleClusterCountsWithoutScriptStrings() {
        var group = new MarkerClusterGroup(new Marker(new LatLng(10, 20)));
        group.setClusterIcon("#006d5b", 42);
        group.setClusterRadius(68);
        assertThrows(IllegalArgumentException.class, () -> group.setClusterIcon("url(x)", 40));
        assertThrows(IllegalArgumentException.class, () -> group.setClusterIcon("red", 20));
        assertThrows(IllegalArgumentException.class, () -> group.setClusterIcon("red", 97));
        assertThrows(IllegalArgumentException.class, () -> group.setClusterRadius(0));
        assertThrows(IllegalArgumentException.class, () -> group.setClusterRadius(501));
        var map = new LeafletMap();
        if (!LeafletMap.supportsLegacyPlugins()) {
            assertThrows(UnsupportedOperationException.class, () -> map.addLayer(group));
            return;
        }
        map.addLayer(group);
        var config = JsonParser.parseString(map.getElement().getProperty("mapLayers")).getAsJsonArray().get(0).getAsJsonObject();
        assertEquals("#006d5b", config.get("clusterColor").getAsString());
        assertEquals(42, config.get("clusterSize").getAsInt());
        assertEquals(68, config.get("clusterRadius").getAsInt());
    }
}
