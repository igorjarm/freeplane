---
description: Filter and map context patterns used throughout Freeplane
last_updated: 2026-06-12 01:06:27
---

# Filter System

**Status:** 🔴 Not started

## Filter & Map Context Patterns (documented in root CLAUDE.md)

- Always get `Filter` from `MapView`: use `map.getFilter()` from the MapView context
- After `map.select()`: `controller.getSelection().getFilter()` is equivalent
- Method signature nuances: `setFolded(node, boolean, filter)` vs `unfoldAndScroll(node, filter)` vs `toggleFoldedAndScroll(node)` (handles filter internally)

TODO: verify against current code, document the `Filter` class itself (what it filters, how predicates compose), add file references.
