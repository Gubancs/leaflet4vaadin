package com.gaborkokeny.probe;

import com.vaadin.addon.leaflet4vaadin.LeafletMap;
import com.vaadin.addon.leaflet4vaadin.control.CoordinateControl;
import com.vaadin.addon.leaflet4vaadin.control.Legend;
import com.vaadin.addon.leaflet4vaadin.i18n.LeafletI18n;
import com.vaadin.addon.leaflet4vaadin.layer.map.options.DefaultMapOptions;
import com.vaadin.addon.leaflet4vaadin.layer.raster.VideoOverlay;
import com.vaadin.addon.leaflet4vaadin.layer.raster.WmsLayer;
import com.vaadin.addon.leaflet4vaadin.layer.ui.marker.Marker;
import com.vaadin.addon.leaflet4vaadin.plugins.gpx.GpxLayer;
import com.vaadin.addon.leaflet4vaadin.types.Icon;
import com.vaadin.addon.leaflet4vaadin.types.LatLng;
import com.vaadin.addon.leaflet4vaadin.types.LatLngBounds;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.NativeButton;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.router.Route;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Route("")
public class ProbeView extends Div {
    private static final String TRACK = """
            <gpx xmlns="http://www.topografix.com/GPX/1/1"><trk>
              <trkseg><trkpt lat="1" lon="-2"/><trkpt lat="1" lon="-1"/></trkseg>
              <trkseg><trkpt lat="1" lon="1"/><trkpt lat="1" lon="2"/></trkseg>
            </trk></gpx>
            """;

    public ProbeView() throws IOException {
        var options = new DefaultMapOptions();
        options.setZoom(6);
        options.setScaleControl(true);
        options.setLayersControl(true);
        var map = new LeafletMap(options);
        map.setI18n(new LeafletI18n("Map", "Zoom in", "Zoom out", "Layers",
                "Fullscreen", "Details", "Dismiss details"));
        map.setHeight("540px");
        map.setWidthFull();
        var status = new Span();
        status.setId("event");
        map.whenReady(e -> status.setText(LeafletMap.leafletVersion()));
        map.onDrawing(e -> status.setText("Drawn"));
        map.onClick(e -> status.setText("Clicked"));
        var track = new GpxLayer(new ByteArrayInputStream(TRACK.getBytes(StandardCharsets.UTF_8)));
        track.setName("GPS");
        var marker = new Marker(new LatLng(0, 0));
        marker.setRotation(45);
        marker.setLabel("↑");
        marker.bindPopup("Centre");
        var video = new VideoOverlay("/sample.mp4",
                new LatLngBounds(new LatLng(-2, -2), new LatLng(-1, -1)));
        var arrow = new Marker(new LatLng(0, 2));
        arrow.setTitle("Heading");
        arrow.setIcon(new Icon("/arrow.svg", 24, 36, 12, 30));
        arrow.setRotation(90);
        arrow.bindPopup("East");
        map.addLayers(new WmsLayer("/wms", "trails", "Local fixture"), track, marker, arrow, video);
        map.setDrawingEnabled(true);
        controls(map, true);
        add(map, new NativeButton("Hide", e -> controls(map, false)),
                new NativeButton("Show", e -> controls(map, true)), status);
        if (LeafletMap.supportsLegacyPlugins()) {
            add(new NativeButton("Toolbar", e -> map.setLeafletDrawEnabled(true)));
        }
    }

    private static void controls(LeafletMap map, boolean visible) {
        map.setLegend(visible ? new Legend("Track", new Legend.Entry("<path>", "#00775b")) : null);
        map.setCoordinateControl(visible ? new CoordinateControl(3) : null);
    }
}
