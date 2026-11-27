---
description: Ordered implementation milestones of the ijm-daily-assistant, checked off as work proceeds.
last_updated: 2026-11-27 17:04:50
status: M7 approved
---

> Derived from [mission.md](mission.md). On conflict, `mission.md` wins; conflicts are never resolved silently.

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
* After Igor approves a milestone, commit its changes without asking again. The message has a one-line summary and a description of what was done, written to aid someone doing a code review.
* Every milestone includes: a successful build, unit tests for its logic, and spec updates.
* Always record open points (unanswered questions, assumptions to confirm, work or constraints deferred) in the most appropriate location, so a new session finds them: those that block or concern a milestone under that milestone here, others in the spec they belong to.
* Before starting a milestone, put its open points to Igor and resolve them. Once resolved, update the affected specs and remove the point.

# Milestones

## M0 - Module skeleton

Read first: [interface.md](interface.md)

- [x] module `freeplane_plugin_ijm_dailyassistant` in `settings.gradle`, bundle activator
- [x] Freeplane starts with the plugin loaded, no visible change

## M1 - Data model

Read first: [data-model.md](data-model.md), [actions.md](actions.md)

- [x] board, node entry, `live item`, `record`, time log, view state
- [x] places and ordering rules
- [x] injected clock

## M2 - Persistence

Read first: [data-model.md](data-model.md), [interface.md](interface.md)

- [x] read and write the root node extension with format version
- [x] automated round trip with and without the plugin's reader
- [x] maps without a board stay unmodified

## M3 - Action logic

Read first: [actions.md](actions.md), [data-model.md](data-model.md)

- [x] work actions and availability
- [x] board actions, urgent
- [x] `new day`, proposed date, reminder condition
- [x] time recording
- [x] alert conditions

## M4 - Freeplane integration

Read first: [interface.md](interface.md), [actions.md](actions.md), [data-model.md](data-model.md), [gui.md](gui.md), [current-workflow.png](current-workflow.png)

- [x] undo as one step per `action`
- [x] node appearance, reapplied on load
- [x] rename, move, copy, cut, delete
- [x] core hook: delete confirmation
- [x] core hook: before close
- [x] registered actions, Tools submenu, `node` context menu, `new day` and `pause` dialogs, reminder

Visible result: all actions work from menus and hotkeys, shown by node appearance.

Open points:

* Deviation: a deletion not made through `DeleteAction` (script, move to another map) is treated like cut. The `live item` is dropped at the next load, not at once as [interface.md](interface.md#required-core-changes) says.
* Assumption to confirm: "Add board" is not an undo step, because a board can't be removed.
* Assumption to confirm: grey text is `#aaaaaa` for `DONE` and `#bfbfbf` for `irrelevant`, estimated from the mock.

## M5 - Board display

Read first: [gui.md](gui.md), [data-model.md](data-model.md), [current-workflow.png](current-workflow.png), all mocks in [gui/](gui/)

- [x] side panel tab, empty states, "Add board"
- [x] `work` sections, `urgent`, `history` tree
- [x] item appearance, `active` border, top list overlay
- [x] view state

## M6 - Board interaction

Read first: [gui.md](gui.md), [actions.md](actions.md), [interface.md](interface.md), all mocks in [gui/](gui/)

- [x] selection, double click `goto`, context menus
- [x] `create` on a `node` that has a `live item` selects it
- [x] toolbar
- [x] drag and drop, including from the map

## M7 - Alerts

Read first: [gui.md](gui.md), [actions.md](actions.md), [current-workflow.png](current-workflow.png), [gui-2-alerts.png](gui/gui-2-alerts.png), [gui-day-1-3-finish.png](gui/gui-day-1-3-finish.png)

- [x] flashing background and title for `start work`, `paused`, `urgent`

## M8 - Rare and unmapped action combinations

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

## M9 - Followup improvements

Independent improvements, each with its own reading list and open points. The open points of an improvement are resolved before it is started.

### M9.1 - Move the board left of the map

Read first: [gui.md](gui.md), [interface.md](interface.md), [mission.md](mission.md#where-the-assistant-lives)

- [ ] move the board to the left of the map

Open points:

* Question: how to move the board? It is a tab in Freeplane's side panel, which Freeplane places on the right; no setting for it was found. Either way it changes the spec and needs core changes.
    * Option 1: move the whole side panel left. Smaller change, but the Format and other tabs move too.
    * Option 2 (recommended): give the board its own panel left of the map, the other tabs stay right. Larger change, as it is no longer a side panel tab; how it fits with the outline view and the icon toolbar on that side has to be checked.

### M9.2 - Active item in the `work` title

Read first: [gui.md](gui.md), [mission.md](mission.md#alerts)

- [ ] the title bar of the `work` subpane also shows the title of the `active` item

Open points:

* Question: what does the title look like, for example `Work - Topic 1 / Epic 1 / Task 1`, and what shows when nothing is `active`?
* Question: how does it combine with the `paused` alert, which alternates the title between `Work` and `Work - PAUSED, RESUME WORK`?
* Question: how is a long title shortened? Proposal: from the left with a tooltip, as for `work items`.

### M9.3 - Start from the `node` context menu without a `live item`

Read first: [actions.md](actions.md), [data-model.md](data-model.md), [mission.md](mission.md#actions)

- [ ] `start` in the `node` context menu works on a `node` without a `live item`

Open points:

* Conflict: [mission.md](mission.md#work-actions) offers `start` only from `backlog`, `pending`, `urgent` and the `bottom list`, and [actions.md](actions.md#availability) only for a `live item`. Both change.
* Question: on which `nodes` is it offered? `create` takes any `status` and sets `TODO`, while `start` refuses `blocked` and `TBD` items. Is a `node` without a `live item` that is `blocked`, `TBD`, `DONE`, `irrelevant` or `information` startable?
* Question: only in the `node` context menu, or also by shortcut, Tools submenu and toolbar `start` on a selected map `node`?
* Assumption to confirm: the new item goes straight to the top of the `bottom list`, an urgent `node` also shows in `urgent`, and all of it is one undo step.

### M9.4 - Create from multiple selected `nodes`

Read first: [actions.md](actions.md), [data-model.md](data-model.md), [gui.md](gui.md#drag-and-drop), [mission.md](mission.md#board-actions)

- [ ] `create` in the `node` context menu creates a `work item` for every selected `node`

Open points:

* Conflict: [actions.md](actions.md#general-rules) says every `action` handles exactly one `node` or `work item`, with no multi-selection, and [mission.md](mission.md#board-actions) describes `create` for one `node`. Both change.
* Question: only the `node` context menu, or also Tools submenu, shortcuts, toolbar and drag and drop?
* Question: in which order are the items placed? Proposal: top to bottom as in the map.
* Question: what happens with selected `nodes` that already have a `live item`? Proposal: they are skipped without a message; if all have one, the first is selected.
* Question: what do the other `actions` in the `node` context menu do with several `nodes` selected?
* Assumption to confirm: one undo step for all created items, and all three targets (`backlog`, `pending`, `urgent`).
