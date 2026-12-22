package com.vaadin.addon.leaflet4vaadin;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.dependency.NpmPackage;

@NpmPackage(value = "leaflet.markercluster", version = "1.5.3")
@NpmPackage(value = "leaflet-draw", version = "1.0.4")
@NpmPackage(value = "leaflet.heat", version = "0.2.0")
abstract class LeafletRuntime extends Component {
    static final String VERSION = "1.9.4";
    static final boolean PLUGINS = true;
}
