package com.vaadin.addon.leaflet4vaadin.layer.raster;

import com.vaadin.addon.leaflet4vaadin.layer.Layer;
import java.util.Objects;

/** WMS overlay in the map CRS. Leaflet handles SRS/CRS and axis order. */
public final class WmsLayer extends Layer {
    private final String url;
    private final String layers;
    private final String attribution;
    private String version = "1.1.1";
    private String format = "image/png";
    private String styles = "";
    private boolean transparent = true;
    private double opacity = 1;

    public WmsLayer(String url, String layers, String attribution) {
        super("wms");
        this.url = TileLayer.checkedUrl(url);
        if (layers.isBlank()) throw new IllegalArgumentException("Missing WMS layer name");
        this.layers = layers;
        this.attribution = Objects.requireNonNull(attribution);
    }

    public void setVersion(String value) {
        if (!"1.1.1".equals(value) && !"1.3.0".equals(value)) throw new IllegalArgumentException("Unknown WMS version");
        version = value;
    }

    public void setStyles(String value) { styles = Objects.requireNonNull(value); }
    public void setTransparent(boolean value) { transparent = value; }
    public void setFormat(String value) { format = Objects.requireNonNull(value); }
    public void setOpacity(double value) { opacity = opacity(value); }
}
