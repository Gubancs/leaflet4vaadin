package com.vaadin.addon.leaflet4vaadin.layer.map.options;

import com.vaadin.addon.leaflet4vaadin.types.LatLng;
import com.vaadin.addon.leaflet4vaadin.types.LatLngBounds;
import java.io.Serializable;

/** Options are copied into the map at construction. */
public interface MapOptions extends Serializable {
    void setCenter(LatLng center);
    LatLng getCenter();
    void setZoom(int zoom);
    int getZoom();
    void setMinZoom(int zoom);
    int getMinZoom();
    void setMaxZoom(int zoom);
    int getMaxZoom();
    void setBounds(LatLngBounds bounds);
    LatLngBounds getBounds();
    void setMaxBounds(LatLngBounds bounds);
    LatLngBounds getMaxBounds();
    void setZoomControl(boolean enabled);
    boolean isZoomControl();
    void setScrollWheelZoom(boolean enabled);
    boolean isScrollWheelZoom();
    void setDragging(boolean enabled);
    boolean isDragging();
    void setPreferCanvas(boolean enabled);
    boolean isPreferCanvas();
    void setScaleControl(boolean enabled);
    boolean isScaleControl();
    void setLayersControl(boolean enabled);
    boolean isLayersControl();
    void setFullScreenControl(boolean enabled);
    boolean isFullScreenControl();
}
