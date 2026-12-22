package com.vaadin.addon.leaflet4vaadin;

import com.google.gson.Gson;
import com.vaadin.addon.leaflet4vaadin.control.CoordinateControl;
import com.vaadin.addon.leaflet4vaadin.control.Legend;
import com.vaadin.addon.leaflet4vaadin.i18n.LeafletI18n;
import com.vaadin.addon.leaflet4vaadin.layer.Layer;
import com.vaadin.addon.leaflet4vaadin.layer.map.options.DefaultMapOptions;
import com.vaadin.addon.leaflet4vaadin.layer.map.options.MapOptions;
import com.vaadin.addon.leaflet4vaadin.layer.raster.TileLayer;
import com.vaadin.addon.leaflet4vaadin.layer.ui.marker.Marker;
import com.vaadin.addon.leaflet4vaadin.plugins.heatmap.HeatLayer;
import com.vaadin.addon.leaflet4vaadin.plugins.markercluster.MarkerClusterGroup;
import com.vaadin.addon.leaflet4vaadin.types.LatLng;
import com.vaadin.addon.leaflet4vaadin.types.LatLngBounds;
import com.vaadin.flow.component.ClientCallable;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.ComponentEventListener;
import com.vaadin.flow.component.HasSize;
import com.vaadin.flow.component.HasStyle;
import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.dependency.JsModule;
import com.vaadin.flow.component.dependency.NpmPackage;
import com.vaadin.flow.dom.Element;
import com.vaadin.flow.shared.Registration;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Flow component backed by an independent Leaflet instance for each element. */
@Tag("leaflet-map")
@NpmPackage(value = "leaflet", version = LeafletRuntime.VERSION)
@JsModule("./leaflet4vaadin/leaflet-map.js")
public final class LeafletMap extends LeafletRuntime implements HasSize, HasStyle {
    private static final Gson JSON = new Gson();
    private final int minZoom;
    private final int maxZoom;
    private final List<Layer> layers = new ArrayList<>();
    private final Map<String, Layer> index = new LinkedHashMap<>();
    private final Map<String, Element> componentPopups = new LinkedHashMap<>();
    private final Map<String, Serializable> userData = new LinkedHashMap<>();
    private LatLng center;
    private int zoom;
    private long revision;
    private boolean ready;
    private boolean markerSearch;
    private boolean drawingEnabled;
    private boolean drawToolbar;
    private long nextAction;
    private final Map<String, ComponentEventListener<MapEvent>> actions = new LinkedHashMap<>();
    private final Map<String, String> actionNames = new LinkedHashMap<>();
    private LeafletI18n labels;

    /** Leaflet npm version selected when building the add-on. */
    public static String leafletVersion() { return LeafletRuntime.VERSION; }

    /** Whether MarkerCluster, Leaflet.heat and the external Leaflet.draw toolbar are available. */
    public static boolean supportsLegacyPlugins() { return LeafletRuntime.PLUGINS; }

    /** Pass null to remove the legend. Does not reset an active drawing. */
    public void setLegend(Legend legend) { property("mapLegend", legend); }

    /** Pointer updates stay in the browser. Pass null to remove the control. */
    public void setCoordinateControl(CoordinateControl control) { property("mapCoordinates", control); }

    public LeafletMap() { this(new DefaultMapOptions()); }

    public LeafletMap(MapOptions options) {
        minZoom = options.getMinZoom();
        maxZoom = options.getMaxZoom();
        if (minZoom < 0 || maxZoom > 30 || minZoom > maxZoom) throw new IllegalArgumentException("Invalid zoom range");
        center = Objects.requireNonNull(options.getCenter());
        zoom = Math.max(minZoom, Math.min(options.getZoom(), maxZoom));
        Map<String, Object> config = new LinkedHashMap<>();
        config.put("minZoom", minZoom);
        config.put("maxZoom", maxZoom);
        config.put("zoomControl", options.isZoomControl());
        config.put("scrollWheelZoom", options.isScrollWheelZoom());
        config.put("dragging", options.isDragging());
        config.put("preferCanvas", options.isPreferCanvas());
        config.put("scaleControl", options.isScaleControl());
        config.put("layersControl", options.isLayersControl());
        config.put("fullScreenControl", options.isFullScreenControl());
        if (options.getMaxBounds() != null) config.put("maxBounds", options.getMaxBounds().corners());
        property("mapConfig", config);
        setWidthFull();
        setHeight("400px");
        setI18n(LeafletI18n.createDefault());
        if (options.getBounds() == null) setView(center, zoom);
        else fitBounds(options.getBounds());
        addDetachListener(event -> ready = false);
    }

    private void property(String key, Object value) {
        getElement().setProperty(key, JSON.toJson(value));
    }

    public void setI18n(LeafletI18n labels) {
        this.labels = Objects.requireNonNull(labels);
        getElement().setAttribute("aria-label", labels.map());
        componentPopups.values().forEach(this::labelPopup);
        property("mapLabels", labels);
    }

