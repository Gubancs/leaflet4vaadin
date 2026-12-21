package com.vaadin.addon.leaflet4vaadin;

import static org.junit.jupiter.api.Assertions.*;

import com.vaadin.addon.leaflet4vaadin.types.LatLng;
import com.vaadin.addon.leaflet4vaadin.types.LatLngBounds;
import java.util.List;
import org.junit.jupiter.api.Test;

class GeometryTest {
    @Test void extendNeverAddsTheOriginAndTracksEachExtreme() {
        var box = new LatLngBounds();
        assertTrue(box.isEmpty());
        assertFalse(box.contains(new LatLng(0, 0)));
        assertThrows(IllegalStateException.class, box::getCenter);
        box.extend(new LatLng(47, 19), new LatLng(46, 22));
        box.extend(new LatLngBounds(List.of(new LatLng(48, 21))));
        assertEquals(new LatLng(46, 19), box.getSouthWest());
        assertEquals(new LatLng(48, 22), box.getNorthEast());
        assertEquals(new LatLng(48, 19), box.getNorthWest());
        assertEquals(new LatLng(46, 22), box.getSouthEast());
        for (var point : box.corners()) assertTrue(box.contains(point));
        for (var point : List.of(new LatLng(44, 21), new LatLng(50, 21),
                new LatLng(47, 18), new LatLng(47, 23))) assertFalse(box.contains(point));
    }

    @Test void distanceMatchesLeafletAndHandlesTheDateLine() {
        var a = LatLng.latlng(0, 179);
        var b = LatLng.latlng(0, 181, 345.25);
        assertEquals(222389.85, a.distanceTo(b), .02);
        assertEquals(a.distanceTo(b), b.distanceTo(a));
        assertEquals(0, a.getAltitude());
        assertEquals(345.25, b.getAlt());
        assertEquals(0, b.getLat());
        assertEquals(181, b.getLng());
        assertEquals(180, new LatLngBounds(a, b).getCenter().lng());
    }

    @Test void invalidCoordinatesFailBeforeSerialization() {
        for (double value : new double[]{Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY}) {
            assertThrows(IllegalArgumentException.class, () -> new LatLng(value, 0));
            assertThrows(IllegalArgumentException.class, () -> new LatLng(0, value));
            assertThrows(IllegalArgumentException.class, () -> new LatLng(0, 0, value));
        }
        assertThrows(IllegalArgumentException.class, () -> new LatLng(91, 1));
    }
}
