package com.vaadin.addon.leaflet4vaadin;

import com.vaadin.addon.leaflet4vaadin.layer.Layer;
import com.vaadin.addon.leaflet4vaadin.types.LatLng;
import com.vaadin.flow.component.ComponentEvent;
import java.util.Optional;

/** Validated client event. Location is the event position or current map centre. */
public final class MapEvent extends ComponentEvent<LeafletMap> {
    public enum Type { LAYER_ADD, LAYER_REMOVE, READY, CLICK, DOUBLE_CLICK, CONTEXT_MENU, MOVE_END, ZOOM_END, DRAG_END,
        POPUP_OPEN, POPUP_CLOSE, SHOW, HIDE, LOCATION, LOCATION_ERROR, TILE_ERROR }

    private final Type type;
    private final LatLng location;
    private final Layer layer;
    private final int zoom;

    MapEvent(LeafletMap map, Type type, LatLng location, Layer layer, int zoom) {
        super(map, type != Type.LAYER_ADD && type != Type.LAYER_REMOVE);
        this.type = type;
        this.location = location;
        this.layer = layer;
        this.zoom = zoom;
    }

    public Type getType() { return type; }
    public LatLng getLatLng() { return location; }
    public Optional<Layer> getLayer() { return Optional.ofNullable(layer); }
    public int getZoom() { return zoom; }
}
