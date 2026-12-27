---
description: Active implementation milestones of the ijm-daily-assistant (T2.x), continuing the retired tasks.md.
last_updated: 2026-12-27 16:38:43
status: active; T2.3 to T2.9 approved (T2.1 and T2.2 open)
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

* Milestones are listed in ascending number order, `T2.1` first. A new milestone is appended at the end of the Milestones section, never inserted above an existing one.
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

## T2.3 - Highlight

Read first: [mission.md](mission.md#highlight), [gui.md](gui.md#highlight), [interface.md](interface.md#required-core-changes), [data-model.md](data-model.md#appearance), [tech-requirements.md](tech-requirements.md#core-changes), [current-workflow.png](current-workflow.png)

- [x] model: the set of highlighted node IDs, derived from `live items`, `top list` `records` and `history` `records`; rebuilt after every `board` change (including undo and redo) and on load; no Swing
- [x] core hook `NodeOutlines`: generic extension of the mode controller giving color and width per `node`; `MapView` paints it per visible `node` view, on screen only, in the same pass as the selection frame and just before it, not for `nodes` drawn as a plain filled rectangle
- [x] painting: black band, 2 px at 100% zoom scaled with the zoom, at least 1 px, directly against the content of the `node`, rectangular; layout of the `nodes` unchanged
- [x] repaint on change, including the margin outside the `node` bounds, so nothing stale is left when a `highlight` appears or goes
- [x] `Tools > Daily assistant > Show highlights` checkbox, on by default, remembered across restarts as a Freeplane setting, not stored in the map
- [x] unit tests for the set (`live item` only, `record` only, both, neither; `remove`, `finish`, `new day`, `complete`, delete); the setting is a thin wrapper around a Freeplane property and is covered by the manual checklist; manual checklist: `create`, `finish`, `new day`, selection next to the band, zoom in and out, toggle and restart, export and print show none, undo and redo, a generated `board` of about 5,000 highlighted `nodes`
- [x] Freeplane is built so Igor can test it

Open points:

* Assumption to confirm: the look of the band directly against the content, between closely stacked sibling `nodes`, where bands may overlap neighbours; tune it when Igor has seen it.
* Assumption to confirm: painting stays smooth with thousands of highlighted `nodes` zoomed far out; measured with the generated `board`. If not, fall back to a stored border on the `node` as described in [mission.md](mission.md#highlight).
* Assumption to confirm: `nodes` inside a `completed container` are highlighted too, but they are folded and out of sight.

## T2.4 - Less visible completed container

Read first: [mission.md](mission.md#completed), [actions.md](actions.md#complete-and-uncomplete), [data-model.md](data-model.md#appearance)

- [x] `completed container` gets font size 8 and `#A4A4A4` text and edge when a `node` is completed into it (created or reused); year, month, date and `completed nodes` unchanged
- [x] specs updated
- [x] Freeplane is built so Igor can test it
- [x] Igor approves

Open points:

* Assumption to confirm: no unit test, since the change is formatting calls on Freeplane objects; covered by the manual checklist.

## T2.5 - Number of completed nodes in the completed container title

Read first: [mission.md](mission.md#completed), [actions.md](actions.md#complete-and-uncomplete), [data-model.md](data-model.md#appearance)

- [x] title `>>> COMPLETED : n <<<`, `n` recounted from the tree (direct children of the date `nodes`), by `complete`, `uncomplete` and `new day`
- [x] legacy container `>>> COMPLETED <<<` found and converted by the same `actions`
- [x] unit tests for title format, recognition and the recount
- [x] specs updated
- [x] Freeplane is built so Igor can test it
- [x] Igor approves

Open points:

* Assumption to confirm: a container whose title was edited by hand is not recognized, so a new one is created next to it.

## T2.6 - Bookmarks

Read first: [mission.md](mission.md#bookmarks), [gui.md](gui.md#bookmarks-subpane), [actions.md](actions.md#bookmark-and-remove-bookmark), [data-model.md](data-model.md#bookmark), [interface.md](interface.md#freeplane-integration-points), [tech-requirements.md](tech-requirements.md)

- [x] model: ordered list of node IDs in the `Board`, at most one per `node`, part of the undo snapshot; no Swing
- [x] persistence: optional `bookmarks` list in the board XML, format version stays 1; round trip test, including a board without it and a save by a Freeplane without the `assistant`
- [x] actions: `bookmark` and `remove bookmark` (one undo step each), reorder, `goto` on a row; availability; none of them touches the `new day` reminder or the last action date; deleting a `node` removes its `bookmark`, cut hides it, a copy gets none
- [x] integration: registered Freeplane actions, `node` context menu and Tools entries with the swap of `bookmark` and `remove bookmark`, translation keys (English), bookmark icon as state icon through `IStateIconProvider` driven by the list
- [x] GUI: `Bookmarks` subpane between `history` and `recurring`, collapsed on first opening, live rows like `records` without grey overlay and without own icon, double click `goto`, context menu `goto` and `remove bookmark`, drag and drop as in [gui.md](gui.md#drag-and-drop), height and collapsed state remembered, never alerts
- [x] unit tests for the model, availability and persistence; manual checklist: add by menu, drop and drag, reorder, double click `goto`, rename and move a `node` and watch the row follow, a `node` with `live item` and `bookmark` (highlight and icon both), `complete` and `new day` with a bookmarked `node`, delete and undo, cut and paste, copy, close and reopen the map, collapsed on first start
- [x] specs updated
- [x] Freeplane is built so Igor can test it
- [x] Igor approves

Open points:

* Assumption to confirm: the state icon takes space in the icon area of the `node`, so the `node` can become slightly wider, unlike the `highlight`, which never changes the layout. Igor to see it.
* Assumption to confirm: which icon is used. Proposal: Freeplane's existing `node-bookmark.svg`, since Igor does not use the built-in bookmarks. Otherwise a new one.
* Question: whether state icons show in exports and printing; to be checked in the code. Not specified; `bookmarks` should preferably not appear in exports.
* Assumption to confirm: `goto` on a row whose `node` is inside a folded `completed container` unfolds the whole path.
* Deferred: a quick-pick popup to reach a `bookmark` without expanding the pane, see [mission.md](mission.md#bookmarks).

## T2.7 - No start on recurring items

Read first: [mission.md](mission.md#recurring), [actions.md](actions.md#recurring-items)

- [x] `start` is unavailable for every item in `recurring`, also for its entry in the `bottom list`; `start new` and all other `actions` stay as they are
- [x] unit tests
- [x] specs updated
- [x] Freeplane is built so Igor can test it
- [x] Igor approves

Open points:

* Assumption to confirm: a recurring item that is already started on an old board can't be started again after `stop`; it leaves the `bottom list` at `new day`. `start new` is the way to continue.

## T2.8 - Summary of work done

Read first: [mission.md](mission.md#summary-of-work-done), [actions.md](actions.md#summary-of-work-done), [gui.md](gui.md#dialogs), [data-model.md](data-model.md#summary-of-work-done), [interface.md](interface.md#freeplane-integration-points), [tech-requirements.md](tech-requirements.md)

- [x] summary logic in `action` or `view`, no Swing: group `records` by node ID in the order of the first `record`, path of the last `record`, sum of work times (`0s` for `records` without), the running session of the `active` item with ` (running)` or ` (paused)`; line `<path> - <work time>`; time format of [gui.md](gui.md#record-hint) reused
- [x] integration: `summary of work done` in the context menu of `top list` `records`, `history` dates and `history` `records`; the list or date is resolved from the clicked row; the dialog; clipboard through the AWT toolkit; translation keys (English)
- [x] no undo step, no `new day` reminder, no update of the last action date; works when the `board map` is read-only
- [x] unit tests for the summary: one `node` several `records`, renamed `node`, same path for different `nodes`, no work time, order, running and paused `active` item with and without `records`, empty list, a deleted `node`, a `history` date; the dialog and clipboard are covered by the manual checklist: `top list` with the `active` item running and paused, a `history` date from a record and from the date node, edit the text and copy, Esc, a read-only map
- [x] specs updated
- [x] Freeplane is built so Igor can test it
- [x] Igor approves

Open points:

* Assumption to confirm: the dialog size (fixed width, about 10 lines, scrolls) is a first guess; tune it when Igor has seen it.
* Assumption to confirm: a `record` with work time known only partly is not marked; `0s` can understate old data.
* Assumption to confirm: nodes with identical paths stay separate lines, which can look like a duplicate in the text.
* Assumption to confirm: Enter in the text area copies and closes, as specified, so a new line can't be typed in it; lines can be edited and deleted. The dialog is 10 lines high and 60 characters wide, scrolls, and is not resizable by design of this first version.

## T2.9 - Recurring after bookmarks

Read first: [mission.md](mission.md#gui-layout), [gui.md](gui.md#layout), [tech-requirements.md](tech-requirements.md)

- [x] order of the subpanes: `history`, `bookmarks`, `recurring`, `urgent`, `work`; the reason (the three usually collapsed panes sit together) is written into [mission.md](mission.md#gui-layout)
- [x] specs updated
- [x] Freeplane is built so Igor can test it
- [x] Igor approves

Open points:

* Assumption to confirm: the saved pane heights are stored by position, so a board with saved heights has `recurring` and `urgent` swap their heights once. The defaults are unchanged.
* Decided: `recurring` stays expanded on first opening; only its position changed.
