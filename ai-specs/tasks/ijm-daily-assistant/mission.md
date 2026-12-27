---
description: Functional specification, glossary and source of truth for the "ijm-daily-assistant"; technical specs are derived from and validated against this file.
last_updated: 2026-12-27 16:14:19
status: functional Q&A complete, technical specifications derived; summary of work done added, awaiting Igor's review
followup: implement along tasks2.md
---

> **Status: authoritative.** This file is the source of truth for the project.
> It is a **functional** specification. Technical specifications are derived from it and must stay consistent with it,
> see [Derived specifications](#derived-specifications) and [Working agreement](#working-agreement).
> Where the text and a mock disagree, **the text wins**.

# Glossary

The following terms MUST be used throughout the specifications and always mean the same thing.

## Objects

1. `assistant` - the user-facing GUI solution that this document describes
2. `node` - a freeplane node in a freeplane map
3. `board map` - the one map whose `board` the `assistant` currently shows
4. `board` - the GUI concept that displays `work items` grouped and ordered within their `phase`
5. `work item` - a reference on the `board` to a `node`. A `work item` references exactly one `node`.
   It is displayed similarly, but not necessarily identically, to its `node`. It is either:
   * a `live item` - the current work item of a node, in `backlog`, `pending`, `recurring`, `urgent` or the `bottom list`
   * a `record` - a frozen past entry in the `top list` or `history`
6. `action` - something the user does with the `assistant`
7. `completed container` - the `node` titled `>>> COMPLETED : n <<<`, with `n` the number of `completed nodes` in it, that the `assistant` creates and keeps; the older title `>>> COMPLETED <<<` without a number is a legacy `completed container`, see [Completed](#completed)
8. `completed node` - a finished `node` that the `assistant` has moved into a `completed container`
9. `highlight` - the visual mark that shows a `node` has been on the `board`, see [Highlight](#highlight)
10. `bookmark` - a reference on the `board` to a `node`, kept in the `bookmarks` list to find concept `nodes` again. It is neither a `work item` nor a `record`. A `node` has at most one. It is not Freeplane's built-in bookmark, which the `assistant` neither uses nor changes. See [Bookmarks](#bookmarks)

## Status

`status` is node metadata, set through `actions` only.

| `status` | Meaning |
|---|---|
| `information` | just useful information; while `information`, such a node has no `work item`. `create` turns it into `TODO`, `start` into `in progress` |
| `TBD` | to be determined, possible candidate for `TODO`, has to be looked at and decided |
| `TODO` | work waiting for the user's execution |
| `in progress` | work that has been started and is not finished. Several `work items` can be `in progress`, only one can be `active` |
| `blocked` | work that can't be done because something blocks it |
| `DONE` | work fully completed |
| `irrelevant` | found to be irrelevant, kept for historical record |

## Active and paused

* `active` - the `work item` being worked on at this moment. At most one. Highlighted with a red border.
* `paused` - the user has stepped away; the `active` `work item` stays `active` and is marked `paused`.

## Phases

A `live item` is never without a place on the `board`.

* `backlog` - available for work some time in the future, user ordered
* `pending` - planned for work next, user ordered, primarily the daily plan
* `recurring` - `live items` for recurring work, user ordered. Its `live items` never leave it by working on them, see [Recurring](#recurring).
* `execution` - work that has been started, made of two lists:
  * `top list` - the log of the work done since the last `new day`, oldest first. One `record` each time a `work item` stops being `active`, and one when an item that is not `active` is finished or marked irrelevant, so the same `node` can appear several times. Framed and grayed out, for information only.
  * `bottom list` - started and unfinished `live items`, one per `node`. The `active` `work item` is its first entry.
* `urgent` - needs immediate attention. See [Urgent](#urgent).
* `history` - `records` of past days, grouped by date. A `node` can appear many times.

# Problems a solution must solve

## Current workflow - must be greatly improved and automated

All planning, all task scheduling, all task history.

* the user uses freeplane for daily scheduling of long lived related and unrelated tasks in a mind map
* the same mind map is used for several years, editing the `nodes` and their state daily
* color coding and icons mark the state of a `node`, used only as a visual reference
* the user must invest a lot of time and manual work each day to manage the lists
* information on actually worked-on tasks is lost, kept only in the user's head
* information on time spent on a task is lost even more, kept only in the user's head
* logging work time in jira (potentially other solutions as well) is done manually from memory, with the mind map only as a visual reminder
* at new year, the user copies the file to an archive path and manually deletes all months of the previous year except December

Example of the current workflow, color coding and icons: ![Current workflow](current-workflow.png)

## Wanted state

Concepts currently missing in freeplane:

1. a `board` of `work items`
2. managing `work items`: create, move, transition, remove
3. `phases` for `work items`
4. a daily log and `history` of what was worked on
5. alerts when the user's action is needed
6. a quick jump from a `work item` to its `node`

# Functional specification

## Scope of a board

* There is only one map with a `board` at a time: the `board map`.
* A map without a `board` can be given one by an explicit `action`.
* The `board` is stored inside the map file.
* The `assistant` stays bound to the `board map` while the user views other maps, and its alerts keep working.
* Opening a second map that has a `board` (for example an archived copy) changes nothing; it is ignored until the `board map` is closed.
* When the `board map` is closed, the `assistant` shows an empty state without alerts.
* Closing the `board map` or freeplane: the `active` item stays `active` and is marked `paused` if it was not; it is never stopped by closing. The time until it is resumed counts as pause, see [Pause reasons](#pause-reasons).

## Where the assistant lives

* Its own panel left of the map, next to the icon toolbar. The other tabs stay in freeplane's side panel on the right.
* The panel is resizable, and can be collapsed by its handle or a menu `action`. It is open on first start; the choice is remembered.
* `paused` (with its `active` item), ordering and collapsed sections survive saving the map and restarting freeplane.
* `board` changes mark the map as modified and are saved when the map is saved.
* Freeplane's undo reverts an `action` as one step, including the `board` and the `node` appearance.

## Actions

### Work actions

| Action | Effect | Resulting `status` |
|---|---|---|
| `start` | The `work item` becomes `active` and the first entry of the `bottom list`. A previously `active` item stops being `active`, gets a `record` in the `top list` and stays in the `bottom list` right below. Available from `backlog`, `pending`, `urgent` and the `bottom list`, not for `blocked` or `TBD` items, and never for an item in `recurring`, see [Recurring](#recurring). Also available on a `node` without a `live item`, whatever its `status`: the new item goes straight to the top of the `bottom list`. | `in progress` |
| `start new` | Asks the user for a name, creates a new `subnode` with that name as the last child of the selected `node` and `start`s it at once, as `start` does on a `node` without a `live item`. Available on any `node` and any `live item`, whatever its `status`. The target `node`, its `status` and its `live item` are not changed by it, except that an `active` target is stopped like any previously `active` item. The new `subnode` is never urgent. Cancelling the name dialog changes nothing. | `in progress` (the new `subnode`) |
| `pause` | The `active` item stays `active` and is marked `paused`. The user picks a reason from a configurable list, with optional free text. The list is read from a file the user edits, see [Pause reasons](#pause-reasons). | `in progress` |
| `resume` | Removes `paused`; work on the same item continues. | `in progress` |
| `stop` | The user puts the item down to continue later. Nothing is `active`. The item gets a `record` and stays in the `bottom list`. | `in progress` |
| `block` | The user can't continue. Adds the stop-sign icon to the `node`. Can't be started until unblocked. Stays where it is. | `blocked` |
| `unblock` | Removes the stop-sign icon. Does not start the item. | `in progress` if it had been started, otherwise `TODO` |
| `finish` | The work is complete. The item gets a `record` and leaves `backlog`, `pending` or the `bottom list`. Not available for an item in `recurring`. | `DONE` |
| `reopen` | A `DONE` item turns out not to be finished. It goes to the top of `pending`. | `TODO` |
| `undetermine` | The user can't determine what to do. Stays where it is, can't be started until set to `TODO`. | `TBD` |
| `set TODO` | For `live items` that are `in progress`, `blocked`, `TBD` or `irrelevant`, and for `nodes` without a `live item` that are `TBD` or `irrelevant`. Not for the `active` item: `stop` it first. Changes only the `status`; the place on the `board` and whether the item was ever started stay as they are. On a `blocked` item it removes the stop-sign icon. | `TODO` |
| `mark irrelevant` | Handled like `finish`, including that it is not available for an item in `recurring`. | `irrelevant` |
| `set information` | Applies to a `node` without a `live item`. | `information` |

Nothing is ever started automatically. After the `active` item is finished, blocked or stopped, nothing is `active`;
an interrupted item waits in the `bottom list` until the user consciously starts it.

* `block`, `finish`, `undetermine` and `mark irrelevant` work on any `live item` that is not `DONE` or `irrelevant`. On the `active` item they also stop it. `finish` and `mark irrelevant` always make a `record`; `block` and `undetermine` only on the `active` item.
* `finish` and `mark irrelevant` remove the item from `backlog`, `pending` or the `bottom list` at once, started or not. An urgent item stays in `urgent` until `new day`.
* `start` on another item while the `active` one is `paused` ends the pause and treats the paused item as interrupted.

### Board actions

| Action | Effect |
|---|---|
| `create` | Creates a `work item` for the selected `node`, with a target: `backlog`, `pending`, `recurring` or `urgent`. `status` becomes `TODO`, whatever it was before. If the `node` already has a `live item`, the existing one is selected instead. |
| `move` | Move between `backlog`, `pending` and `recurring`, and reorder within any of them. A not yet finished item that is not `active` can be sent from `execution` back to any of them, keeping its `status`; for an item already in `recurring` this only takes it out of the `bottom list`. Moving a started `recurring` item to `backlog` or `pending` takes it out of `recurring` and leaves it in the `bottom list`. Items flagged urgent can't be moved until the flag is removed. |
| `mark urgent` | Sets the urgent flag on an existing `node` or `work item`. |
| `unmark urgent` | Removes the urgent flag. Only ever done manually. A never started, unfinished item that shows only in `urgent` moves to the top of `pending`. |
| `remove` | Takes the `live item` off the `board`, from every place it has, so also from `recurring` and the `bottom list` together. The `node`, its `status`, its appearance and existing `records` stay. The `active` item must be stopped first. |
| `goto` | Switches to the `board map` if needed, unfolds it and selects the `node`. |
| `new day` | See [New day](#new-day). |
| `complete` | Moves a finished `node` into a `completed container`, see [Completed](#completed). | unchanged |
| `uncomplete` | Moves a `completed node` back to its original parent. | unchanged |
| `bookmark` | Adds the selected `node` as the last `bookmark`, see [Bookmarks](#bookmarks). If the `node` already has one, its row is selected and nothing else changes. No `status` change. | unchanged |
| `remove bookmark` | Takes the `bookmark` off the `board`. The `node` is not changed. | unchanged |
| `summary of work done` | Shows the work done in the `top list`, or on one date of `history`, as text that can be edited and copied to the clipboard, see [Summary of work done](#summary-of-work-done). Changes nothing on the `board`. | unchanged |
| `rename date` | Corrects the date of a day in `history`: all its `records` move to the new date, unchanged. Offered on a date of `history` only. The new date must not be in the future, must differ from the old one and must not exist in `history` yet; there is no merging of days. The time log is not changed. Never triggers the `new day` reminder. |

#### Pause reasons

* The reasons offered by `pause` come from a plain text file in the Freeplane user directory, one reason per line, in the order shown. The first version ships with: Lunch, Break, Meeting, Call, Interruption, Private, End of day, Other.
* A reason is only a label. `pause` with `End of day` behaves like any other `pause`: the item stays `active` and `paused`, and nothing else happens.
* The file is read each time `pause` asks for a reason, so edits apply without restarting freeplane. If it is missing it is created with the defaults; if it is empty or unreadable, the defaults are used and a warning is logged.
* The recorded pause keeps the reason text as it was chosen; later edits of the file never change recorded pauses.
* Closing the `board map` or freeplane pauses the `active` item with the fixed reason `Closed`. It is not part of the file and is never offered by `pause`.

## Access to actions

* Every `action` is available from a context menu, on the `work item` or the `node`.
* `start`, `stop`, `pause`, `resume`, `finish` and `goto` can also have keyboard shortcuts. `start new` is offered in the context menus only.
* Drag and drop moves and reorders items. Dragging a map `node` onto `pending`, `backlog`, `recurring` or `urgent` is `create`. Dragging a map `node` onto `bookmarks` is `bookmark`, and a `bookmark` row can be reordered within `bookmarks`.
* `bookmark` and `remove bookmark` are also available in the `node` context menu and in the Tools submenu; `remove bookmark` and `goto` in the context menu of a `bookmark` row. Both `actions` can have keyboard shortcuts.
* The `top list` and `history` are read-only: their `records` never change. They offer `goto`, `summary of work done` and, in the context menu, `reopen` while the `node` is `DONE`. The one exception is `rename date`, which changes only the date a day of `history` is filed under; it is offered in the context menu of a date of `history`.

## Urgent

* A `work item` becomes urgent either by `create` with target `urgent` or by `mark urgent` later.
* The urgent flag is permanent until removed manually. It stays on a `DONE` item and on its `records`.
* The `urgent` subpane lists the `live items` that carry the flag.
* A flagged item that was in `backlog`, `pending` or `recurring` stays there and also shows in `urgent`.
* An item created as `urgent` shows only in the `urgent` subpane until started.
* A started urgent item also appears in `execution`.
* `DONE` and `irrelevant` urgent items leave the `urgent` subpane at `new day`.

## Recurring

For work that comes back again and again. The user works on it with `start new`, which leaves the recurring item as it is and does the work in a new `subnode`. `start` is not available for an item in `recurring`.

* An item in `recurring` never leaves it by working on it. `start` is not available for it, neither on its row in `recurring` nor on an entry it may still have in the `bottom list`; such an entry can only exist on a board saved before this rule. An item that is already `active` or started keeps `stop`, `pause`, `resume`, `block` and the other `actions`, and shows in both places until `new day`, like a started urgent item shows in `urgent` and `execution`.
* `finish` and `mark irrelevant` are not available for it. It leaves `recurring` only by `move` to `backlog` or `pending`, or by `remove`.
* `block`, `unblock`, `undetermine` and `set TODO` work as for any `live item`; a `blocked` or `TBD` item stays in `recurring`.
* The urgent flag works as in `backlog` and `pending`: the item stays in `recurring`, also shows in `urgent`, and can't be moved until the flag is removed.
* `recurring` has no `status` of its own. `create` with target `recurring` sets `TODO` as everywhere else.
* `new day` takes started recurring items out of the `bottom list` and resets them, see [New day](#new-day).

## Bookmarks

To organize concept `nodes`: `recurring` is for starting new child `nodes`, `bookmarks` is for finding concept `nodes` again. Any `node` can be bookmarked, whatever its `status`, with or without a `live item`.

* **Entity:** a `bookmark` is not a `work item` and has no `status`, place on the `board` or phase. It offers none of the work or board `actions`, only `goto` and `remove bookmark`.
* **Subpane:** `bookmarks`, titled `Bookmarks`, between `history` and `recurring`. A flat list, ordered by the user, newest at the bottom, reorderable by drag and drop. There are no groups.
* **Row:** looks like a `record` in the `top list` and `history` (tree font, path title without the map root shortened from the left, tooltip with the full path), without the grey overlay and without any icon of its own. A row is live, not frozen: it follows the `node` when it is renamed, moved or recolored, and shows the colors and icons the `node` has. It has no name of its own. Click selects, double click is `goto`.
* **On the map:** a `node` with a `bookmark` shows a bookmark icon, drawn by the map view as a state icon. It is never stored on the `node` or in the map, never travels with a copy, and cannot be removed by hand except through `remove bookmark`. A `bookmark` adds no `highlight`.
* **Independent of work:** a `node` can have a `bookmark` and also a `live item` or `records`. `finish`, `remove`, `new day`, `complete` and `uncomplete` never change a `bookmark`. A `bookmarked` `node` and a `node` with a bookmarked descendant stay completable; the row then shows the new path inside the `completed container`, and `goto` unfolds down to the `node`.
* **Collapsed use:** the pane is usually kept collapsed. A collapsed pane lists nothing, so the user expands it, double clicks a row and collapses it again. On first opening it is collapsed; the choice and the height are remembered like for the other subpanes. A quick pick without expanding is a possible future improvement.
* **Scope:** `bookmarks` belong to the `board`, so only to the `board map`. Other maps show no `bookmarks`, and bookmarks to `nodes` in another map do not exist.
* **Lifecycle:** deleting a `bookmarked` `node` removes its `bookmark` without a warning, in the same undo step. Cut hides the row, and a paste back into the `board map` restores it; a `node` pasted anywhere else loses it, a copy of a `node` gets none, and moving a `node` to another map counts as deleting it.
* **Never alerts:** no alert belongs to `bookmarks`; it never flashes and its title never changes.

## New day

`new day` is always triggered manually, so late work is never cut off.

1. The `active` item, if any (`paused` or not), is stopped. Its `record` goes to the bottom of the `top list`.
2. A confirmation dialog proposes a date the user can change. The proposed date is the day on which most of the work in the `top list` was done, so working yesterday and triggering at 2 a.m. proposes yesterday.
3. The `top list` is copied to `history` under that date and emptied. The `bottom list` is not copied. With an empty `top list`, nothing is added to `history` and no date is asked for.
4. `DONE` and `irrelevant` items still on the `board` are removed. Then the finished `nodes` of the `records` that were in the `top list` are `completed` under the confirmed date, see [Completed](#completed).
5. Unfinished items, including `blocked` and `TBD`, stay in the `bottom list`, except items in `recurring`: they leave the `bottom list` and stay in `recurring`. Of these, `in progress` ones become `TODO`; `blocked` and `TBD` ones keep their `status`. All of them count as never started afterwards.
6. Nothing is `active`.

Cancelling the date dialog aborts the whole `new day`, including step 1.

Why the `active` item is stopped, also when `paused`: `new day` is usually triggered many hours after the work. Stopping the item puts it at the top of the `bottom list`, so the user does not have to search for it, and the `start work` alert that follows forces the user to think about the work of the day just ended before starting anything new. An item left `active` and `paused` across days would hide that decision.

If the user forgot to run it, the `assistant` reminds them on the first `action` of a later calendar day, but never runs it by itself. `goto` doesn't count for this reminder.

## Completed

`completed` keeps the map small by moving finished `nodes` out of sight without deleting them. `finished` means `DONE` or `irrelevant`. `complete` and `uncomplete` change neither the `status` nor the appearance of the `node`, and `completed` is not a `status`.

* **When:** `new day` completes the `nodes` of the `records` that were in the `top list` and whose `status` is still `DONE` or `irrelevant` at that point (a `node` reopened since stays). `complete` does it for one `node` at any time.
* **Which nodes:** a `node` is completable when it is `DONE` or `irrelevant`, has no `live item` and is not yet `completed`, is not the map root and is not inside a `completed container`, and none of its descendants has a `live item` or an unfinished `status` (`TODO`, `in progress`, `blocked`, `TBD`). A `node` that fails this at `new day` stays where it is and a line is logged. The whole subtree moves with the `node`. When a finished `node` and its finished descendant are both candidates, only the topmost moves.
* **Where:** the `completed container` is a child of the parent of the `node`, created as its last child, folded, when missing. Inside it a tree `year / month / date` is created as needed, ordered by date, for example `>>> COMPLETED <<< / 2026 / 2026-12 / 2026-12-13 / node`. A `completed node` is appended at the end of its date. Existing parts are found by exact title.
* **Less visible:** the `completed container` gets font size 8 and grey (`#A4A4A4`) text and edge, as direct formatting, when the `assistant` creates it and again whenever a `node` is completed into an existing one, so older containers turn grey at their next use. Only the container: the year, month and date `nodes` and the `completed nodes` keep their look. `uncomplete` and `new day` do not restyle anything else.
* **Count in the title:** the title is `>>> COMPLETED : n <<<`, `n` in plain digits without separators, for example `>>> COMPLETED : 1234 <<<`. `n` is recounted from the tree, not incremented: the number of `nodes` that are direct children of the date `nodes` of the container. Descendants of a `completed node`, and `nodes` placed by hand directly under the container, a year or a month, are not counted. `complete`, `uncomplete` and `new day` recount the container they change and rewrite the title when it differs, so manual edits inside a container show up at the next of these `actions` on it. A legacy container is found by its old title and gets the new title the same way, also by `uncomplete`. A container is found by either title form, exactly as written; any other title is not a container. An emptied container is deleted as before, so `0` is shown only for a moment.
* **Which date:** at `new day` the confirmed date. For `complete` the date of the latest finishing `record` of the `node` (today if it is in the `top list` or has none).
* **uncomplete:** puts the `node` back as the last child of its original parent, which is stored by the `assistant`. Not available when that parent no longer exists. Date, month, year and `completed container` nodes left empty are deleted again.
* `reopen`, `start`, `start new` (on it as parent), `set TODO`, `set information` and `create` on a `completed node` first `uncomplete` it, in the same undo step.
* One undo step each, including every created or deleted `node`. Both `actions` count for the `new day` reminder.

## History

* A tree: year → month → date, newest at the bottom.
* A date keeps its `records` in the order worked, including repeats.
* Running `new day` twice for the same date appends to that date.
* On first opening, the current year and month are expanded and all dates collapsed. The user's choices are remembered.
* Read-only, except that a date can be renamed with `rename date`. Nothing can be deleted from `history` in the first version.

## Summary of work done

To see and copy what was worked on in a day, for a report or for logging time by hand. It is read-only and derived from the `records`; nothing is stored.

* **Where:** in the context menu of a `record` in the `top list`, which summarizes the whole `top list`, and in the context menu of a date of `history` and of a `record` under it, which summarize that whole date. It is not offered anywhere else: no toolbar button, Tools entry or shortcut. It works whenever a `board` exists, also when the `board map` is read-only.
* **One line per unique `work item`:** a `node` appears once, however many `records` it has in the list. Different `nodes` with the same path are different lines. A deleted `node` still appears: its `records` keep their text.
* **Line:** `<path> - <work time>`, for example `Topic 1 / Epic 1 / Task 1 - 2h 35m 10s`.
  * `<path>` is the title of the last `record` of the `node` in the list, so renaming a `node` later never changes the summary of a past day.
  * `<work time>` is the sum of the work time of all `records` of the `node` in the list, in the format of the [record hint](gui.md#record-hint). A `record` without work time, made without a work session or before the session was stored, counts as `0s`; a `node` that has only such `records` shows `0s`.
* **Order:** by the first `record` of each `node` in the list, so the day reads as it was worked.
* **No header and no total:** only the lines, so the text pastes anywhere.
* **The `active` item in the `top list` summary:** the work time of its running session, pauses excluded and frozen while `paused`, is counted up to the moment the summary is made. It is added to the line of its `node`, or becomes a last line when the `node` has no `record` in the `top list`. That line ends with ` (running)`, or ` (paused)` while the item is `paused`, for example `Topic 1 / Task 1 - 1h 5m 0s (paused)`. A date of `history` has no such line.
* **Dialog:** the text is shown in an editable text area with the buttons `Copy` and `Close`. `Copy` puts the text as shown, edits included, on the clipboard and closes the dialog; Enter does the same, Esc closes. The title names the list: `Today` for the `top list`, otherwise the date. Edits never change the `board`; they are lost when the dialog closes. The text is a snapshot taken when the dialog opens.
* **Not a board change:** it is not an undo step, never triggers the `new day` reminder and does not update the last action date, like `goto`.

## Work item appearance and link to the node

* Title: the `node` path without the map root, for example `Topic 1 / Epic 1 / Task 1`. Long paths are shortened from the left, a tooltip shows the full path.
* `live items` follow the `node` when it is renamed or moved.
* Hovering over a `record` in the `top list` or in `history` shows the full path and, below it, when its work session started and how long was worked in it, for example `09:32 : 1d 23h 59m 59s`. Hovering over the `active` `work item` shows the same line for its running work session, pauses excluded, and frozen while it is `paused`. See [gui.md](gui.md#record-hint).
* `records` keep the title and color they had when made. A task finished later doesn't turn earlier days green.
* Cutting a `node` never warns. Pasting it back into the `board map` keeps its data; otherwise its `live item` is dropped.
* Deleting a `node` that only has a `bookmark` never warns; the `bookmark` goes with it, see [Bookmarks](#bookmarks).
* Deleting a `node` that has a `live item`: the `assistant` warns first. If confirmed, the `live item` is removed. `records` keep their text, `goto` is disabled for them.

## Colors and icons

The `assistant` sets the `node` appearance when its `status` changes, replacing manual coloring.
Coloring a `node` by hand does not change its `status`. Loading the map reapplies the `status` appearance. Parent `nodes` never change their appearance automatically.
Colors are taken from [current-workflow.png](current-workflow.png).

| `status` | Normal | Urgent |
|---|---|---|
| `TODO` | pale red | red |
| `in progress` | pale yellow | yellow |
| `DONE` | pale green, grey text | green |
| `TBD` | pale purple | magenta |
| `blocked` | previous color plus stop-sign icon | same |
| `irrelevant` | light grey, grey text | same |
| `information` | pale blue | strong blue |

* The black "high visibility" style is not used by the `assistant`.
* The `meeting`, `call`, `message` and `chore items` icons are set by hand. The `assistant` shows them on the `work item` and gives them no behaviour.
* `nodes` colored before using the `assistant` have no `status` until a `work item` is created or a `status` is set. Old colors are not imported.

## Highlight

A visual cue in the map that shows the user which `nodes` have been on the `board`, so the map can be organized and structured around `work items`.

* **Which nodes:** every `node` that has a `live item`, or a `record` in the `top list` or in `history`. In other words: a `node` that has been on the `board`. `remove`, `finish` and `new day` therefore do not clear the `highlight` of a `node` that has a `record`. It goes only when the `node` has neither a `live item` nor any `record`: when a `node` never had a `record` and loses its `live item`, or when its `records` are gone.
* **Bookmarks add none:** a `bookmark` is not a `live item` or a `record`, so a `node` that only has a `bookmark` is not highlighted; a `node` with both gets the `highlight` from the `live item` or `record`, see [Bookmarks](#bookmarks).
* **One look for all:** a single color and thickness. It does not vary with `status`, `urgent`, `active`, `paused`, `blocked`, nor between a `live item` and a `record` only; the fill color already shows the `status`.
* **Color:** black, fixed; not configurable.
* **Thickness:** 2 px at 100% zoom, scaled with the zoom of the map, but never thinner than 1 px while the `node` itself is drawn.
* **Folded parents:** no hint. A folded `node` shows a `highlight` only when it has one itself; `nodes` inside a folded branch are not signalled on their ancestors, in line with parent `nodes` never changing their appearance automatically.
* **Switch:** a checkbox entry "Show highlights" in the Tools submenu, on by default. It can have a keyboard shortcut like the other `assistant` entries. The choice is remembered across restarts as a Freeplane setting, not stored in the map. It is not an `action` on the `board`.
* **Where it shows:** on screen, in every view of the `board map`. Exports and printing do not include it. Other maps, which the `assistant` ignores, show none.
* **Appearance of the node stays intact:** size, color, font and icons are not changed. The `highlight` is drawn by the map view around the `node`, outside its content, and is never stored on the `node` or in the map. It therefore also never travels with a copy of a `node`, and a border the user set by hand is neither used nor changed.
* **No margin:** the band lies directly against the content of the `node`, with no gap between them. The red selection frame is drawn further out, so both stay visible when the `node` is selected.

Why it is not narrower: a `highlight` limited to `live items` would vanish on `finish`, while the `node` and its `record` stay in the map. Marking everything that has ever been on the `board` keeps the cue stable and simple, at the price of its meaning being "has been on the `board`", not "is on the `board`".

How the number of highlighted `nodes` stays small, and why it is not a rendering problem:

* `new day` moves finished `nodes` into a `completed container`, which is folded and out of sight, see [Completed](#completed).
* The user plans to delete old `records` together with their `nodes` about once a year, which removes their `highlight` with them. Nothing is deleted from `history` yet in the first version, see [History](#history).
* Painting is cheap even with thousands of highlighted `nodes`: it costs one set lookup per `node` that is actually painted, so only the visible part of the map counts, not the number of highlighted `nodes`. If that proves wrong, the fallback is a stored border on the `node`.

## Alerts

An alert is two fold, both in sync:

1. flashing background of the subpane
2. title of the subpane changing back and forth, between its normal title and the alert title

The normal title of the `work` subpane names the `active` item, see [GUI layout](#gui-layout).

Only one alert is shown at a time. The table lists them by precedence, highest first.

| Precedence | Alert | Condition | Subpane | Title | Color |
|---|---|---|---|---|---|
| 1 | `paused` - nobody is here to do anything | the `active` item is `paused` | `work` | `Work - PAUSED, RESUME WORK` | blue |
| 2 | `urgent` - urgent first | an urgent item is `TODO` or `in progress` and the `active` item is not urgent | `urgent` | `Urgent - START URGENT TASK` | magenta |
| 3 | `start work` - normal work | nothing is `active` | `work` | `Work - START A TASK` | magenta |

* Why `paused` outranks `urgent`: `paused` means nobody is at the screen, so an `urgent` alert would not be seen. The user must `resume` first; then the `urgent` alert shows at once. With two alerts in a row it is more visible than one alert shown to nobody.
* The goal is to be visibly irritating, impossible to miss.
* While an urgent item is `active`, other waiting urgent items don't alert.
* No snooze. An alert stops only when its cause is gone, or the `assistant` is hidden or closed.
* The title bar of the subpane flashes too, whether the subpane is collapsed or expanded.
* First version: no alert outside the `assistant` (hidden panel, freeplane in background).

## Time recording

The start and end of every work session and every pause with its reason are recorded from the first version.
Only the session line of a `record` and of the `active` `work item` is displayed, see [Work item appearance and link to the node](#work-item-appearance-and-link-to-the-node); there is no reporting yet.

# GUI mocks, layout and user flows

Mocks are illustrations. The actual visual implementation must be as standard as possible.
Colors follow `current-workflow.png`, the mocks mimic them as closely as possible.

## GUI layout

![gui-1-layout](gui/gui-1-layout.png)

Five vertically resizable subpanes:

1. `history` - collapsible tree of `records` per day
2. `bookmarks` - collapsible list of `bookmarks`, user ordered, see [Bookmarks](#bookmarks)
3. `recurring` - collapsible list of the `live items` in `recurring`, user ordered
4. `urgent` - collapsible list of urgent `work items`
5. `work` - three collapsible sections:
   * `execution` - `top list` and `bottom list`
   * `pending`
   * `backlog`

The title of the `work` subpane is `Work - ` followed by the title of the `active` item, for example `Work - Topic 1 / Epic 1 / Task 1`, and `Work` while nothing is `active`. A long item title is shortened as on `work items`, a tooltip shows the full path.

Why this order: `history`, `bookmarks` and `recurring` are usually collapsed, out of the way until they are needed. This was learned from daily use. They are therefore kept together at the top, so that `urgent` and `work`, which are in use all day, follow directly below them and the collapsed title bars don't separate them.

All sections are collapsible. On first opening `bookmarks` and `backlog` are collapsed and `urgent`, `recurring`, `work`, `execution` and `pending` are expanded; for `history` see [History](#history).

A status bar at the bottom is reserved for future use.

## Alert mocks

Urgent and start work alerts:
![gui-2-alerts](gui/gui-2-alerts.png)

Paused alert:
![gui-day-1-3-finish](gui/gui-day-1-3-finish.png)

## User flows

### Day 1

#### 1. Start the day

![gui-day-1-1-start](gui/gui-day-1-1-start.png)

`execution` is empty and nothing is `active`, so the `start work` alert flashes. Earlier days are in `history`, collapsed.
`pending` is taken from the top.

#### 2. Working for some time

![gui-day-1-2-continue](gui/gui-day-1-2-continue.png)

The user starts "Topic 1 / Epic 1 / Task 1" from the top of `pending`. It moves to `execution`, becomes `in progress` and `active`, and the alert disappears.
Later the user starts "Topic 2 / Epic 1 / Task 2"; Task 1 gets a `record` and waits below. The user finishes Task 2, then starts Task 1 again.
The `top list` holds two `records`, and "Topic 1 / Epic 1 / Task 1" is `active`.

#### 3. End of the day

![gui-day-1-3-finish](gui/gui-day-1-3-finish.png)

The user ends the day with `pause`. The `paused` alert flashes.

### Day 2

#### 1. Start the day

![gui-day-2-1-start](gui/gui-day-2-1-start.png)

The `paused` alert is still on from the day before. The user triggers `new day` and confirms the proposed date.
The paused item is stopped, the `top list` moves to `history`, the unfinished Task 1 stays in the `bottom list`, and the `start work` alert flashes.

#### 2. Planned work

![gui-day-2-2-continue](gui/gui-day-2-2-continue.png)

The user starts "Company / Planning" from `pending`. It goes above the unfinished Task 1.

#### 3. First urgent item arrives

![gui-day-2-3-urgent-1](gui/gui-day-2-3-urgent-1.png)

Several items have been worked on, "Task 3" was finished, and "Topic 2 / Task 1" is `active`.
"Backup the failed systems" is created as `urgent`; the `urgent` alert flashes.

#### 4. Working on the urgent item

![gui-day-2-4-urgent-1-work](gui/gui-day-2-4-urgent-1-work.png)

The user starts the urgent item. "Topic 2 / Task 1" gets a `record` and waits right below.

#### 5. Back to work, second urgent item arrives

![gui-day-2-5-urgent-2](gui/gui-day-2-5-urgent-2.png)

The user finishes the backup and consciously starts "Topic 2 / Task 1" again.
"Call the boss immediately" is created as `urgent`; the alert flashes.

#### 6. Working on the second urgent item

![gui-day-2-6-urgent-2-work](gui/gui-day-2-6-urgent-2-work.png)

#### 7. Continue

![gui-day-2-7-continue-2](gui/gui-day-2-7-continue-2.png)

The user finishes the call, resumes work on "Topic 2 / Task 1" by starting it, finishes it, and starts "Topic 1 / Epic 1 / Task 2".

### Day 3

![gui-day-3-1-start](gui/gui-day-3-1-start.png)

The user triggers `new day`. The `active` item is stopped, the `top list` moves to `history`, finished items leave `execution` and `urgent`,
unfinished items stay in the `bottom list`, and the `start work` alert flashes.

## Known differences between mocks and text

* all mocks: the `bookmarks` subpane between `history` and `recurring` and the `recurring` subpane between `bookmarks` and `urgent` are not shown.
* `gui-1-layout`: expanded history dates show the collapsed triangle; an urgent `TODO` item is shown without the `urgent` alert.
* `gui-2-alerts`: two alerts are shown at once; by the text only the one with the highest precedence is shown.
* `gui-day-2-3` to `gui-day-2-7`: some unfinished items are missing from the `bottom list`; by the text, every started and unfinished item is listed there.
* `gui-1-layout` to `gui-day-2-7`: the `top list` is shown at full height; it shows at most 5 `records` and scrolls, see [gui.md](gui.md#top-list).
* `gui-day-3-1`: earlier history is not shown; the order of the `bottom list` may differ, by the text the most recently `active` item is first.

# Future improvements

1. displaying and reporting time spent on `work items`
2. logging work to jira or other solutions
3. new year handling: archiving the map and cleaning up the previous year's `history`
4. alerts visible outside the `assistant`

# Tech requirements

Constraints for the technical specifications.

1. everything is defined and implemented modularly and independently: data model, interfaces, gui, actions. A change in one aspect must not cause changes in others
2. user actions are achievable in the usual ways (menu, context menu, keyboard shortcut, ...), but not necessarily all of them, see [Access to actions](#access-to-actions)
3. work can start and continue so that open questions can't break anything already defined or implemented
4. the implementation starts fresh: the unfinished `freeplane_plugin_workscheduler` on branch `feat/1.13.x_IGOR_0` is ignored

# Derived specifications

Elaborated from this file through Q&A with Igor.

* `overview.md` - index and source-of-truth policy
* `gui.md` - screen layout and components
* `actions.md` - every user action, trigger and effect
* `data-model.md` - data stored in the map
* `interface.md` - interfaces and integrations within freeplane and with external systems
* `tech-requirements.md` - platform constraints and stack choice
* `tasks2.md` - the active task file: ordered implementation milestones, checked off as work proceeds, see [Task files](overview.md#task-files)
* `tasks.md` - retired task file (`M0` to `M9.16`), history only

# Working agreement

These rules govern every change to the implementation or a spec, for anyone (human or AI) working on this project:

1. **Specs stay in sync with implementation.** Any implemented change (code, data model, styling, behavior) is matched by updating every spec that describes it, as part of the same piece of work.
2. **Before introducing any change, check it against the existing state:** this file, derived specs and implemented behavior. A conflict is **never resolved silently**: stop and consult Igor before changing anything.
3. **This file validates the other files, not the other way round.**
4. **Igor may add or change requirements in this file at any time.** Resolve new or changed details through Q&A, then update every affected spec.
