---
description: Active implementation milestones of the ijm-daily-assistant (T2.x), continuing the retired tasks.md.
last_updated: 2026-12-18 21:05:00
status: active; nothing approved yet
---

> Derived from [mission.md](mission.md). On conflict, `mission.md` wins; conflicts are never resolved silently.
> This is the **active task file**, see [Task files](overview.md#task-files). Milestones are numbered `T2.x`.
> The retired [tasks.md](tasks.md) (milestones `M0` to `M9.16`) is history: read it only when a task refers to an `M...` number.

# Reading before and checking after

* Before any milestone, read in full: [mission.md](mission.md), [overview.md](overview.md), [tech-requirements.md](tech-requirements.md) and this file.
* Then read in full every file under the milestone's "Read first", including the mocks listed there. Follow links in them that concern the milestone.
* The specs don't repeat each other, so one file alone is never the whole description.
* Before a milestone is called done, check the finished work against each of those files and report any deviation.

# Rules

* Milestones are layered: model, persistence, actions, integration, GUI.
* After every milestone Freeplane builds, runs, functions properly, and shows the new features that are meant to be visible.
* After each milestone, tell Igor explicitly whether there is something to test and see.
    * If there is: say what, and give a manual checklist with the steps and expected results.
    * If there is not: say so. A successful build is enough; no manual checklist.
* Work stops after each milestone until Igor has approved it.
* Commit per small step, when Igor has allowed committing.
* After Igor approves a milestone, commit its changes without asking again. The message has a one-line summary and a description of what was done, written to aid someone doing a code review, and ends with the milestone number, e.g. `(T2.3)`.
* Every milestone includes: a successful build, unit tests for its logic, and spec updates.
* Always record open points (unanswered questions, assumptions to confirm, work or constraints deferred) in the most appropriate location, so a new session finds them: those that block or concern a milestone under that milestone here, others in the spec they belong to.
* Before starting a milestone, put its open points to Igor and resolve them. Once resolved, update the affected specs and remove the point.

# Milestones

## T2.1 - Rare and unmapped action combinations

Was `M8` in [tasks.md](tasks.md).

Read first: [actions.md](actions.md), [data-model.md](data-model.md), [gui.md](gui.md)

- [ ] list every `action` and item state combination that the specs don't cover or that is not useful
- [ ] decide each one with Igor; expectation: such combinations are unavailable to the user
- [ ] apply the decisions to specs, availability and tests

Open points:

* Question: `set TODO` on a started urgent item that was marked `irrelevant`, which shows only in `urgent`. Currently unavailable.
* Question: `unblock` on a `node` without a `live item`. Currently `in progress` if it was blocked while `in progress`, otherwise `TODO`.
* Question: `set TODO` on a started `TBD` item gives `TODO`, not `in progress` as `unblock` would.
* Question: what happens to the `active` item while its `node` is cut and not yet pasted? Currently it stays `active`.
* Question: `goto` in the context menu of a `node` only selects that `node` again.
* Question: a never started urgent item whose `node` is cut is not shown, but the `urgent` alert still flashes.

## T2.2 - Create from multiple selected `nodes`

Was `M9.4` in [tasks.md](tasks.md).

Read first: [actions.md](actions.md), [data-model.md](data-model.md), [gui.md](gui.md#drag-and-drop), [mission.md](mission.md#board-actions)

- [ ] `create` in the `node` context menu creates a `work item` for every selected `node`

Open points:

* Conflict: [actions.md](actions.md#general-rules) says every `action` handles exactly one `node` or `work item`, with no multi-selection, and [mission.md](mission.md#board-actions) describes `create` for one `node`. Both change.
* Question: only the `node` context menu, or also Tools submenu, shortcuts, toolbar and drag and drop?
* Question: in which order are the items placed? Proposal: top to bottom as in the map.
* Question: what happens with selected `nodes` that already have a `live item`? Proposal: they are skipped without a message; if all have one, the first is selected.
* Question: what do the other `actions` in the `node` context menu do with several `nodes` selected?
* Assumption to confirm: one undo step for all created items, and all three targets (`backlog`, `pending`, `urgent`).
