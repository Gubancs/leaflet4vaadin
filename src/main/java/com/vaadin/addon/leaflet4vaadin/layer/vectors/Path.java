package com.vaadin.addon.leaflet4vaadin.layer.vectors;

import com.vaadin.addon.leaflet4vaadin.layer.Layer;

/** Shared SVG and canvas styling. Weight is in screen pixels. */
public abstract class Path extends Layer {
    private String color = "#006cfa";
    private String fillColor;
    private double weight = 3;
    private double opacity = 1;
    private double fillOpacity = 0.2;
    private String dashArray;
    private boolean interactive = true;

    protected Path(String type) { super(type); }
    public void setColor(String color) { this.color = color(color); }
    public void setFillColor(String color) { fillColor = color(color); }
    public void setOpacity(double value) { opacity = opacity(value); }
    public void setFillOpacity(double value) { fillOpacity = opacity(value); }
    public void setWeight(double value) { weight = positive(value); }
    public void setInteractive(boolean value) { interactive = value; }
    public void setDashArray(String value) {
        if (!value.matches("[0-9 ,.]+")) throw new IllegalArgumentException("Invalid dash array");
        dashArray = value;
    }
}
