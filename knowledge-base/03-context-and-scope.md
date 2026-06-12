---
description: Freeplane's system context, external integrations, and interfaces
last_updated: 2026-06-12 01:06:27
---

# Context & Scope

**Status:** 🔴 Not started

## Business Context

TODO: who uses Freeplane and how it fits into their workflows (note-taking, project planning, presentations).

## Technical Context

TODO: verify each integration below against actual plugin modules; expand interface details (formats, protocols).

```mermaid
graph LR
    User[User] --> Freeplane[Freeplane Application]
    Freeplane --> MM[.mm Map Files]
    Freeplane --> Scripting[Groovy Scripting]
    Freeplane --> Export[Export Targets: HTML/PDF/Images]
    Freeplane --> LaTeX[LaTeX Renderer]
    Freeplane --> SVG[SVG Support]
    Freeplane --> Spell[JOrtho Spell Checker]
```

## Interfaces

TODO: inbound (file open, CLI args, scripting API) and outbound (export formats, clipboard, system integration).
