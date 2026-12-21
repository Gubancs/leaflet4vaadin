package com.vaadin.addon.leaflet4vaadin.layer.raster;

import com.vaadin.addon.leaflet4vaadin.layer.Layer;
import java.util.Objects;

/** An XYZ tile source. Provide the attribution required by your provider. */
public final class TileLayer extends Layer {
    public static final String OPEN_STREET_MAP = "https://tile.openstreetmap.org/{z}/{x}/{y}.png";
    private final String url;
    private final String attribution;
    private double opacity = 1;

    public TileLayer(String url, String attribution) {
        super("tiles");
        this.url = checkedUrl(url);
        this.attribution = Objects.requireNonNull(attribution);
    }

    static String checkedUrl(String url) {
        if (!url.matches("(?:https?://|/(?!/)|\\./)[^\\s\\\\]+")) {
            throw new IllegalArgumentException("Expected an HTTP(S) or local resource URL");
        }
        return url;
    }

    public void setOpacity(double opacity) { this.opacity = opacity(opacity); }
}
