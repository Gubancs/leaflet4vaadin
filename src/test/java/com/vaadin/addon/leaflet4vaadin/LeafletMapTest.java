package com.vaadin.addon.leaflet4vaadin;

import static com.vaadin.addon.leaflet4vaadin.MapEvent.Type.*;
import static org.junit.jupiter.api.Assertions.*;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.vaadin.addon.leaflet4vaadin.layer.groups.GeoJSON;
import com.vaadin.addon.leaflet4vaadin.layer.groups.LayerGroup;
import com.vaadin.addon.leaflet4vaadin.layer.map.options.DefaultMapOptions;
import com.vaadin.addon.leaflet4vaadin.layer.raster.TileLayer;
import com.vaadin.addon.leaflet4vaadin.layer.ui.marker.Marker;
import com.vaadin.addon.leaflet4vaadin.types.LatLng;
import com.vaadin.addon.leaflet4vaadin.types.LatLngBounds;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class LeafletMapTest {
    private static final LatLng BUDAPEST = new LatLng(47.4979, 19.0402);
    private final LeafletMap map = new LeafletMap();
    private final Marker pin = new Marker(BUDAPEST);

    private JsonObject property(String name) {
        return JsonParser.parseString(map.getElement().getProperty(name)).getAsJsonObject();
    }

    @Test void constructionIsIndependentAndCopiesOptions() {
        var options = new DefaultMapOptions();
        options.setCenter(BUDAPEST);
        options.setZoom(16);
        options.setMaxZoom(14);
        options.setMinZoom(5);
        options.setPreferCanvas(true);
        options.setDragging(false);
        options.setScrollWheelZoom(false);
        options.setZoomControl(false);
        options.setScaleControl(true);
        options.setLayersControl(true);
        options.setFullScreenControl(true);
        var other = new LeafletMap(options);
        options.setCenter(new LatLng(1, 1));
        assertEquals(14, other.getZoom());
        assertEquals(BUDAPEST, other.getCenter());
        assertEquals(2, map.getZoom());
        assertFalse(map.isReady());
        assertTrue(other.getElement().getProperty("mapConfig").contains("\"dragging\":false"));
        assertTrue(map.getId().isEmpty());
        options.setBounds(new LatLngBounds(BUDAPEST));
        options.setMaxBounds(new LatLngBounds(BUDAPEST));
        assertTrue(new LeafletMap(options).getElement().getProperty("mapView").contains("bounds"));
    }

    @Test void invalidSettingsDoNotChangeTheView() {
        var options = new DefaultMapOptions();
        options.setMinZoom(-1);
        assertThrows(IllegalArgumentException.class, () -> new LeafletMap(options));
        options.setMinZoom(9);
        options.setMaxZoom(7);
        assertThrows(IllegalArgumentException.class, () -> new LeafletMap(options));
        options.setMaxZoom(32);
        assertThrows(IllegalArgumentException.class, () -> new LeafletMap(options));
        assertThrows(IllegalArgumentException.class, () -> map.setZoom(32));
        assertThrows(IllegalArgumentException.class, () -> map.setZoom(-1));
        assertThrows(IllegalArgumentException.class, () -> map.fitBounds(new LatLngBounds(), -1));
        assertEquals(1, property("mapView").get("revision").getAsInt());
    }

    @Test void viewCommandsRetainOrderAndIgnoreDelayedReplies() {
        map.flyTo(BUDAPEST, 10);
        assertTrue(property("mapView").get("animate").getAsBoolean());
        map.panTo(BUDAPEST);
        map.setZoom(12);
        map.report("MOVE_END", "", 0, 0, 1, 2);
        assertEquals(BUDAPEST, map.getCenter());
        map.report("ZOOM_END", "", 42, 8, 9, 4);
        assertEquals(9, map.getZoom());
        assertEquals(new LatLng(42, 8), map.getCenter());
        map.fitBounds(new LatLngBounds(new LatLng(10, -20), new LatLng(12, -16)));
        assertEquals(new LatLng(11, -18), map.getCenter());
        assertEquals(24, property("mapView").get("padding").getAsInt());
        assertDoesNotThrow(map::invalidateSize);
        assertDoesNotThrow(map::locate);
    }

    @Test void duplicateMembershipRollsBackTheEntireBatch() {
        var nested = new LayerGroup(pin);
        var group = new LayerGroup(nested);
        assertThrows(IllegalArgumentException.class, () -> map.addLayers(group, pin));
        assertNull(map.findLayer(pin.getUuid()));
        assertTrue(map.getLayers().isEmpty());
        group.addTo(map);
        assertSame(pin, map.findLayer(pin.getUuid()));
        assertThrows(IllegalArgumentException.class, () -> map.addLayer(pin));
        assertEquals(List.of(group), map.getLayers());
        map.removeLayer(nested);
        assertSame(nested, map.findLayer(nested.getUuid()));
        map.removeLayer(group);
        assertNull(map.findLayer(pin.getUuid()));
        assertEquals("[]", map.getElement().getProperty("mapLayers"));
    }

    @Test void registrationCanBeRemovedAndEventContainsOnlyTheKnownTarget() {
        var events = new ArrayList<MapEvent>();
        var registration = map.onClick(events::add);
        map.addLayer(pin);
        map.report("CLICK", pin.getUuid(), 45, 10, 4, 1);
        registration.remove();
        map.report("CLICK", "", 45, 11, 4, 1);
        assertEquals(1, events.size());
        var event = events.get(0);
        assertEquals(CLICK, event.getType());
        assertTrue(event.isFromClient());
        assertEquals(new LatLng(45, 10), event.getLatLng());
        assertEquals(4, event.getZoom());
        assertSame(pin, event.getLayer().orElseThrow());
        assertSame(map, event.getSource());
    }

    @Test void rejectsStaleAndMalformedClientEvents() {
        var count = new AtomicInteger();
        map.whenReady(e -> count.incrementAndGet());
        map.addLayer(pin);
        for (String id : List.of(pin.getUuid(), "missing")) map.report("READY", id, 0, 0, 3, 1);
        for (String type : new String[]{null, "UNKNOWN", "CLICK"}) map.report(type, "", 0, 0, 3, 1);
        for (int zoom : new int[]{-1, 21}) map.report("READY", "", 0, 0, zoom, 1);
        map.report("READY", "", Double.NaN, 0, 3, 1);
        assertFalse(map.isReady());
        assertEquals(0, count.get());
        map.report("READY", "", 47, 19, 3, 1);
        assertTrue(map.isReady());
        assertEquals(1, count.get());
        map.report("MOVE_END", "", 48, 20, 3, 1);
        assertEquals(new LatLng(48, 20), map.getCenter());
    }

    @Test void dragPreservesAltitudeAndRejectsNonDraggableLayers() {
        var point = new LatLng(47, 19, 120.5);
        var marker = new Marker(point);
        map.addLayer(marker);
        map.report("DRAG_END", "", 4, 4, 3, 1);
        map.report("DRAG_END", marker.getUuid(), 4, 4, 3, 1);
        assertEquals(point, marker.getLatLng());
        marker.setDraggable(true);
        map.report("DRAG_END", marker.getUuid(), 48, 20, 3, 1);
        assertEquals(new LatLng(48, 20, 120.5), marker.getLatLng());
        assertTrue(map.getElement().getProperty("mapLayers").contains("\"alt\":120.5"));
    }

    @Test void visibilityOnlyAppliesToTopLevelOverlays() {
        var group = new LayerGroup(pin);
        map.addLayer(group);
        map.report("HIDE", pin.getUuid(), 0, 0, 2, 1);
        assertTrue(pin.isVisible());
        map.report("HIDE", group.getUuid(), 0, 0, 2, 1);
        assertFalse(group.isVisible());
        map.report("SHOW", group.getUuid(), 0, 0, 2, 1);
        assertTrue(group.isVisible());
    }

    @Test void popupsAreBoundAsDataAndRemovedWithTheirTargets() {
        pin.bindPopup("<img onerror=alert(1)>");
        pin.bindTooltip("Label");
        pin.setTitle("Start");
        pin.setName("Places");
        pin.setColor("#fb0");
        pin.setLabel("A");
        pin.setOpacity(.7);
        map.addLayer(pin);
        assertFalse(map.getElement().getProperty("mapLayers").contains("<img"));
        map.openPopup(pin);
        pin.unbindTooltip();
        pin.unbindPopup();
        map.refresh();
        assertFalse(map.getElement().getProperty("mapLayers").contains("popup"));
        map.clearLayers();
        assertThrows(IllegalArgumentException.class, () -> map.openPopup(pin));
    }

    @Test void baseLayerCanBeReplacedAndClearedIndependently() {
        map.setBaseUrl(TileLayer.OPEN_STREET_MAP);
        assertTrue(property("baseTiles").get("attribution").getAsString().contains("OpenStreetMap"));
        map.setBaseUrl("/tiles/{z}/{x}/{y}.png");
        assertEquals("", property("baseTiles").get("attribution").getAsString());
        map.clearBaseLayer();
        assertEquals("null", map.getElement().getProperty("baseTiles"));
    }

    @Test void sessionSerializationRetainsMapAndNestedLayerIdentity() throws Exception {
        map.addLayers(new LayerGroup(pin), new GeoJSON("{\"type\":\"Point\",\"coordinates\":[19,47]}"));
        map.whenReady(e -> e.getSource().setZoom(10));
        var buffer = new ByteArrayOutputStream();
        try (var stream = new ObjectOutputStream(buffer)) { stream.writeObject(map); }
        try (var in = new ObjectInputStream(new ByteArrayInputStream(buffer.toByteArray()))) {
            var restored = (LeafletMap) in.readObject();
            assertSame(restored.findLayer(pin.getUuid()), restored.getLayers().get(0).children().get(0));
            restored.refresh();
            assertTrue(restored.getElement().getProperty("mapLayers").contains("[19,47]"));
            restored.report("READY", "", 48, 20, 3, 1);
            assertEquals(10, restored.getZoom());
        }
    }
}
