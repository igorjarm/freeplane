---
description: Module map of Freeplane's Gradle subprojects and links to per-module deep dives
last_updated: 2026-11-28 01:12:20
---

# Building Blocks — Module Map

**Status:** 🟡 Draft — module list checked against `settings.gradle`; module purposes and dependencies mostly undocumented

## Overview

Plugin modules in `settings.gradle`: `bugreport`, `formula`, `ijm_dailyassistant`, `latex`, `markdown`,
`openmaps`, `script`, `svg`, `jsyntaxpane`, `codeexplorer`, `ai` (each prefixed `freeplane_plugin_`).
Other modules not in the table: `freeplane_ant`, `freeplane_debughelper`.

| Module | Purpose | Status |
|---|---|---|
| `freeplane` | Core application (org.freeplane.core bundle) | See [freeplane-core.md](freeplane-core.md) — 🔴 |
| `freeplane_api` | Public API for plugin development | 🔴 not yet documented |
| `freeplane_framework` | OSGi framework and launcher | 🔴 not yet documented |
| `freeplane_plugin_*` | Feature plugins (script, latex, markdown, etc.) | 🔴 not yet documented |
| `freeplane_plugin_ijm_dailyassistant` | Daily task board stored in a map, with side panel and menu actions; specs in `ai-specs/tasks/ijm-daily-assistant/` | 🔴 not yet documented |
| `freeplane_mac` | macOS-specific functionality | 🔴 not yet documented |
| `JOrtho_0.4_freeplane` | Spell checking component | 🔴 not yet documented |

## Module Dependency Diagram

TODO: derive from actual Gradle `build.gradle` dependency declarations.

```mermaid
graph TD
    freeplane_api --> freeplane
    freeplane --> freeplane_framework
    freeplane_plugin_x["freeplane_plugin_*"] --> freeplane
    freeplane_plugin_x --> freeplane_api
```

## First-Pass Deep Dive

[freeplane-core.md](freeplane-core.md) — the core `freeplane` module: package structure, layering, key classes.
