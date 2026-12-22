package com.vaadin.addon.leaflet4vaadin.layer.raster;

import com.vaadin.addon.leaflet4vaadin.layer.Layer;
import com.vaadin.addon.leaflet4vaadin.types.LatLng;
import com.vaadin.addon.leaflet4vaadin.types.LatLngBounds;
import java.util.List;

/** A georeferenced, muted video. Alternative encodings are tried in order. */
public final class VideoOverlay extends Layer {
    private final List<String> sources;
    private final List<LatLng> bounds;
    private double opacity = 1;
    private boolean loop = true;
    private boolean autoplay;
    private boolean controls = true;

    public VideoOverlay(String url, LatLngBounds bounds) { this(List.of(url), bounds); }

    public VideoOverlay(List<String> sources, LatLngBounds bounds) {
        super("video");
        if (sources.isEmpty()) throw new IllegalArgumentException("Missing video source");
        this.sources = sources.stream().map(TileLayer::checkedUrl).toList();
        if (bounds.getWest() == bounds.getEast() || bounds.getSouth() == bounds.getNorth()) {
            throw new IllegalArgumentException("Video bounds must have an area");
        }
        this.bounds = bounds.corners();
    }

    public void setOpacity(double opacity) { this.opacity = opacity(opacity); }
    public void setLoop(boolean loop) { this.loop = loop; }
    public void setAutoplay(boolean autoplay) { this.autoplay = autoplay; }
    public void setControls(boolean controls) { this.controls = controls; }
}
