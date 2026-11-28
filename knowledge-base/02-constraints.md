---
description: Technical and organizational constraints shaping Freeplane's architecture
last_updated: 2026-11-28 10:08:12
---

# Architectural Constraints

**Status:** 🟡 Draft — Java targets verified; other constraints not checked

## Technical Constraints

- Java 8 is the default target (root `build.gradle`) — avoid Java 9+ features there. Exceptions:
  `freeplane_plugin_ai` targets 17 (its bootstrap source set 8), `freeplane_mac` targets 15
- Swing UI toolkit
- OSGi (Knopflerfish framework) module system
- Multi-module Gradle build (17+ subprojects)
- `.mm` XML file format must remain backward compatible

TODO: expand with version pins, supported OS/platform matrix, minimum JRE, library constraints.

## Organizational / Process Constraints

- No comprehensive automated test suite — incremental refactoring with extract-test-integrate pattern (see root CLAUDE.md)
- Translation files require ISO-8859-1 + Unicode escapes, `native2ascii` workflow
- Small, testable, incrementally-committed refactoring steps

TODO: release cadence, branching model (1.13.x etc.), contribution/review process.
