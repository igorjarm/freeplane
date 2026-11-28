---
description: Key runtime scenarios in Freeplane as sequence diagrams
last_updated: 2026-11-28 01:12:20
---

# Runtime View

**Status:** 🟡 Draft — docking layout restore verified; other scenarios still TODO

Scenarios to document as Mermaid `sequenceDiagram`s:

## Application Startup & OSGi Bundle Activation

TODO

## Map Load / Save

TODO

## Node Create / Edit / Fold Event Flow

TODO — relates to [Event & Listener System](08-cross-cutting-concepts/event-listener-system.md) (NodeSelector, NodeFolder, DefaultNodeMouseMotionListener per root CLAUDE.md).

## Plugin Loading & Extension Registration

TODO — relates to [OSGi Plugin Architecture](08-cross-cutting-concepts/osgi-plugin-architecture.md).

## Scripting Execution

TODO — relates to [Scripting Integration](08-cross-cutting-concepts/scripting-integration.md).

## Docking Layout Restore

`MapViewDockingWindows.loadLayout()` (`freeplane/src/main/java/org/freeplane/main/application/MapViewDockingWindows.java:702`):

```mermaid
sequenceDiagram
    participant W as MapViewDockingWindows
    participant R as InfoNode RootWindow
    participant S as MapViewSerializer
    W->>R: read(saved layout)
    R->>S: readView() per saved view
    S-->>R: restored view, or placeholder removed afterwards
    W->>S: takeRestoredViews()
    opt layout read failed
        W->>R: read(empty configuration)
        W->>R: setWindow(tabs with restored views)
    end
    W->>S: removeDummyViews()
```

A map view that cannot be restored is logged as a warning and does not abort the others.

## Export Pipeline

TODO — e.g. export to HTML/PDF/images.
