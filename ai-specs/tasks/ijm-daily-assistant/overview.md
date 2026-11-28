---
description: Index of the ijm-daily-assistant specifications and their source-of-truth policy.
last_updated: 2026-11-28 13:53:03
status: current
---

# ijm-daily-assistant

A panel left of the map in Freeplane with a `board` of `work items` linked to map `nodes`: planning, execution, daily history and alerts.

# Specifications

| File | Content |
|---|---|
| [mission.md](mission.md) | functional specification and glossary, **source of truth** |
| [tech-requirements.md](tech-requirements.md) | platform constraints and stack |
| [data-model.md](data-model.md) | data stored in the map |
| [actions.md](actions.md) | availability, triggers and effects of actions |
| [gui.md](gui.md) | layout, components, interaction |
| [interface.md](interface.md) | Freeplane integration and core changes |
| [tasks.md](tasks.md) | milestones and progress |

# Source-of-truth policy

* `mission.md` validates the other files, not the other way round.
* Where text and mock disagree, the text wins.
* Changes follow the [working agreement](mission.md#working-agreement): specs stay in sync with the implementation, conflicts are never resolved silently.
