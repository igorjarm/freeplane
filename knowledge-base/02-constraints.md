---
description: Technical and organizational constraints shaping Freeplane's architecture
last_updated: 2026-06-12 01:06:27
---

# Architectural Constraints

**Status:** 🔴 Not started

## Technical Constraints

- Java 8 baseline — avoid Java 9+ features (per root CLAUDE.md)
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
