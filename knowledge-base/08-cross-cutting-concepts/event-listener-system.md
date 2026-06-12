---
description: Listener types and mouse event routing architecture, including node selection and folding
last_updated: 2026-06-12 01:06:27
---

# Event & Listener System

**Status:** 🔴 Not started

## Map Change / Selection Listeners

TODO: listener interfaces, registration, firing order.

## Mouse Event Routing (documented in root CLAUDE.md)

- **NodeSelector** — handles node selection timing and behavior
- **NodeFolder** — handles node folding timing and behavior (independent from selection)
- **DefaultNodeMouseMotionListener** — coordinates mouse events between NodeSelector and NodeFolder
- Events routed by region: folding vs selection areas (`isInFoldingControl()` vs `isInside()`)
- Shared timing model (`immediate`/`delayed`) used by both selection and folding
- Legacy compatibility: old `selection_method` vs new granular configuration

TODO: verify against current code, add sequence diagram, expand with file references.
