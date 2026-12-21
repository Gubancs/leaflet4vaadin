package com.vaadin.addon.leaflet4vaadin.layer.raster;

import com.vaadin.addon.leaflet4vaadin.layer.Layer;
import com.vaadin.addon.leaflet4vaadin.types.LatLng;
import com.vaadin.addon.leaflet4vaadin.types.LatLngBounds;
import java.util.List;

public final class ImageOverlay extends Layer {
    private final String url;
    private final List<LatLng> bounds;
    private double opacity = 1;

    public ImageOverlay(String url, LatLngBounds bounds) {
        super("image");
        this.url = TileLayer.checkedUrl(url);
        this.bounds = bounds.corners();
    }

    public void setOpacity(double opacity) { this.opacity = opacity(opacity); }
}
