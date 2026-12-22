package com.vaadin.addon.leaflet4vaadin.plugins.gpx;

import com.vaadin.addon.leaflet4vaadin.internal.MapXml;
import com.vaadin.addon.leaflet4vaadin.layer.Layer;
import com.vaadin.addon.leaflet4vaadin.layer.groups.LayerGroup;
import com.vaadin.addon.leaflet4vaadin.layer.ui.marker.Marker;
import com.vaadin.addon.leaflet4vaadin.layer.vectors.MultiPolyline;
import com.vaadin.addon.leaflet4vaadin.types.LatLng;
import com.vaadin.addon.leaflet4vaadin.types.LatLngBounds;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import org.w3c.dom.Element;

/**
 * GPX 1.0 and 1.1 waypoints, routes and segmented tracks. Reads and closes the
 * supplied stream. Track timestamps, extensions and external links are ignored.
 */
public final class GpxLayer extends LayerGroup {
    private static final int MAX_BYTES = 2 * 1024 * 1024;
    private static final Set<String> NAMESPACES = Set.of(
            "http://www.topografix.com/GPX/1/0", "http://www.topografix.com/GPX/1/1");

    public GpxLayer(InputStream input) throws IOException {
        super(read(input));
    }

    /** Includes waypoints and all segments with at least two points. */
    public LatLngBounds getBounds() {
        var bounds = new LatLngBounds();
        for (var layer : children()) {
            if (layer instanceof Marker pin) bounds.extend(pin.getLatLng());
            else bounds.extend(((MultiPolyline) layer).getBounds());
        }
        return bounds;
    }

    /** Combined horizontal distance of tracks and routes in metres. */
    public double length() {
        return children().stream().filter(MultiPolyline.class::isInstance)
                .map(MultiPolyline.class::cast).mapToDouble(MultiPolyline::length).sum();
    }

    private static Layer[] read(InputStream input) throws IOException {
        try (input) {
            byte[] data = input.readNBytes(MAX_BYTES + 1);
            if (data.length > MAX_BYTES) throw new IOException("GPX exceeds 2 MiB");
            var root = MapXml.root(data);
            if (!"gpx".equals(root.getLocalName()) ||
                    (root.getNamespaceURI() != null && !NAMESPACES.contains(root.getNamespaceURI()))) {
                throw new IOException("Expected a GPX document");
            }
            var layers = new ArrayList<Layer>();
            var reader = new Reader();
            for (var element : childrenOf(root)) {
                Layer layer;
                String name = value(element, "name");
                switch (element.getLocalName()) {
                    case "wpt" -> {
                        var pin = new Marker(reader.point(element));
                        if (!name.isEmpty()) pin.setTitle(name);
                        layer = pin;
                    }
                    case "rte" -> layer = path(List.of(reader.segment(element, "rtept")));
                    case "trk" -> {
                        var segments = new ArrayList<List<LatLng>>();
                        for (var child : childrenOf(element)) {
                            if ("trkseg".equals(child.getLocalName())) segments.add(reader.segment(child, "trkpt"));
                        }
                        layer = path(segments);
                    }
                    default -> { continue; }
                }
                if (layer == null) continue;
                if (!name.isEmpty()) layer.bindPopup(name);
                if (layers.size() >= 5000) throw new IOException("Too many GPX layers");
                layers.add(layer);
            }
            if (layers.isEmpty()) throw new IOException("No drawable GPX geometry");
            return layers.toArray(Layer[]::new);
        } catch (IllegalArgumentException e) {
            throw new IOException("Invalid GPX coordinate", e);
        }
    }

    private static Layer path(List<List<LatLng>> segments) {
        var lines = segments.stream().filter(s -> s.size() >= 2).toList();
        return lines.isEmpty() ? null : new MultiPolyline(lines);
    }

    private static List<Element> childrenOf(Element parent) {
        var children = new ArrayList<Element>();
        for (var child = parent.getFirstChild(); child != null; child = child.getNextSibling()) {
            if (child instanceof Element e && Objects.equals(parent.getNamespaceURI(), e.getNamespaceURI())) {
                children.add(e);
            }
        }
        return children;
    }

    private static String value(Element element, String key) {
        for (var child : childrenOf(element)) {
            if (child.getLocalName().equals(key)) return child.getTextContent().strip();
        }
        return "";
    }

    private static final class Reader {
        private int count;

        private List<LatLng> segment(Element parent, String tag) throws IOException {
            var points = new ArrayList<LatLng>();
            for (var child : childrenOf(parent)) {
                if (tag.equals(child.getLocalName())) points.add(point(child));
            }
            return points;
        }

        private LatLng point(Element element) throws IOException {
            if (++count > 50_000) throw new IOException("Too many GPX points");
            double lat = Double.parseDouble(element.getAttribute("lat"));
            double lng = Double.parseDouble(element.getAttribute("lon"));
            if (Math.abs(lng) > 180) throw new IOException("GPX longitude out of range");
            String elevation = value(element, "ele");
            return new LatLng(lat, lng, elevation.isEmpty() ? null : Double.valueOf(elevation));
        }
    }
}
