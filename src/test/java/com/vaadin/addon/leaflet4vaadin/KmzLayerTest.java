package com.vaadin.addon.leaflet4vaadin;

import static org.junit.jupiter.api.Assertions.*;

import com.vaadin.addon.leaflet4vaadin.layer.ui.marker.Marker;
import com.vaadin.addon.leaflet4vaadin.layer.vectors.Polygon;
import com.vaadin.addon.leaflet4vaadin.layer.vectors.Polyline;
import com.vaadin.addon.leaflet4vaadin.plugins.kmz.KmzLayer;
import com.vaadin.addon.leaflet4vaadin.types.LatLng;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import org.junit.jupiter.api.Test;

class KmzLayerTest {
    private static KmzLayer load(String xml) throws IOException {
        var bytes = new ByteArrayOutputStream();
        try (var zip = new ZipOutputStream(bytes)) {
            zip.putNextEntry(new ZipEntry("images/"));
            zip.putNextEntry(new ZipEntry("places.KML"));
            zip.write(xml.getBytes(StandardCharsets.UTF_8));
        }
        return new KmzLayer(new ByteArrayInputStream(bytes.toByteArray()));
    }

    @Test void importsOriginalCapitalsExample() throws IOException {
        var group = new KmzLayer(getClass().getResourceAsStream("/capitals.kmz"));
        assertEquals(5, group.children().size());
        var berlin = assertInstanceOf(Marker.class, group.children().get(1));
        assertEquals(new LatLng(52.520031, 13.404782, 0.0), berlin.getLatLng());
        var map = new LeafletMap();
        map.addLayer(group);
        assertSame(berlin, map.findLayer(berlin.getUuid()));
        assertTrue(map.getElement().getProperty("mapLayers").contains("Berlino"));
    }

    @Test void handlesMultiGeometryAndInnerRings() throws IOException {
        var group = load("""
                <kml><Placemark><MultiGeometry>
                  <Point><coordinates>19,47</coordinates></Point>
                  <LineString><coordinates>19,47 19,48</coordinates></LineString>
                  <Polygon>
                    <outerBoundaryIs><LinearRing><coordinates>0,0 8,0 0,8 0,0</coordinates></LinearRing></outerBoundaryIs>
                    <innerBoundaryIs><LinearRing><coordinates>1,1 2,1 1,2 1,1</coordinates></LinearRing></innerBoundaryIs>
                  </Polygon>
                </MultiGeometry></Placemark></kml>
                """);
        assertEquals(3, group.children().size());
        assertInstanceOf(Polyline.class, group.children().get(1));
        assertEquals(8, assertInstanceOf(Polygon.class, group.children().get(2)).getBounds().getNorth());
    }

    @Test void rejectsInvalidOversizedAndUnsupportedInput() {
        assertThrows(IOException.class, () -> new KmzLayer(new ByteArrayInputStream(new byte[0])));
        assertThrows(IOException.class, () -> load(" ".repeat(2 * 1024 * 1024 + 1)));
        assertThrows(IOException.class, () -> load("<!DOCTYPE kml><kml/>"));
        assertThrows(IOException.class, () -> load("<kml><NetworkLink/></kml>"));
        assertThrows(IOException.class, () -> load("<kml><Placemark><Point/></Placemark></kml>"));
        assertThrows(IOException.class, () -> load("<kml><Placemark><Point><coordinates>1,95</coordinates></Point></Placemark></kml>"));
    }
}
