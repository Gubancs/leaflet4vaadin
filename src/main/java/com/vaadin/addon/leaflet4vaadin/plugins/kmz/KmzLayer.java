package com.vaadin.addon.leaflet4vaadin.plugins.kmz;

import com.vaadin.addon.leaflet4vaadin.layer.Layer;
import com.vaadin.addon.leaflet4vaadin.layer.groups.LayerGroup;
import com.vaadin.addon.leaflet4vaadin.layer.ui.marker.Marker;
import com.vaadin.addon.leaflet4vaadin.layer.vectors.Polygon;
import com.vaadin.addon.leaflet4vaadin.layer.vectors.Polyline;
import com.vaadin.addon.leaflet4vaadin.types.LatLng;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.zip.ZipInputStream;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import org.w3c.dom.Element;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

/**
 * Reads placemark names, points, lines and polygons from the first KML in a KMZ.
 * External resources, styles, embedded images and network links are ignored.
 * The constructor consumes and closes the stream.
 */
public final class KmzLayer extends LayerGroup {
    private static final int MAX_BYTES = 2 * 1024 * 1024;

    public KmzLayer(InputStream input) throws IOException {
        super(parse(firstDocument(input)));
    }

    private static byte[] firstDocument(InputStream input) throws IOException {
        try (var zip = new ZipInputStream(input)) {
            int remaining = MAX_BYTES;
            for (int i = 0; i < 128; i++) {
                var entry = zip.getNextEntry();
                if (entry == null) break;
                byte[] bytes = zip.readNBytes(remaining + 1);
                remaining -= bytes.length;
                if (remaining < 0) throw new IOException("KMZ exceeds the 2 MiB expanded data limit");
                if (entry.getName().toLowerCase(Locale.ROOT).endsWith(".kml")) return bytes;
            }
        }
        throw new IOException("No KML document in the first 128 entries");
    }

    private static Layer[] parse(byte[] kml) throws IOException {
        try {
            var factory = DocumentBuilderFactory.newNSInstance();
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
            factory.setAttribute("jdk.xml.maxElementDepth", "48");
            var builder = factory.newDocumentBuilder();
            builder.setErrorHandler(new DefaultHandler());
            var document = builder.parse(new ByteArrayInputStream(kml));
            var layers = new ArrayList<Layer>();
            for (var place : elements(document.getDocumentElement(), "Placemark")) {
                var names = elements(place, "name");
                String name = names.isEmpty() ? "" : names.get(0).getTextContent().strip();
                for (var point : elements(place, "Point")) {
                    var marker = new Marker(coordinates(point).get(0));
                    if (!name.isBlank()) marker.setTitle(name);
                    add(layers, marker, name);
                }
                for (var line : elements(place, "LineString")) {
                    add(layers, new Polyline(coordinates(line)), name);
                }
                for (var polygon : elements(place, "Polygon")) {
                    var outer = coordinates(elements(polygon, "outerBoundaryIs").get(0));
                    var holes = elements(polygon, "innerBoundaryIs").stream().map(KmzLayer::coordinates).toList();
                    add(layers, new Polygon(outer, holes), name);
                }
            }
            if (layers.isEmpty()) throw new IOException("No supported placemark geometry");
            return layers.toArray(Layer[]::new);
        } catch (ParserConfigurationException | SAXException | IllegalArgumentException | IndexOutOfBoundsException e) {
            throw new IOException("Invalid KML", e);
        }
    }

    private static List<Element> elements(Element root, String tag) {
        var nodes = root.getElementsByTagNameNS("*", tag);
        var results = new ArrayList<Element>();
        for (int i = 0; i < nodes.getLength(); i++) results.add((Element) nodes.item(i));
        return results;
    }

    private static void add(List<Layer> result, Layer layer, String name) throws IOException {
        if (result.size() >= 5000) throw new IOException("Too many placemark geometries");
        if (!name.isBlank()) layer.bindPopup(name);
        result.add(layer);
    }

    private static List<LatLng> coordinates(Element geometry) {
        var values = elements(geometry, "coordinates").get(0).getTextContent().strip();
        var points = new ArrayList<LatLng>();
        for (String token : values.split("\\s+")) {
            String[] tuple = token.split(",");
            Double altitude = tuple.length > 2 ? Double.valueOf(tuple[2]) : null;
            points.add(new LatLng(Double.parseDouble(tuple[1]), Double.parseDouble(tuple[0]), altitude));
        }
        return points;
    }
}
