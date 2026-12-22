package com.vaadin.addon.leaflet4vaadin;

import static org.junit.jupiter.api.Assertions.*;

import com.google.gson.JsonParser;
import com.vaadin.addon.leaflet4vaadin.layer.ui.marker.Marker;
import com.vaadin.addon.leaflet4vaadin.types.LatLng;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

class MapToolsTest {
    private final LeafletMap map = new LeafletMap();

    @Test void contextActionsAreScopedToTheRegisteredLayerAndView() {
        var received = new AtomicReference<MapEvent>();
        var pin = new Marker(new LatLng(0, 0));
        map.addLayer(pin);
        map.setMarkerSearch(true);
        assertThrows(IllegalArgumentException.class, () -> map.addContextAction(" ", received::set));
        assertThrows(IllegalArgumentException.class, () -> map.addContextAction("x".repeat(101), received::set));
        var registration = map.addContextAction("Centre here", received::set);
        var config = JsonParser.parseString(map.getElement().getProperty("mapTools")).getAsJsonObject();
        assertTrue(config.get("search").getAsBoolean());
        assertEquals("Centre here", config.getAsJsonObject("actions").get("1").getAsString());
        map.runContextAction("1", null, 0, 0, 1);
        map.runContextAction("1", "unknown", 0, 0, 1);
        map.runContextAction("1", "", 0, 0, 0);
        map.runContextAction("1", "", 91, 0, 1);
        assertNull(received.get());
        map.runContextAction("1", "", 1, 2, 1);
        assertTrue(received.get().getLayer().isEmpty());
        assertEquals(new LatLng(1, 2), received.get().getLatLng());
        map.runContextAction("1", pin.getUuid(), 0, 0, 1);
        assertSame(pin, received.get().getLayer().orElseThrow());
        registration.remove();
        assertFalse(map.getElement().getProperty("mapTools").contains("Centre here"));
        received.set(null);
        map.runContextAction("1", "", 0, 0, 1);
        assertNull(received.get());
    }

    @Test void editingReturnsImmutableGeometryAndMetricDistances() {
        var edits = new ArrayList<Drawing>();
        var listener = map.onDrawing(event -> edits.add(event.getDrawing()));
        var line = "[[0,0],[0,1]]";
        map.reportDrawing("LINE", line, 1);
        map.setDrawingEnabled(true);
        map.reportDrawing("LINE", line, 0);
        map.reportDrawing("LINE", "[]", 1);
        assertTrue(edits.isEmpty());
        map.reportDrawing("LINE", line, 1);
        map.reportDrawing("POLYGON", "[[0,0],[0,1],[1,1]]", 1);
        map.reportDrawing("CLEAR", "[]", 1);
        listener.remove();
        map.reportDrawing("LINE", line, 1);
        assertEquals(3, edits.size());
        assertEquals(111195, edits.get(0).length(), 2);
        assertEquals(379640, edits.get(1).length(), 5);
        assertEquals(0, edits.get(2).length());
        assertThrows(UnsupportedOperationException.class, () -> edits.get(0).vertices().clear());
        assertTrue(edits.get(0).toGeoJson().contains("LineString"));
        assertTrue(edits.get(2).toGeoJson().contains("GeometryCollection"));
        var polygon = JsonParser.parseString(edits.get(1).toGeoJson()).getAsJsonObject();
        var ring = polygon.getAsJsonArray("coordinates").get(0).getAsJsonArray();
        assertEquals("[1.0,0.0]", ring.get(1).toString());
        assertEquals(ring.get(0), ring.get(3));
        assertEquals(4, ring.size());
    }

    @Test void leafletDrawSharesTheDrawingContract() {
        var received = new AtomicReference<Drawing>();
        map.onDrawing(event -> received.set(event.getDrawing()));
        if (!LeafletMap.supportsLegacyPlugins()) {
            assertThrows(UnsupportedOperationException.class, () -> map.setLeafletDrawEnabled(true));
            assertNull(map.getElement().getProperty("mapTools"));
            map.setLeafletDrawEnabled(false);
            return;
        }
        map.setLeafletDrawEnabled(true);
        assertTrue(map.getElement().getProperty("mapTools").contains("\"toolbar\":true"));
        map.reportDrawing("POLYGON", "[[0,0],[1,0],[1,1],[0,1]]", 1);
        assertEquals(4, received.get().vertices().size());
        map.setDrawingEnabled(true);
        assertTrue(map.getElement().getProperty("mapTools").contains("\"toolbar\":false"));
    }

    @Test void rejectMalformedOrOversizedDrawings() {
        assertNull(Drawing.parse(null, "[]"));
        assertNull(Drawing.parse("LINE", null));
        for (String invalid : List.of("null", "[]", "bad", "[null]", "[[1]]", "[[null,1]]",
                "[[1,null]]", "[[91,1],[2,2]]", " ".repeat(32769), "[" + "[1,2],".repeat(512) + "[0,2]]")) {
            assertNull(Drawing.parse("LINE", invalid));
        }
        assertNull(Drawing.parse("OTHER", "[]"));
        assertNull(Drawing.parse("CLEAR", "[[1,2]]"));
        assertNull(Drawing.parse("POLYGON", "[[1,2],[3,4]]"));
        assertThrows(IllegalArgumentException.class, () -> new Drawing(Drawing.Kind.LINE,
                java.util.Collections.nCopies(513, new LatLng(1, 2))));
    }
}
