package com.vaadin.addon.leaflet4vaadin.control;

import java.io.Serializable;

/** Shows the pointer position, or the map centre during keyboard and touch navigation. */
public record CoordinateControl(int decimals) implements Serializable {
    public CoordinateControl {
        if (decimals < 0 || decimals > 8) throw new IllegalArgumentException("Expected 0 to 8 decimal places");
    }

    public CoordinateControl() { this(5); }
}
