---
description: Ordered implementation milestones of the ijm-daily-assistant, checked off as work proceeds.
last_updated: 2026-12-13 01:54:00
status: M7, M9.1, M9.2, M9.3, M9.5, M9.6, M9.7, M9.8, M9.9, M9.10 and M9.11 approved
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

- [x] move the board to the left of the map

### M9.2 - Active item in the `work` title

Read first: [gui.md](gui.md), [mission.md](mission.md#alerts)

- [x] the title bar of the `work` subpane also shows the title of the `active` item

### M9.3 - Start from the `node` context menu without a `live item`

Read first: [actions.md](actions.md), [data-model.md](data-model.md), [mission.md](mission.md#actions)

- [x] `start` in the `node` context menu works on a `node` without a `live item`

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

### M9.5 - Light font for work items

Read first: [gui.md](gui.md#work-items), [mission.md](mission.md#work-item-appearance-and-link-to-the-node), [current-workflow.png](current-workflow.png)

- [x] all item rows use the tree font of the look and feel (`Tree.font`), as the `history` year, month and date labels do: `top list`, `bottom list`, `urgent`, `pending`, `backlog` and `history` `records`. No font style is forced.
- [x] the `active` item is marked by its red border only, not by font weight
- [x] title bars of subpanes and sections stay bold
- [x] the empty state texts, menus, dialogs and tooltips are not changed
- [x] colors and the `top list` grey overlay are not changed
- [x] the manual checklist includes legibility of grey `DONE` and `irrelevant` rows, in and outside the `top list`; adjust only after Igor has seen it
- [x] [gui.md](gui.md#work-items) describes the font

Background: item rows set `Label.font`, which is bold in the Metal look and feel, while the `history` labels use the plain `Tree.font`.

### M9.6 - Scrollable top list

Read first: [gui.md](gui.md#top-list), [mission.md](mission.md#phases), all mocks in [gui/](gui/)

- [x] the `top list` is at most 5 items high and gets a vertical scrollbar when it holds more
- [x] when a `record` is added, the `top list` scrolls to the bottom, so the new one is visible

### M9.7 - Start new

Read first: [actions.md](actions.md#start-new), [gui.md](gui.md#dialogs), [data-model.md](data-model.md#undo), [interface.md](interface.md), [mission.md](mission.md#actions)

- [x] `start new` in the context menus of a `live item` and of a `node`: name dialog, new last-child `subnode`, started at once
- [x] dialog: parent path shown, empty field, OK disabled while blank, Enter confirms, Esc and Cancel abort
- [x] parent unchanged (except being stopped if `active`), new `subnode` not urgent, folded parent unfolded
- [x] `new day` reminder before the dialog
- [x] node creation and start are one undo step
- [x] unit tests for availability, name validation and the action logic; manual checklist for the dialog and undo

Note: `start new` is not offered on `records`, and has no shortcut, Tools entry or toolbar button.

### M9.8 - Set TODO on started items

Read first: [actions.md](actions.md#availability), [mission.md](mission.md#work-actions)

- [x] `set TODO` is also available on a not `active` `live item` that is `in progress` or `blocked`; status only, place and started flag unchanged, stop sign removed
- [x] unit tests for availability and effect

### M9.9 - Rename a date in history

Read first: [actions.md](actions.md#rename-date), [gui.md](gui.md#dialogs), [data-model.md](data-model.md#record), [mission.md](mission.md#board-actions)

- [x] `rename date` in the context menu of a date node of `history`: moves all `records` of the day to the new date
- [x] dialog with the `new day` date control; OK disabled for an unchanged, future or existing date, with a message
- [x] expanded state follows, new date selected and shown, time log untouched
- [x] no `new day` reminder, one undo step
- [x] unit tests for the rules; manual checklist for the dialog, tree and undo

### M9.10 - Hint on records

Read first: [gui.md](gui.md#record-hint), [data-model.md](data-model.md#record), [mission.md](mission.md#work-item-appearance-and-link-to-the-node)

- [x] a new `record` stores the start and the work time (without pauses) of its session
- [x] tooltip of a `record` in the `top list` and `history`: path, then `<start> : <work time>`; date added when it differs from the date the `record` is filed under
- [x] `records` without a session show "no work session"; older `records` show the path only
- [x] unit tests for the formatting, the stored values and the round trip

### M9.11 - Recurring phase

Read first: [mission.md](mission.md#recurring), [actions.md](actions.md#recurring-items), [data-model.md](data-model.md), [gui.md](gui.md#recurring-subpane), [gui.md](gui.md#drag-and-drop)

- [x] model: `recurring` list; a started item has places in `recurring` and the `bottom list`
- [x] persistence: optional `recurring` list in format version 1, absent read as empty, round trip
- [x] actions: `start` keeps the item in `recurring`; `finish` and `mark irrelevant` unavailable; `create` target `recurring`; `move` between `recurring`, `pending` and `backlog`; `remove` from all places
- [x] `new day`: recurring items leave the `bottom list`, `in progress` becomes `TODO`, `blocked` and `TBD` keep their `status`, started flag cleared
- [x] GUI: `recurring` subpane between `urgent` and `work`, expanded on first opening, never flashes; "Move to recurring" and `create` target in the context menus; drag and drop as in [gui.md](gui.md#drag-and-drop)
- [x] unit tests for availability, the actions, `new day` and the round trip; manual checklist for the subpane, drag and drop, `start new` on a recurring item and `new day`

### M9.12 - Elapsed time on the active item

Read first: [gui.md](gui.md#record-hint), [data-model.md](data-model.md#time-log), [mission.md](mission.md#work-item-appearance-and-link-to-the-node)

- [x] the tooltip of the `active` item shows the path, then `<start> : <work time>` of its running session on every row it has
- [x] work time excludes pauses, frozen while `paused`; computed when the tooltip opens
- [x] start shows the date when it is not today
- [x] other `live items` keep the path-only tooltip
- [x] unit tests for the formatting from the open `time_log` entries (running, paused, started on an earlier day); manual checklist for the tooltip on `bottom list`, `urgent` and `recurring` rows

### M9.13 - Configurable pause reasons

Read first: [mission.md](mission.md#pause-reasons), [gui.md](gui.md#dialogs), [data-model.md](data-model.md#time-log), [interface.md](interface.md#configuration)

- [x] model: the pause reason is text instead of a fixed set; old `reason` values read as they are; the format version stays 1
- [x] configuration: reader for `pause-reasons.txt` with comments, blank lines, creation of the defaults when missing, fallback to the defaults when empty or unreadable (with a warning)
- [x] default reasons: Lunch, Break, Meeting, Call, Interruption, Private, End of day, Other
- [x] `pause` dialog: drop-down filled from the file, read each time it opens; last reason preselected, otherwise the first
- [x] remove the translation keys of the old fixed reasons that are no longer used
- [x] unit tests for the reader, the fallback, the preselection rule and the round trip of old and new reasons; manual checklist for editing the file and the dialog

### M9.14 - Pause instead of stop on close

Read first: [mission.md](mission.md#scope-of-a-board), [mission.md](mission.md#pause-reasons), [actions.md](actions.md#closing-and-loading), [interface.md](interface.md#required-core-changes), [data-model.md](data-model.md#time-log)

- [x] closing the `board map` or freeplane pauses an `active`, not `paused` item before the save prompt, with the fixed reason `Closed` and no note; nothing is stopped
- [x] an already `paused` item is left unchanged; no `record` is made
- [x] `Closed` is not part of the configured reasons and not offered in the `pause` dialog
- [x] after the next start the item is `active` and `paused`, the `paused` alert shows, the open pause is not counted as work time
- [x] unit tests for the close command (active, paused, nothing active) and the round trip of the `Closed` reason; manual checklist for closing the map and quitting with a save prompt, cancel, discard and the next start

### M9.16 - Completed

Read first: [mission.md](mission.md#completed), [actions.md](actions.md#complete-and-uncomplete), [data-model.md](data-model.md#completed-node)

- [x] model and persistence: `completed_nodes` (node ID to original parent ID), optional element, part of the undo snapshot, round trip
- [x] rules: `Completion` decides availability, the topmost nodes at `new day` and the date
- [x] `complete` and `uncomplete` in the `node` and `record` context menus and the Tools submenu; `completed container` and `year / month / date` created and removed as needed, in one undo step
- [x] `new day` completes the finished `nodes` of the `top list` under the confirmed date
- [x] `reopen`, `start`, `start new`, `set TODO`, `set information` and `create` on a `completed node` `uncomplete` it first
- [x] unit tests for the rules and the round trip; manual checklist: new day with finished nodes (also nested and with an unfinished child), `complete` and `uncomplete` from the context menu, undo of each, `reopen` of a completed node, folded container, second completion into the same date
