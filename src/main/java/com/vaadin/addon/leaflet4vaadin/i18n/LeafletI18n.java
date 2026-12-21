package com.vaadin.addon.leaflet4vaadin.i18n;

import java.io.Serializable;
import java.util.Objects;

/** Per-map labels for Leaflet controls and accessible popup actions. */
public record LeafletI18n(String map, String zoomIn, String zoomOut, String layers,
        String fullscreen, String details, String close) implements Serializable {
    public LeafletI18n {
        Objects.requireNonNull(map);
        Objects.requireNonNull(zoomIn);
        Objects.requireNonNull(zoomOut);
        Objects.requireNonNull(layers);
        Objects.requireNonNull(fullscreen);
        Objects.requireNonNull(details);
        Objects.requireNonNull(close);
    }

    public static LeafletI18n createDefault() {
        return new LeafletI18n("Interactive map", "Zoom in", "Zoom out", "Layers",
                "Toggle fullscreen", "Marker details", "Close popup");
    }
}
