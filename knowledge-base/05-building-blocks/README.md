---
description: Module map of Freeplane's Gradle subprojects and links to per-module deep dives
last_updated: 2026-11-28 13:53:03
---

# Building Blocks — Module Map

**Status:** 🟡 Draft — module list and dependencies checked against the build files; module purposes mostly undocumented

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
| `freeplane_plugin_ijm_dailyassistant` | Daily task board stored in a map, with its own left panel and menu actions; specs in `ai-specs/tasks/ijm-daily-assistant/` | 🔴 not yet documented |
| `freeplane_mac` | macOS-specific functionality | 🔴 not yet documented |
| `JOrtho_0.4_freeplane` | Spell checking component | 🔴 not yet documented |

## Module Dependency Diagram

Compile dependencies declared in the modules' `build.gradle` files (arrow = depends on):

```mermaid
graph TD
    freeplane --> freeplane_api
    freeplane --> JOrtho["JOrtho_0.4_freeplane"]
    freeplane_framework --> freeplane_api
    freeplane_mac --> freeplane
    plugins["freeplane_plugin_*"] --> freeplane
    ai["plugin_ai"] --> markdown["plugin_markdown"]
    formula["plugin_formula"] --> script["plugin_script"]
    formula --> jsyntax["plugin_jsyntaxpane"]
    latex["plugin_latex"] --> jsyntax
    markdown --> jsyntax
    script --> jsyntax
```

- Plugins see `freeplane_api` through `freeplane`, which declares it as an `api` dependency.
- `freeplane` has no compile dependency on `freeplane_mac`, but its build copies that JAR into the core
  bundle's `lib` directory.

## First-Pass Deep Dive

[freeplane-core.md](freeplane-core.md) — the core `freeplane` module: package structure, layering, key classes.
