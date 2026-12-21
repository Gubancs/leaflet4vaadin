package com.vaadin.addon.leaflet4vaadin.layer.groups;

import com.vaadin.addon.leaflet4vaadin.layer.Layer;
import java.util.List;

/** Fixed membership keeps the layer tree acyclic. Use a new group when membership changes. */
public class LayerGroup extends Layer {
    private final List<Layer> children;

    public LayerGroup(Layer... layers) { this("group", layers); }

    protected LayerGroup(String type, Layer... layers) {
        super(type);
        children = List.of(layers);
    }

    @Override
    public final List<Layer> children() { return children; }
}
