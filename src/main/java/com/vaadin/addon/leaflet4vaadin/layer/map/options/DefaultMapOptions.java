package com.vaadin.addon.leaflet4vaadin.layer.map.options;

import com.vaadin.addon.leaflet4vaadin.types.LatLng;
import com.vaadin.addon.leaflet4vaadin.types.LatLngBounds;

public final class DefaultMapOptions implements MapOptions {
    private LatLng center = new LatLng(0, 0);
    private int zoom = 2;
    private int minZoom;
    private int maxZoom = 19;
    private LatLngBounds bounds;
    private LatLngBounds maxBounds;
    private boolean zoomControl = true;
    private boolean scrollWheelZoom = true;
    private boolean dragging = true;
    private boolean preferCanvas;
    private boolean scaleControl;
    private boolean layersControl;
    private boolean fullScreenControl;

    public LatLng getCenter() { return center; }
    public void setCenter(LatLng center) { this.center = center; }

    public int getZoom() { return zoom; }
    public void setZoom(int zoom) { this.zoom = zoom; }

    public int getMinZoom() { return minZoom; }
    public void setMinZoom(int minZoom) { this.minZoom = minZoom; }

    public int getMaxZoom() { return maxZoom; }
    public void setMaxZoom(int maxZoom) { this.maxZoom = maxZoom; }

    public LatLngBounds getBounds() { return bounds; }
    public void setBounds(LatLngBounds bounds) { this.bounds = bounds; }

    public LatLngBounds getMaxBounds() { return maxBounds; }
    public void setMaxBounds(LatLngBounds maxBounds) { this.maxBounds = maxBounds; }

    public boolean isZoomControl() { return zoomControl; }
    public void setZoomControl(boolean zoomControl) { this.zoomControl = zoomControl; }

    public boolean isScrollWheelZoom() { return scrollWheelZoom; }
    public void setScrollWheelZoom(boolean scrollWheelZoom) { this.scrollWheelZoom = scrollWheelZoom; }

    public boolean isDragging() { return dragging; }
    public void setDragging(boolean dragging) { this.dragging = dragging; }

    public boolean isPreferCanvas() { return preferCanvas; }
    public void setPreferCanvas(boolean preferCanvas) { this.preferCanvas = preferCanvas; }

    public boolean isScaleControl() { return scaleControl; }
    public void setScaleControl(boolean scaleControl) { this.scaleControl = scaleControl; }

    public boolean isLayersControl() { return layersControl; }
    public void setLayersControl(boolean layersControl) { this.layersControl = layersControl; }

    public boolean isFullScreenControl() { return fullScreenControl; }
    public void setFullScreenControl(boolean fullScreenControl) { this.fullScreenControl = fullScreenControl; }
}
