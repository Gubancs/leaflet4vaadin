package com.vaadin.addon.leaflet4vaadin.types;

import java.io.Serializable;
import java.util.Objects;

/** PNG, SVG or other browser image. Local URLs resolve against the app's base URL. */
public record Icon(String url, int width, int height, int anchorX, int anchorY) implements Serializable {
    public Icon {
        Objects.requireNonNull(url);
        if (!url.matches("(?:https?://|/(?!/)|\\./|[a-zA-Z0-9_-]+/)[^\\s\\\\]+")
                || width < 1 || height < 1 || width > 4096 || height > 4096) {
            throw new IllegalArgumentException("Invalid icon URL or dimensions");
        }
    }

    public Icon(String url, int width, int height) {
        this(url, width, height, width / 2, height);
    }
}