    private void labelPopup(Element wrapper) {
        wrapper.setAttribute("aria-label", labels.details());
        wrapper.getChild(0).setAttribute("aria-label", labels.close());
    }

    public void setBaseUrl(String url) {
        setBaseLayer(new TileLayer(url, url.contains("tile.openstreetmap.org/") ? "© OpenStreetMap contributors" : ""));
    }

    public void setBaseLayer(TileLayer tiles) { property("baseTiles", tiles); }
    public void clearBaseLayer() { property("baseTiles", null); }

    public void addLayer(Layer layer) { addLayers(layer); }

    /** Adds a batch in one property update. Shared children are rejected atomically. */
    public void addLayers(Layer... additions) {
        var pending = new LinkedHashMap<String, Layer>();
        for (Layer layer : additions) collect(layer, pending);
        layers.addAll(List.of(additions));
        index.putAll(pending);
        refresh();
        for (Layer layer : additions) notifyLayer(MapEvent.Type.LAYER_ADD, layer);
    }

    private void collect(Layer layer, Map<String, Layer> pending) {
        if (!supportsLegacyPlugins() && (layer instanceof HeatLayer
                || layer instanceof MarkerClusterGroup)) {
            throw new UnsupportedOperationException(layer.getClass().getSimpleName() + " requires Leaflet 1.9.4");
        }
        if (index.containsKey(layer.getUuid()) || pending.put(layer.getUuid(), layer) != null) {
            throw new IllegalArgumentException("A layer can occur only once in a map");
        }
        layer.children().forEach(child -> collect(child, pending));
    }

    public void removeLayer(Layer layer) {
        if (layers.remove(layer)) {
            forget(layer);
            refresh();
            notifyLayer(MapEvent.Type.LAYER_REMOVE, layer);
        }
    }

    private void forget(Layer layer) {
        index.remove(layer.getUuid());
        userData.remove(layer.getUuid());
        unbindComponentPopup(layer);
        layer.children().forEach(this::forget);
    }

    public void clearLayers() {
        var removed = getLayers();
        layers.clear();
        index.values().forEach(this::unbindComponentPopup);
        index.clear();
        userData.clear();
        refresh();
        removed.forEach(layer -> notifyLayer(MapEvent.Type.LAYER_REMOVE, layer));
    }

    private void notifyLayer(MapEvent.Type type, Layer layer) {
        fireEvent(new MapEvent(this, type, center, layer, zoom));
    }

    /** Associates session data with a layer without including it in client state. */
    public void setLayerData(Layer layer, Serializable value) {
        requireLayer(layer);
        userData.put(layer.getUuid(), value);
    }

    public <T> T getLayerData(Layer layer, Class<T> type) {
        return type.cast(userData.get(layer.getUuid()));
    }

    public Layer findLayer(String id) { return index.get(id); }
    public List<Layer> getLayers() { return List.copyOf(layers); }
    public void refresh() { property("mapLayers", layers); }

    public LatLng getCenter() { return center; }
    public int getZoom() { return zoom; }
    public boolean isReady() { return ready; }
    public void setView(LatLng point, int zoom) { move(point, zoom, false); }
    public void flyTo(LatLng point, int zoom) { move(point, zoom, true); }
    public void panTo(LatLng point) { flyTo(point, zoom); }
    public void setZoom(int value) { setView(center, value); }

    private void move(LatLng point, int value, boolean animate) {
        if (value < minZoom || value > maxZoom) throw new IllegalArgumentException("Zoom outside configured range");
        center = Objects.requireNonNull(point);
        zoom = value;
        property("mapView", Map.of("center", point, "zoom", value, "animate", animate, "revision", ++revision));
    }

    public void fitBounds(LatLngBounds bounds) { fitBounds(bounds, 24); }

    public void fitBounds(LatLngBounds bounds, int padding) {
        if (padding < 0) throw new IllegalArgumentException("Negative padding");
        center = bounds.getCenter();
        property("mapView", Map.of("bounds", bounds.corners(), "padding", padding, "revision", ++revision));
    }

    public void invalidateSize() { getElement().callJsFunction("resizeMap"); }
    public void locate() { getElement().callJsFunction("locateUser"); }

    private void requireLayer(Layer layer) {
        if (!index.containsKey(layer.getUuid())) throw new IllegalArgumentException("Unknown layer");
    }

    /**
     * Bind a Flow component to a marker. Its element stays in the Flow component
     * tree, including while the popup is closed. This takes precedence over text.
     */
    public void bindPopup(Marker marker, Component content) {
        requireLayer(marker);
        if (content == this || content.getElement().getParent() != null) {
            throw new IllegalArgumentException("Use an unattached popup component");
        }
        unbindComponentPopup(marker);
        marker.unbindPopup();
        refresh();
        var wrapper = new Element("div");
        wrapper.setAttribute("data-popup-for", marker.getUuid());
        wrapper.setAttribute("role", "dialog");
        var close = new Element("button");
        close.setAttribute("type", "button");
        close.setAttribute("data-l4v-close", "");
        close.setText("×");
        wrapper.appendChild(close, content.getElement());
        labelPopup(wrapper);
        componentPopups.put(marker.getUuid(), wrapper);
        getElement().appendChild(wrapper);
    }

