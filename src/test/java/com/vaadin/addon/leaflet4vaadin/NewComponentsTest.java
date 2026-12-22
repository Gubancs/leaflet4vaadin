package com.vaadin.addon.leaflet4vaadin;

import static org.junit.jupiter.api.Assertions.*;

import com.google.gson.JsonParser;
import com.vaadin.addon.leaflet4vaadin.control.CoordinateControl;
import com.vaadin.addon.leaflet4vaadin.control.Legend;
import com.vaadin.addon.leaflet4vaadin.layer.groups.LayerGroup;
import com.vaadin.addon.leaflet4vaadin.layer.raster.VideoOverlay;
import com.vaadin.addon.leaflet4vaadin.layer.ui.marker.Marker;
import com.vaadin.addon.leaflet4vaadin.layer.vectors.MultiPolyline;
import com.vaadin.addon.leaflet4vaadin.plugins.gpx.GpxLayer;
import com.vaadin.addon.leaflet4vaadin.plugins.heatmap.HeatLayer;
import com.vaadin.addon.leaflet4vaadin.types.LatLng;
import com.vaadin.addon.leaflet4vaadin.types.LatLngBounds;
import com.vaadin.flow.component.dependency.NpmPackage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class NewComponentsTest {
    private final LeafletMap map = new LeafletMap();
    private final LatLng a = new LatLng(0, 0);
    private final LatLng b = new LatLng(1, 1);

    private static GpxLayer read(String input) throws IOException {
        return new GpxLayer(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
    }

    @Test void importsAllGeometriesAndDoesNotBridgeGpsGaps() throws Exception {
        var gpx = read("""
                <gpx xmlns="http://www.topografix.com/GPX/1/1" xmlns:ext="urn:custom">
                  <metadata><name>Ignore me</name></metadata>
                  <wpt lat="-8" lon="7"><name>Trailhead</name><ele>124.5</ele></wpt>
                  <trk><name>Two legs</name>
                    <trkseg><trkpt lat="0" lon="0"/><trkpt lat="0" lon="1"/></trkseg>
                    <trkseg><trkpt lat="8" lon="9"/></trkseg>
                    <trkseg><ext:trkpt lat="42" lon="30"/><trkpt lat="0" lon="9"/><trkpt lat="0" lon="10"/></trkseg>
                  </trk>
                  <rte><rtept lat="1" lon="3"/><rtept lat="2" lon="3"/></rte>
                  <rte/><wpt lat="4" lon="-5"/>
                  <extensions><wpt lat="50" lon="50"/></extensions>
                </gpx>
                """);
        assertEquals(4, gpx.children().size());
        var pin = assertInstanceOf(Marker.class, gpx.children().get(0));
        assertEquals(124.5, pin.getLatLng().alt());
        var track = assertInstanceOf(MultiPolyline.class, gpx.children().get(1));
        assertEquals(2, track.getSegments().size());
        assertEquals(222390, track.length(), 2);
        assertEquals(333585, gpx.length(), 3);
        assertEquals(List.of(new LatLng(-8, -5), new LatLng(4, 10)), gpx.getBounds().corners());
        map.addLayer(gpx);
        assertSame(pin, map.findLayer(pin.getUuid()));
        String json = map.getElement().getProperty("mapLayers");
        assertTrue(json.contains("Trailhead") && json.contains("Two legs") && json.contains("multiPolyline"));
        assertFalse(json.contains("Ignore me"));
        map.removeLayer(gpx);
        assertNull(map.findLayer(pin.getUuid()));
    }

    @Test void acceptsGpx10AndNamespaceFreeTracks() throws Exception {
        String wpt = "<wpt lat='45' lon='10'/>";
        assertEquals(1, read("<gpx xmlns='http://www.topografix.com/GPX/1/0'>" + wpt + "</gpx>").children().size());
        assertEquals(0, read("<gpx>" + wpt + "</gpx>").length());
    }

    @Test void rejectsExternalResourcesInvalidPointsAndOversizedGpx() {
        for (String invalid : List.of("<gpx/>", "<rte/>", "<gpx xmlns='urn:unknown'/>",
                "<gpx><wpt lat='45'/></gpx>", "<gpx><wpt lat='92' lon='0'/></gpx>",
                "<gpx><wpt lat='0' lon='181'/></gpx>", "<gpx><wpt lat='0' lon='0'><ele>NaN</ele></wpt></gpx>",
                "<!DOCTYPE gpx><gpx><wpt lat='0' lon='0'/></gpx>",
                "<gpx>" + "<wpt lat='0' lon='0'/>".repeat(5001) + "</gpx>",
                "<gpx><trk><trkseg>" + "<trkpt lat='0' lon='0'/>".repeat(50001) + "</trkseg></trk></gpx>",
                " ".repeat(2 * 1024 * 1024 + 1))) {
            assertThrows(IOException.class, () -> read(invalid));
        }
    }

    @Test void snapshotsSegmentsAndRejectsDegeneratePaths() {
        var segment = new ArrayList<>(List.of(a, b));
        var line = new MultiPolyline(List.of(segment));
        segment.clear();
        assertEquals(List.of(List.of(a, b)), line.getSegments());
        assertThrows(UnsupportedOperationException.class, () -> line.getSegments().get(0).clear());
        assertThrows(IllegalArgumentException.class, () -> new MultiPolyline(List.of()));
        assertThrows(IllegalArgumentException.class, () -> new MultiPolyline(List.of(List.of(a))));
    }

    @Test void serializesControlsIndependentlyOfDrawing() {
        map.setDrawingEnabled(true);
        var before = map.getElement().getProperty("mapTools");
        var entry = new Legend.Entry("Bike path", "#123456");
        map.setLegend(new Legend("Routes", entry));
        map.setCoordinateControl(new CoordinateControl());
        assertTrue(map.getElement().getProperty("mapLegend").contains("Bike path"));
        assertEquals("{\"decimals\":5}", map.getElement().getProperty("mapCoordinates"));
        map.setLegend(null);
        map.setCoordinateControl(null);
        assertEquals("null", map.getElement().getProperty("mapLegend"));
        assertEquals("null", map.getElement().getProperty("mapCoordinates"));
        assertEquals(before, map.getElement().getProperty("mapTools"));
        assertThrows(IllegalArgumentException.class, () -> new Legend("empty"));
        assertThrows(IllegalArgumentException.class, () -> new Legend.Entry(" ", "red"));
        assertThrows(IllegalArgumentException.class, () -> new Legend.Entry("a", "url(x)"));
        assertThrows(IllegalArgumentException.class, () -> new CoordinateControl(-1));
        assertThrows(IllegalArgumentException.class, () -> new CoordinateControl(9));
    }

    @Test void aSingleVideoStartsPausedWithControlsAndLooping() {
        var video = new VideoOverlay("/radar.mp4", new LatLngBounds(a, b));
        map.addLayer(video);
        var layer = JsonParser.parseString(map.getElement().getProperty("mapLayers"))
                .getAsJsonArray().get(0).getAsJsonObject();
        assertFalse(layer.get("autoplay").getAsBoolean());
        assertTrue(layer.get("controls").getAsBoolean());
        assertTrue(layer.get("loop").getAsBoolean());
        assertEquals("/radar.mp4", layer.getAsJsonArray("sources").get(0).getAsString());
    }

    @Test void videoAndHeadingAreValidatedAndSerialized() {
        var bounds = new LatLngBounds(a, b);
        var video = new VideoOverlay(List.of("./a.webm", "/b.mp4"), bounds);
        video.setLoop(false);
        video.setAutoplay(true);
        video.setControls(false);
        video.setOpacity(.4);
        var pin = new Marker(b);
        pin.setRotation(405);
        assertEquals(45, pin.getRotation());
        pin.setRotation(-90);
        assertEquals(270, pin.getRotation());
        map.addLayers(video, pin);
        var payload = JsonParser.parseString(map.getElement().getProperty("mapLayers")).getAsJsonArray();
        var layer = payload.get(0).getAsJsonObject();
        assertEquals(2, layer.getAsJsonArray("sources").size());
        assertTrue(layer.get("autoplay").getAsBoolean());
        assertFalse(layer.get("controls").getAsBoolean());
        assertFalse(layer.get("loop").getAsBoolean());
        assertEquals(.4, layer.get("opacity").getAsDouble());
        assertEquals(270, payload.get(1).getAsJsonObject().get("rotation").getAsDouble());
        assertThrows(IllegalArgumentException.class, () -> new VideoOverlay(List.of(), bounds));
        assertThrows(IllegalArgumentException.class, () -> new VideoOverlay("javascript:x", bounds));
        assertThrows(IllegalArgumentException.class, () -> new VideoOverlay("/x", new LatLngBounds(a)));
        assertThrows(IllegalArgumentException.class, () -> new VideoOverlay("/x", new LatLngBounds(a, new LatLng(1, 0))));
        assertThrows(IllegalArgumentException.class, () -> video.setOpacity(2));
        assertThrows(IllegalArgumentException.class, () -> pin.setRotation(Double.NaN));
    }

    @Test void enginesAreIsolatedAndUnsupportedGroupsFailAtomically() throws IOException {
        var engine = LeafletMap.class.getResourceAsStream("/META-INF/resources/frontend/leaflet4vaadin/leaflet-engine.js");
        assertNotNull(engine);
        String js;
        try (engine) { js = new String(engine.readAllBytes(), StandardCharsets.UTF_8); }
        var annotation = LeafletMap.class.getDeclaredAnnotation(NpmPackage.class);
        assertEquals(LeafletMap.leafletVersion(), annotation.version());
        assertEquals(LeafletMap.supportsLegacyPlugins(), js.contains("leaflet.markercluster"));
        if (LeafletMap.supportsLegacyPlugins()) {
            assertEquals("1.9.4", LeafletMap.leafletVersion());
        } else {
            assertEquals("2.0.0-beta.6", LeafletMap.leafletVersion());
            var pin = new Marker(a);
            var unsupported = new LayerGroup(new HeatLayer(List.of(a), 10));
            assertThrows(UnsupportedOperationException.class, () -> map.addLayers(pin, unsupported));
            assertNull(map.findLayer(pin.getUuid()));
            assertTrue(map.getLayers().isEmpty());
        }
    }
}
