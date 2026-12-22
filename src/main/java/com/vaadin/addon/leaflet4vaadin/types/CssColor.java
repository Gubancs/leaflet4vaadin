package com.vaadin.addon.leaflet4vaadin.types;

/** Shared color validation for vector layers, markers and legend swatches. */
public final class CssColor {
    private CssColor() {}

    public static String validate(String value) {
        if (!value.matches("#(?:[a-fA-F0-9]{3}|[a-fA-F0-9]{6}|[a-fA-F0-9]{8})|[a-zA-Z]{1,24}")) {
            throw new IllegalArgumentException("Use a named CSS color or hex value");
        }
        return value;
    }
}