    public void unbindComponentPopup(Layer layer) {
        var wrapper = componentPopups.remove(layer.getUuid());
        if (wrapper != null) {
            wrapper.removeFromParent();
            wrapper.removeAllChildren();
        }
    }

    public void closePopup() { getElement().callJsFunction("hidePopup"); }

    public void openPopup(Layer layer) {
        requireLayer(layer);
        getElement().callJsFunction("showPopup", layer.getUuid());
    }

    /** Filter visible marker titles locally without sending search terms to a server. */
    public void setMarkerSearch(boolean enabled) {
        markerSearch = enabled;
        syncTools();
    }

    /** Enable a single editable line or polygon. Disabling the editor removes its sketch. */
    public void setDrawingEnabled(boolean enabled) {
        drawToolbar = false;
        drawingEnabled = enabled;
        syncTools();
    }

    /** Use the lazy-loaded Leaflet.draw editor for a line, polygon or rectangle. */
    public void setLeafletDrawEnabled(boolean enabled) {
        if (enabled && !supportsLegacyPlugins()) {
            throw new UnsupportedOperationException("Leaflet.draw requires Leaflet 1.9.4. Use setDrawingEnabled(true).");
        }
        drawToolbar = enabled;
        drawingEnabled = enabled;
        syncTools();
    }

    public Registration onDrawing(ComponentEventListener<DrawingEvent> listener) {
        return addListener(DrawingEvent.class, listener);
    }

    /** Register a right-click action. Removing the registration also removes the menu item. */
    public Registration addContextAction(String label, ComponentEventListener<MapEvent> action) {
        if (label.isBlank() || label.length() > 100) throw new IllegalArgumentException("Invalid menu label");
        String key = Long.toString(++nextAction);
        actions.put(key, Objects.requireNonNull(action));
        actionNames.put(key, label);
        syncTools();
        return () -> {
            actions.remove(key);
            actionNames.remove(key);
            syncTools();
        };
    }

    private void syncTools() {
        property("mapTools", Map.of("search", markerSearch, "draw", drawingEnabled,
                "toolbar", drawToolbar, "limit", Drawing.LIMIT, "actions", actionNames));
    }

    @ClientCallable
    public void reportDrawing(String kind, String coordinates, double viewRevision) {
        if (!drawingEnabled || revision != viewRevision) return;
        var drawing = Drawing.parse(kind, coordinates);
        if (drawing != null) fireEvent(new DrawingEvent(this, drawing));
    }

    @ClientCallable
    public void runContextAction(String key, String id, double lat, double lng, double viewRevision) {
        var action = actions.get(key);
        if (action == null || revision != viewRevision || id == null) return;
        Layer layer = index.get(id);
        if (!id.isEmpty() && layer == null) return;
        LatLng location;
        try {
            location = new LatLng(lat, lng);
        } catch (IllegalArgumentException invalid) {
            return;
        }
        action.onComponentEvent(new MapEvent(this, MapEvent.Type.CONTEXT_MENU, location, layer, zoom));
    }


    public Registration on(MapEvent.Type type, ComponentEventListener<MapEvent> listener) {
        Objects.requireNonNull(listener);
        return addListener(MapEvent.class, event -> {
            if (event.getType() == type) listener.onComponentEvent(event);
        });
    }

    public Registration whenReady(ComponentEventListener<MapEvent> listener) { return on(MapEvent.Type.READY, listener); }
    public Registration onClick(ComponentEventListener<MapEvent> listener) { return on(MapEvent.Type.CLICK, listener); }

    @ClientCallable
    public void report(String name, String id, double latitude, double longitude, int level, double viewRevision) {
        if (name == null || viewRevision != revision || level < minZoom || level > maxZoom) return;
        MapEvent.Type type;
        LatLng point;
        try {
            type = MapEvent.Type.valueOf(name);
            point = new LatLng(latitude, longitude);
        } catch (IllegalArgumentException invalid) {
            return;
        }
        Layer target = index.get(id);
        if (id != null && !id.isEmpty() && target == null) return;
        switch (type) {
            case LAYER_ADD, LAYER_REMOVE -> { return; }
            case READY, MOVE_END, ZOOM_END -> {
                if (target != null) return;
                center = point;
                zoom = level;
                if (type == MapEvent.Type.READY) ready = true;
            }
            case DRAG_END -> {
                if (!(target instanceof Marker marker) || !marker.isDraggable()) return;
                marker.setLatLng(new LatLng(latitude, longitude, marker.getLatLng().alt()));
                refresh();
            }
            case SHOW, HIDE -> {
                if (!layers.contains(target)) return;
                target.setVisible(type == MapEvent.Type.SHOW);
                refresh();
            }
            default -> { }
        }
        fireEvent(new MapEvent(this, type, point, target, level));
    }
}
