# Public fork review

Reviewed on 21 December 2026 against the original `8011568` default branch. The [fork network](https://github.com/Gubancs/leaflet4vaadin/forks) changes over time. Counts below describe commits unique to each default branch at review time. An unchanged fork does not establish how its owner uses the code. No private changes are visible.

| Maintainer | Evidence | What we adopted |
| --- | --- | --- |
| [Vaadin Component Factory](https://github.com/vaadin-component-factory/vcf-leaflet) | 61 commits. Esri integrations, layer events, Dialog sizing, bundle fixes and Flow 24/25 support. | `TileLayer.arcGis` for cached Web Mercator MapServer tiles. Layer notifications, a resize observer, production builds and the editor overlay test cover other shared needs. Dynamic and vector Esri services require separate integrations. |
| [alump](https://github.com/alump/leaflet4vaadin) | 4 commits. Custom cluster icon creation and dependency fixes. | `setClusterIcon` and `setClusterRadius` expose styling and grouping from Java. The client formats counts as text without evaluating caller-provided scripts. |
| [rocketbase-io](https://github.com/rocketbase-io/leaflet4vaadin) | 2 commits. Removed the old clustering module, upgraded Leaflet and removed generated Flow build information. | The new implementation uses a current pinned clustering package and excludes generated build output. |
| [jhapy](https://github.com/jhapy/leaflet4vaadin) | 5 commits. Refactoring across the project and version adjustments. | Kept the shared library and the runnable application in distinct projects. |
| [wannagodev1](https://github.com/wannagodev1/leaflet4vaadin) | 2 commits. Marker-associated objects and map changes. | Store serializable business keys with `setLayerData`. The associated value stays on the server. |
| [griegconnect](https://github.com/griegconnect/leaflet4vaadin/tree/upgrade24) | Unchanged default branch. Four commits on `upgrade24` describe Vaadin 24 migration and a missing Leaflet bundle. | Separate Flow 24 build jobs and a production browser check that verifies the map actually renders. |

The default branches of [MrSluffy](https://github.com/MrSluffy/leaflet4vaadin), [qualliant](https://github.com/qualliant/leaflet4vaadin), [jtreml](https://github.com/jtreml/leaflet4vaadin), [anumber8](https://github.com/anumber8/leaflet4vaadin), [wegerv](https://github.com/wegerv/leaflet4vaadin), [pingwin177](https://github.com/pingwin177/leaflet4vaadin), [ashif-ismail](https://github.com/ashif-ismail/leaflet4vaadin), [Avec112](https://github.com/Avec112/leaflet4vaadin) and [dschulz](https://github.com/dschulz/leaflet4vaadin) had no additional commits. The same applies to the [anumber8 demo fork](https://github.com/anumber8/leaflet4vaadin-demo). No specific motivation is inferred for these forks.

These are independent implementations of the use cases. See `ForkRegressionTest` for the URL order and cluster configuration checks, and the [interactive cluster example](https://leaflet4vaadin.gaborkokeny.com/#clusters) for the visual result.
