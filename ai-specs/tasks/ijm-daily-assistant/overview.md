---
description: Index of the ijm-daily-assistant specifications and their source-of-truth policy.
last_updated: 2026-12-18 21:05:00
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
| [tasks2.md](tasks2.md) | **active task file**: milestones and progress |
| [tasks.md](tasks.md) | retired task file, history only |

# Task files

* Exactly one task file is **active**: currently [tasks2.md](tasks2.md). It is where new work is defined, where "implement task X" is looked up by default, and the only task file read in full before a milestone. Retired files are not read unless a task refers to one of their numbers.
* The active task file carries the reading list ("Reading before and checking after") and the rules for milestones. They are not repeated in retired files.
* Files are named `tasks.md`, `tasks2.md`, `tasks3.md`, ... Milestones in file `tasksN.md` are numbered with the prefix `TN.`: `T2.1`, `T2.2`, ... The first file's milestones are `M...`. A number is never reused; the prefix says which file it lives in. Commit messages end with the number, e.g. `(T2.3)`.
* To retire the active file and start `tasksN+1.md`:
    1. Create `tasksN+1.md` with the same front-matter style, the derived-from note, the reading list and rules (copied from the file being retired, adjusted for the new prefix), and a pointer to the retired file.
    2. Move every unfinished milestone, with its open points and "Read first", to the new file under a new number, marked "Was `<old number>` in `<old file>`".
    3. In the retired file replace each moved milestone by a one-line stub "Moved to `<new file>` as `<new number>`", so open points exist in one place only. Replace its reading list and rules by a "RETIRED" banner pointing to the new file. Finished milestones stay untouched.
    4. Repoint every reference to the old file, in particular the lists in [mission.md](mission.md#derived-specifications), the table here, and links from the other specs. Links to milestones that moved must point to the new number.
    5. Update this section with the new active file.

# Source-of-truth policy

* `mission.md` validates the other files, not the other way round.
* Where text and mock disagree, the text wins.
* Changes follow the [working agreement](mission.md#working-agreement): specs stay in sync with the implementation, conflicts are never resolved silently.
