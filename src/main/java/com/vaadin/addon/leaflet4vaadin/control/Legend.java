package com.vaadin.addon.leaflet4vaadin.control;

import com.vaadin.addon.leaflet4vaadin.types.CssColor;
import java.io.Serializable;
import java.util.List;
import java.util.Objects;

/** Plain-text legend with ordered entries, displayed in the map's bottom right corner. */
public record Legend(String title, List<Entry> entries) implements Serializable {
    public Legend {
        Objects.requireNonNull(title);
        entries = List.copyOf(entries);
        if (entries.isEmpty()) throw new IllegalArgumentException("Empty legend");
    }

    public Legend(String title, Entry... entries) { this(title, List.of(entries)); }

    public record Entry(String label, String color) implements Serializable {
        public Entry {
            if (label.isBlank()) throw new IllegalArgumentException("Missing legend entry label");
            CssColor.validate(color);
        }
    }
}
