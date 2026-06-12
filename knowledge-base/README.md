---
description: Index, navigation, and conventions for the Freeplane architecture and technical knowledge base
last_updated: 2026-06-12 14:30:00
---

# Freeplane Knowledge Base

Local, gitignored technical/architectural reference for the Freeplane codebase. Referenced from root `CLAUDE.md`.

## When to use this

Consult this knowledge base when:
- Answering questions about Freeplane's architecture, module structure, layering, or design patterns
- Planning implementation work that spans multiple modules or touches core architecture
- Onboarding to an unfamiliar subsystem before making changes

Do **not** load this proactively for routine single-file edits, isolated bug fixes, or translation updates — only when architectural context materially helps.

## Status legend

- 🔴 Not started — skeleton only
- 🟡 Draft — partially researched/written
- 🟢 Verified — researched against current code and reviewed

## Structure

| Section | Status | Contents |
|---|---|---|
| [01 - Introduction & Goals](01-introduction-and-goals.md) | 🔴 | Purpose, use cases, quality goals, stakeholders |
| [02 - Constraints](02-constraints.md) | 🔴 | Technical & organizational constraints |
| [03 - Context & Scope](03-context-and-scope.md) | 🔴 | External systems, interfaces, context diagram |
| [04 - Solution Strategy](04-solution-strategy.md) | 🔴 | Key technology/architecture decisions & rationale |
| [05 - Building Blocks](05-building-blocks/README.md) | 🔴 | Module map; deep dive on `freeplane` core |
| [06 - Runtime View](06-runtime-view.md) | 🔴 | Key scenarios as sequence diagrams |
| [07 - Deployment View](07-deployment-view.md) | 🔴 | Build pipeline, packaging per platform |
| [08 - Cross-Cutting Concepts](08-cross-cutting-concepts/README.md) | 🟡 | OSGi, UI, events, persistence, i18n, scripting, logging, filters |
| [09 - Design Patterns](09-design-patterns.md) | 🔴 | Pattern catalog with file references |
| [10 - Decisions (ADRs)](10-decisions/README.md) | 🔴 | Architecture decision records |
| [11 - Quality Scenarios](11-quality-scenarios.md) | 🔴 | Concrete quality attribute scenarios |
| [12 - Risks & Technical Debt](12-risks-and-technical-debt.md) | 🔴 | Known problem areas, refactor candidates |
| [13 - Glossary](13-glossary.md) | 🔴 | Domain & OSGi terminology |

## First-pass scope

Initial deep-dive focus is the core `freeplane` module: section 05 (`freeplane-core.md`), 06, 08, and 09. Other modules get a shallow entry in the 05 module map and are deepened later.

## Conventions

- **Diagrams**: Mermaid, embedded in fenced ` ```mermaid ` code blocks (renders natively in GitHub/GitLab preview).
- **Frontmatter**: every file has `description` and `last_updated` (format `YYYY-MM-DD HH:MM:SS`), updated on every edit.
- **File references**: cite as `path/to/File.java:123` so they're navigable.
- **Verification**: before relying on a claim in this KB during real work, spot-check it against current code — the KB can drift out of sync with the codebase.
