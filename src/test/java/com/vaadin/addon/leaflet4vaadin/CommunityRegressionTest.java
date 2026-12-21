package com.vaadin.addon.leaflet4vaadin;

import static org.junit.jupiter.api.Assertions.*;

import com.vaadin.addon.leaflet4vaadin.i18n.LeafletI18n;
import com.vaadin.addon.leaflet4vaadin.layer.groups.GeoJSON;
import com.vaadin.addon.leaflet4vaadin.layer.raster.WmsLayer;
import com.vaadin.addon.leaflet4vaadin.layer.ui.marker.Marker;
import com.vaadin.addon.leaflet4vaadin.layer.vectors.MultiPolygon;
import com.vaadin.addon.leaflet4vaadin.types.Icon;
import com.vaadin.addon.leaflet4vaadin.types.LatLng;
import com.vaadin.addon.leaflet4vaadin.types.LatLngBounds;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class CommunityRegressionTest {
    private final LeafletMap map = new LeafletMap();
    private final Marker pin = new Marker(new LatLng(47, 19, 110.0));

    @com.vaadin.flow.component.Tag("div")
    public static final class Details extends com.vaadin.flow.component.Component {}

    @Test void localizedControlsAndOpenFlowPopupsBelongToOneInstance() {
        var content = new Details();
        map.addLayer(pin);
        map.bindPopup(pin, content);
        var hu = new LeafletI18n("Térkép", "Nagyítás", "Kicsinyítés", "Rétegek",
                "Teljes képernyő", "Részletek", "Bezárás");
        map.setI18n(hu);
        assertEquals(hu.map(), map.getElement().getAttribute("aria-label"));
        assertTrue(map.getElement().getProperty("mapLabels").contains(hu.layers()));
        var popup = content.getElement().getParent();
        assertEquals(hu.details(), popup.getAttribute("aria-label"));
        assertEquals(hu.close(), popup.getChild(0).getAttribute("aria-label"));
        assertEquals("Interactive map", new LeafletMap().getElement().getAttribute("aria-label"));
    }

    @Test void flowPopupReleasesItsComponentWhenReplacedOrRemoved() {
        var content = new Details();
        pin.bindPopup("Old");
        assertThrows(IllegalArgumentException.class, () -> map.bindPopup(pin, content));
        map.addLayer(pin);
        map.bindPopup(pin, content);
        assertFalse(map.getElement().getProperty("mapLayers").contains("Old"));
        assertTrue(content.getElement().getParent().hasAttribute("data-popup-for"));
        assertThrows(IllegalArgumentException.class, () -> map.bindPopup(pin, content));
        assertThrows(IllegalArgumentException.class, () -> map.bindPopup(pin, map));
        var replacement = new Details();
        map.bindPopup(pin, replacement);
        assertNull(content.getElement().getParent());
        map.removeLayer(pin);
        assertNull(replacement.getElement().getParent());
        map.addLayer(pin);
        map.bindPopup(pin, replacement);
        map.clearLayers();
        assertNull(replacement.getElement().getParent());
    }

    @Test void markerAndGeoJsonIconsAndPermanentTooltip() {
        var icon = new Icon("./images/triangle.svg", 30, 40);
        assertEquals(15, icon.anchorX());
        assertEquals(40, icon.anchorY());
        pin.setIcon(icon);
        pin.bindTooltip("A", true, "label-a");
        var geo = new GeoJSON("{\"type\":\"Point\",\"coordinates\":[19,47]}");
        geo.setIcon(icon);
        map.addLayers(pin, geo);
        String payload = map.getElement().getProperty("mapLayers");
        assertEquals(2, payload.split("triangle.svg").length - 1);
        assertTrue(payload.contains("\"permanent\":true"));
        assertTrue(payload.contains("\"tooltipClass\":\"label-a\""));
        assertThrows(IllegalArgumentException.class, () -> pin.bindTooltip("Hello", true, "<script>"));
        assertThrows(IllegalArgumentException.class, () -> new Icon("javascript:alert(1)", 32, 32));
        for (int bad : List.of(0, 4097)) {
            assertThrows(IllegalArgumentException.class, () -> new Icon("images/a.png", bad, 20));
            assertThrows(IllegalArgumentException.class, () -> new Icon("images/a.png", 20, bad));
        }
    }

    @Test void layerEventsAreTypedAndServerDataIsPrivate() {
        var changes = new ArrayList<MapEvent>();
        map.on(MapEvent.Type.LAYER_ADD, changes::add);
        map.on(MapEvent.Type.LAYER_REMOVE, changes::add);
        map.addLayer(pin);
        map.setLayerData(pin, "internal-place-id");
        assertEquals("internal-place-id", map.getLayerData(pin, String.class));
        map.refresh();
        assertFalse(map.getElement().getProperty("mapLayers").contains("internal-place-id"));
        map.report("LAYER_REMOVE", pin.getUuid(), 0, 0, 2, 1);
        map.closePopup();
        map.clearLayers();
        assertNull(map.getLayerData(pin, String.class));
        assertEquals(2, changes.size());
        for (var event : changes) {
            assertSame(pin, event.getLayer().orElseThrow());
            assertFalse(event.isFromClient());
        }
    }

    @Test void multipolygonExtendsAllFourEdgesWithoutAddingZero() throws Exception {
        var a = new LatLng(49, 16);
        var b = new LatLng(52, 16);
        var c = new LatLng(48, 20);
        var ring = List.of(a,b,c);
        var other = List.of(new LatLng(55, 22), new LatLng(45, 28), new LatLng(50, 9));
        var box = LatLngBounds.class.getDeclaredConstructor().newInstance();
        box.extend(new LatLngBounds(ring));
        box.extend(new LatLngBounds(other));
        assertEquals(new LatLng(45, 9), box.getSouthWest());
        assertEquals(new LatLng(55, 28), box.getNorthEast());
        assertEquals(box.corners(), new MultiPolygon(List.of(ring, other)).getBounds().corners());
        assertThrows(IllegalArgumentException.class, () -> new MultiPolygon(List.of()));
    }

    @Test void wmsPreservesQualifiedLayerNamesAndVersion() {
        String url = "https://example.org/geoserver/wms";
        var tiles = new WmsLayer(url, "AA:AAB", "Provider");
        tiles.setVersion("1.1.1");
        tiles.setVersion("1.3.0");
        tiles.setFormat("image/png");
        tiles.setTransparent(true);
        tiles.setStyles("topographic");
        tiles.setOpacity(.7);
        map.addLayer(tiles);
        String payload = map.getElement().getProperty("mapLayers");
        assertTrue(payload.contains("\"layers\":\"AA:AAB\""));
        assertTrue(payload.contains("\"version\":\"1.3.0\""));
        assertThrows(IllegalArgumentException.class, () -> new WmsLayer(url, "", ""));
        assertThrows(IllegalArgumentException.class, () -> tiles.setVersion("0.0"));
    }

    @Test void packagedFrontendUsesNativeElementAndBundledStyles() throws Exception {
        String base = "/META-INF/resources/frontend/leaflet4vaadin/";
        try (var js = LeafletMap.class.getResourceAsStream(base + "leaflet-map.js");
             var css = LeafletMap.class.getResourceAsStream(base + "leaflet-map.css")) {
            assertNotNull(js);
            assertNotNull(css);
            assertTrue(new String(js.readAllBytes()).contains("customElements.define('leaflet-map'"));
            assertTrue(new String(css.readAllBytes()).contains("isolation: isolate"));
        }
    }
}
