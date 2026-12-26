---
description: Every user action of the ijm-daily-assistant with its trigger, availability and effect.
last_updated: 2026-12-26 19:00:25
status: Q&A complete
---

> Derived from [mission.md](mission.md), which defines the terms used here. On conflict, `mission.md` wins; conflicts are never resolved silently.
> The base effect of each `action` is in [mission.md](mission.md#actions) and is not repeated; this file adds availability and the cases it leaves open.

# General rules

* Every `action` is one undo step, see [data-model.md](data-model.md#undo).
* Every `action` handles exactly one `node` or `work item`. No multi-selection.
* Cancelling a dialog of an `action` changes nothing.
* Unavailable `actions` are disabled.
* No default keyboard shortcuts; the user assigns them with Freeplane's hotkey assignment.
* A board can be added to a map, but not removed.

# Triggers and targets

| Trigger | Actions | Target |
|---|---|---|
| context menu on a `work item` | all that are available for it | that item |
| context menu on a `node` | all that are available for it | that `node` or its `live item` |
| drag and drop | `move`, `create`, `bookmark`, reorder of `bookmarks` | dragged item or map `node`, see [gui.md](gui.md#drag-and-drop) |
| context menu on a `bookmark` row | `goto`, `remove bookmark` | that `bookmark` |
| toolbar | see [gui.md](gui.md#toolbar) | |
| Tools submenu | add board, `new day`, work and board actions | same as shortcuts |
| shortcut | `start` | selected `work item` or `node` |
| shortcut | `stop`, `pause`, `resume`, `finish`, `goto` | the selection if it is a `work item`, otherwise the `active` item |

`bookmark` and `remove bookmark` act on the selected map `node` from the `node` context menu, the Tools submenu and shortcuts, and `remove bookmark` on the selected `bookmark` row from its context menu. A `bookmark` row is not a `work item`: `start`, `stop`, `pause`, `resume` and `finish` never act on it. `goto` by shortcut or Tools entry acts on a selected `bookmark` row, otherwise as before. No toolbar button.

`records` offer `goto` and, in their context menu only, `reopen`, `complete`, `uncomplete` and `summary of work done`.

`summary of work done` is offered in the context menu of a `record` in the `top list` and of a date node and a `record` of `history`, nowhere else: no shortcut, Tools entry or toolbar button. Its target is the whole `top list` or the whole date of the `history`, not the `node` or `record` under the mouse.

`rename date` is offered in the context menu of a date node of `history`, nowhere else: not on year or month nodes, not on `records`, no shortcut, Tools entry or toolbar button. Its target is that date, not a `node` or `work item`.

`start new` is offered in the context menu of a `work item` (`live items` only, not `records`) and of a `node`, nowhere else: no shortcut, no Tools entry, no toolbar button.

A selected map `node` is not a selected `work item`: shortcuts and Tools entries for `stop`, `pause`, `resume`, `finish` and `goto` act on the `active` item. The `node` context menu acts on the `node`. Shortcut and Tools `start` act on the selected `work item`, otherwise on the selected map `node`.

The context menu offers `move` as "Move to pending", "Move to recurring" and "Move to backlog". All of them, and `create`, place the item at the end of the list.

# Availability

| Action | Available when |
|---|---|
| `start` | `node` without a `live item`, whatever its `status`; or a `live item`, not `active`, not in `recurring` (also not its entry in the `bottom list`), not `blocked`, `TBD`, `DONE` or `irrelevant` |
| `start new` | any `node` that exists, or any `live item` whose `node` exists, whatever the `status` |
| `pause` | the `active` item, not `paused` |
| `resume` | the `active` item, `paused` |
| `stop` | the `active` item, `paused` or not |
| `block` | `live item`, not `blocked`, `DONE` or `irrelevant` |
| `unblock` | `blocked` |
| `finish` | `live item`, not `DONE` or `irrelevant`, not in `recurring` |
| `reopen` | `DONE` `node`, with or without a `live item`; on a `record` only while the `node` exists |
| `undetermine` | `live item`, not `TBD`, `DONE` or `irrelevant` |
| `set TODO` | not `active`; `live item` that is `in progress` or `blocked`, or `TBD` or `irrelevant`; not on a started `irrelevant` item that shows only in `urgent` (see [tasks2.md](tasks2.md#t21---rare-and-unmapped-action-combinations)) |
| `mark irrelevant` | `live item`, not `DONE` or `irrelevant`, not in `recurring` |
| `set information` | `node` without a `live item` |
| `create` | any `node` |
| `move` | `live item` in `backlog`, `pending` or `recurring`, or unfinished and not `active` in `execution`; never while flagged urgent. "Move to recurring" is not offered for an item already in `recurring` that is not in the `bottom list` |
| `mark urgent` / `unmark urgent` | any `node` or `live item` without / with the flag |
| `remove` | `live item`, not `active` |
| `goto` | `work item` or `bookmark` whose `node` exists |
| `bookmark` | any `node` that exists and has no `bookmark`. The `node` context menu and the Tools entry offer `bookmark` or `remove bookmark`, whichever applies, as with `mark urgent` and `unmark urgent`. Dropping an already bookmarked `node` on the pane only selects its row |
| `remove bookmark` | `node` with a `bookmark`, or the selected `bookmark` row |
| `complete` | finished `node` (`DONE` or `irrelevant`) without a `live item`, not `completed`, not the map root, not inside a `completed container`, with no descendant that has a `live item` or an unfinished `status` |
| `uncomplete` | `completed node` whose original parent still exists |
| `summary of work done` | a `record` of the `top list` or `history`, or a date of `history`; the board exists, whether or not the `board map` is editable |
| `rename date` | a date of `history`; the board exists |
| `new day` | the board exists |

# Details

## start

On a `node` without a `live item`:

* The new `live item` goes straight to the top of the `bottom list`, never through `pending` or `backlog`. A previously `active` item gets a `record` as usual.
* `status` becomes `in progress` whatever it was before; the stop sign is removed.
* A `node` flagged urgent gets an urgent item, which also shows in `urgent`.
* Offered in the `node` context menu, and by shortcut and Tools submenu when no `work item` is selected. The toolbar `start` acts on a selected `work item` only.
* All of it is one undo step.

## start new

* The target is the selected `node`, or the `node` of the selected `live item`. It is called the parent below.
* Order: the `new day` reminder (if due) first, then the name dialog, see [gui.md](gui.md#dialogs).
* The new `subnode` is the last child of the parent, with the confirmed name (trimmed, single line, no length limit). A folded parent is unfolded. Duplicate names among siblings are allowed. The parent may be the map root.
* The new `subnode` then gets what `start` gives a `node` without a `live item`: `status` `in progress`, a `live item` at the top of the `bottom list`, `active`. A previously `active` item, which may be the parent's, gets a `record` and waits below, as with `start`; a `paused` one is treated as interrupted.
* The new `subnode` carries no urgent flag, whether or not the parent has one.
* The parent's `status`, urgent flag, place and `live item` are not changed. It gets no `record` unless it was `active`.
* Cancelling the name dialog changes nothing.
* Creating the `subnode` and starting it are one undo step.

## Recurring items

* `start` is not available for an item in `recurring`, from `recurring`, from its entry in the `bottom list`, the `node` context menu, the toolbar, shortcuts or the Tools entry. The way to work on it is `start new`. The rule is in `Commands`; the work logic itself still handles a started recurring item, which can exist on a board saved earlier and keeps `stop`, `pause`, `resume` and the other `actions` until `new day`.
* `start new` on a recurring item leaves it in `recurring` and changes nothing about it, as for any parent.
* `finish` and `mark irrelevant` are disabled for it, so it never becomes `DONE` or `irrelevant` through these.
* `stop` leaves it in `recurring` and in the `bottom list`; its `status` stays `in progress` until `new day`.
* `move` to `backlog` or `pending` takes it out of `recurring`; if it is in the `bottom list`, it stays there and is an ordinary item from then on. `move` from `execution` to `recurring` for an item already in `recurring` only takes it out of the `bottom list`, keeping its `status`. For any other item in the `bottom list` it puts the item into `recurring` and takes it out of the `bottom list`.
* `remove` takes the item off the board from every place at once. The `active` item must be stopped first.
* `create` with target `recurring`: `status` `TODO`; if a `live item` already exists, it is selected and nothing else changes.
* Urgent flag: see [urgent](#urgent).
* One undo step each, as for every `action`.

## create

* `status` becomes `TODO` whatever it was before, including `information`, `DONE`, `irrelevant`, `TBD` and `blocked`; the stop sign is removed.
* If a `live item` already exists, it is selected and nothing else changes.
* A `node` flagged urgent gets an urgent item.

## finish and mark irrelevant

| Item | Effect |
|---|---|
| non urgent, in `backlog`, `pending` or the `bottom list`, started or not | leaves at once; no `live item` remains |
| urgent | stays in `urgent` until `new day`; leaves `backlog`, `pending` or the `bottom list` at once |

* A `record` is always made, also if the item was not `active`.
* A `record` made for an item that was not `active` does not count for the proposed date.

## reopen

* Offered on the `node`, on a `DONE` `live item` and on a `record` of a `DONE` `node` in the `top list` or `history`.
* On a `record` it depends on the current `status` of the `node`, not on the `status` the `record` kept. It is not offered if the `node` is missing.
* The `records` stay unchanged.
* The result is a never started `TODO` item at the top of `pending`.

## urgent

* `mark urgent` on a `node` without a `live item` only sets the flag and color; nothing appears on the board.
* A `node` without a `status` keeps its look when flagged; the urgent color appears once it has a `status`.
* `unmark urgent` on a started item removes the flag only; the item stays where it is.
* `unmark urgent` on a finished item that shows only in `urgent` removes its `live item`. Its `records` stay.
* `unmark urgent` on a never started, unfinished item that shows only in `urgent` moves it to the top of `pending`.
* A flagged item in `recurring` stays there and also shows in `urgent`. This case never applies to it: it always has its place in `recurring`.
* The flag survives `remove` and `new day`.

## rename date

* Dialog: the same date control as `new day`, prefilled with the old date, OK and Cancel, see [gui.md](gui.md#dialogs).
* OK is enabled only for a valid new date: different from the old one, not after today (clock of the `assistant`), and not already a date in `history`. A short message names the reason while OK is disabled. Days are never merged.
* All `records` of the old date move to the new date in their order, unchanged. The old date disappears. The `top list`, `live items`, `node entries` and the time log are not changed.
* The expanded state of the date follows it. The year and month of the new date are expanded, the new date is selected and shown. A year or month left without dates disappears.
* Never triggers the `new day` reminder and does not update the last action date, like `goto`.
* One undo step, see [data-model.md](data-model.md#undo). Cancelling changes nothing.

## summary of work done

* Rules, content and dialog: [mission.md](mission.md#summary-of-work-done). The dialog is described in [gui.md](gui.md#dialogs).
* The target is the whole `top list`, or the whole date of `history`, whichever contains the `record` or date that was clicked.
* Grouping is by node ID, in the order of the first `record` of each `node`. The path is that of the last `record`; the time is the sum of the work times of the `records`, `0s` for those without.
* In the `top list` summary the `active` item's running session is added: computed when the dialog opens, pauses excluded, frozen while `paused`, marked ` (running)` or ` (paused)`. If the `node` of the `active` item has no `record` in the `top list`, its line comes last. If its `node` is missing (for example while cut), the title is the one last seen.
* An empty list can't be reached: there is no `record` or date to click.
* It changes nothing: no undo step, no `new day` reminder, no update of the last action date. Cancelling (`Close` or Esc) changes nothing.

## new day

* The proposed date is the calendar day with the largest `active`, not `paused`, time of the sessions behind the `top list`.
  The session of a still `active` item counts up to now. A session across midnight counts for each day with its share. On a tie the later day is proposed.
* After step 4, the finished `nodes` of the `top list` `records` are `completed` under the confirmed date, see [mission.md](mission.md#completed). All of it is the one undo step of `new day`.
* Items in `recurring` leave the `bottom list` at `new day`. Of these, every `in progress` item becomes `TODO`, `blocked` and `TBD` items keep their `status`, and all of them count as never started (so `unblock` gives `TODO`). Appearance follows the new `status`. This also applies to a recurring `in progress` item that was sent back from `execution` and is not in the `bottom list`. Part of the one undo step of `new day`.

### Reminder

On the first `action` of a calendar day later than the last action date, a dialog asks to run `new day` now.
Yes runs `new day`, then the `action` if still available. No runs the `action`. It is asked once per calendar day.
`goto` only navigates: it never triggers the reminder and does not update the last action date.

## complete and uncomplete

* Rules, location and dates: [mission.md](mission.md#completed). Offered in the `node` and `record` context menus and the Tools submenu; registered, so hotkeys can be assigned. No toolbar button.
* The `completed container` title carries the number of `completed nodes`, recounted by `complete`, `uncomplete` and `new day`, also converting a legacy container, see [mission.md](mission.md#completed); part of the same undo step.
* The `completed container` is given its less visible look whenever a `node` is completed into it, see [mission.md](mission.md#completed); part of the same undo step.
* `complete` runs the `new day` reminder first, then moves the `node`. `uncomplete` the same.
* `reopen`, `start`, `set TODO`, `set information` and `create` on a `completed node` and `start new` with a `completed node` as parent `uncomplete` it first, in the same undo step.

## bookmark and remove bookmark

* Rules: [mission.md](mission.md#bookmarks). Neither is a work or board change: no `status`, `live item`, `record`, time log or last action date is touched, and neither triggers the `new day` reminder, like `goto`.
* `bookmark` appends the `node` as the last `bookmark`; dropped on the pane it is inserted at the drop position. A `node` that already has one is not added again: the pane is expanded and its row is selected.
* `bookmark` and `remove bookmark` work the same on a `completed node`, a `node` inside a `completed container`, the map root, and a `node` with or without a `live item`; none of them `uncomplete`s or changes anything else.
* `remove bookmark` removes the drawn bookmark icon at once. The `node` and everything else stay.
* Reorder by drag and drop is one undo step. `bookmark` and `remove bookmark` are one undo step each, see [data-model.md](data-model.md#undo).
* A `bookmark` row is never started, finished, moved to the `board` phases or turned into a `work item`; the context menu offers only `goto` and `remove bookmark`.

## Deleting nodes

* Deleting a `node` that has a `live item`, or an ancestor of such a `node`, asks for confirmation first. A `bookmark` alone never asks: it goes with the `node`, in the same undo step.
* Cut never warns. If the `node` is not pasted back into the `board map`, its `live item` is dropped without a message.
* Deleting the `node` of the `active` item stops it first, so it gets a `record`.
* A confirmed deletion also removes the node entry. Undo restores the `node` and the board in one step.

## Closing and loading

* Closing the `board map` or freeplane pauses an `active`, not `paused` item **before** the save prompt, so the map counts as modified. The pause has the fixed reason `Closed`, no note. An already `paused` item is left as it is. Nothing is stopped by closing.
  If the user discards, the map stays as last saved.
  If the user cancels the save prompt, the item stays `paused`; it can be resumed or the pause undone.
  The pause stays open while freeplane is closed, so that time is pause time, not work time. After the next start the `paused` alert shows, as after a manual `pause`.
* Loading the map reapplies appearance without marking the map as modified. It only adds what is missing; icons added by hand are not removed and `nodes` without `status` are not touched.
