---
description: Freeplane's build pipeline and per-platform packaging/deployment structure
last_updated: 2026-06-12 01:06:27
---

# Deployment View

**Status:** 🔴 Not started

## Build Pipeline

TODO: Gradle tasks → `BIN/` global build output structure (per root CLAUDE.md: plugin JARs to `BIN/plugins/{plugin.id}/lib/`, core JARs to `BIN/core/org.freeplane.core/lib/`).

## Packaging Per Platform

| Platform | Gradle Task | Format | Notes |
|---|---|---|---|
| Windows | `gradle win.dist` | Inno Setup installer | TODO |
| macOS | `gradle mac.dist` | DMG, codesigned | TODO |
| Linux | `gradle linux-packages` | Debian packages | TODO |
| Portable | TODO | PortableApps format | TODO |

## Plugin JAR Placement Conventions

TODO
