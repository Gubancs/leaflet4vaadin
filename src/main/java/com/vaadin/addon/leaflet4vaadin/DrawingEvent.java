package com.vaadin.addon.leaflet4vaadin;

import com.vaadin.flow.component.ComponentEvent;

/** Fired on finish, vertex edits and explicit deletion. */
public final class DrawingEvent extends ComponentEvent<LeafletMap> {
    private final Drawing drawing;

    DrawingEvent(LeafletMap map, Drawing drawing) {
        super(map, true);
        this.drawing = drawing;
    }

    public Drawing getDrawing() { return drawing; }
}
