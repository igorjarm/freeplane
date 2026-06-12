---
description: Deep dive into the core freeplane module — package structure, layers, and key classes
last_updated: 2026-06-12 01:06:27
---

# Building Block: `freeplane` (Core Module)

**Status:** 🔴 Not started — primary focus of first research pass

## Package Structure & Layering

TODO: map `org.freeplane.core` package tree to architectural layers (model, view, controller, persistence, features/extensions).

```mermaid
graph TD
    View[View Layer - Swing] --> Controller[Controller Layer]
    Controller --> Model[Model Layer - MapModel/NodeModel]
    Controller --> Persistence[Persistence - .mm XML]
    Controller --> Features[Feature/Extension System]
```

## Core Data Model

TODO: `MapModel`, `NodeModel`, attributes, extensions (`IExtension`), clouds, icons, styles.

## Controller Layer

TODO: `ModeController`, `Controller`, mode-specific controllers (browse/edit modes).

## View Layer

TODO: `MapView`, `NodeView`, rendering pipeline, custom Swing components.

## Key Classes Reference

TODO: table of key classes with `path:line` references and one-line purpose.

## Open Questions

TODO: anything ambiguous discovered during research that needs follow-up.
