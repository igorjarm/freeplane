---
description: Every user action of the ijm-daily-assistant with its trigger, availability and effect.
last_updated: 2026-11-27 11:51:44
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
| drag and drop | `move`, `create` | dragged item or map `node`, see [gui.md](gui.md#drag-and-drop) |
| toolbar | see [gui.md](gui.md#toolbar) | |
| Tools submenu | add board, `new day`, work and board actions | same as shortcuts |
| shortcut | `start` | selected `work item` or `node` |
| shortcut | `stop`, `pause`, `resume`, `finish`, `goto` | the selection if it is a `work item`, otherwise the `active` item |

`records` offer `goto` only.

# Availability

| Action | Available when |
|---|---|
| `start` | `live item`, not `active`, not `blocked`, `TBD`, `DONE` or `irrelevant` |
| `pause` | the `active` item, not `paused` |
| `resume` | the `active` item, `paused` |
| `stop` | the `active` item, `paused` or not |
| `block` | `live item`, not `blocked`, `DONE` or `irrelevant` |
| `unblock` | `blocked` |
| `finish` | `live item`, not `DONE` or `irrelevant` |
| `reopen` | `DONE` `node`, with or without a `live item` |
| `undetermine` | `live item`, not `TBD`, `DONE` or `irrelevant` |
| `set TODO` | `TBD` or `irrelevant` |
| `mark irrelevant` | `live item`, not `DONE` or `irrelevant` |
| `set information` | `node` without a `live item` |
| `create` | any `node` |
| `move` | `live item` in `backlog` or `pending`, or unfinished and not `active` in `execution`; never while flagged urgent |
| `mark urgent` / `unmark urgent` | any `node` or `live item` without / with the flag |
| `remove` | `live item`, not `active` |
| `goto` | `work item` whose `node` exists |
| `new day` | the board exists |

# Details

## create

* `status` becomes `TODO` whatever it was before, including `information`, `DONE`, `irrelevant`, `TBD` and `blocked`; the stop sign is removed.
* If a `live item` already exists, it is selected and nothing else changes.
* A `node` flagged urgent gets an urgent item.

## finish and mark irrelevant

| Item | Effect |
|---|---|
| started, non urgent | leaves the `bottom list` at once; no `live item` remains |
| never started, in `backlog` or `pending` | stays in place, shown as `DONE` or `irrelevant`, removed at `new day` |
| urgent | stays in `urgent` until `new day`; if started, it leaves the `bottom list` at once |

A `record` is made only if the item was `active`.

## reopen

* Offered on the `node` and on a `DONE` `live item`, never on a `record`.
* The result is a never started `TODO` item at the top of `pending`.

## urgent

* `mark urgent` on a `node` without a `live item` only sets the flag and color; nothing appears on the board.
* `unmark urgent` on a started item removes the flag only; the item stays where it is.
* The flag survives `remove` and `new day`.

## new day

* The proposed date is the calendar day with the largest `active`, not `paused`, time of the sessions behind the `top list`.

### Reminder

On the first `action` of a calendar day later than the last action date, a dialog asks to run `new day` now.
Yes runs `new day`, then the `action` if still available. No runs the `action`. It is asked once per calendar day.

## Deleting nodes

* Deleting a `node` that has a `live item`, or an ancestor of such a `node`, asks for confirmation first.
* Cut never warns. If the `node` is not pasted back into the `board map`, its `live item` is dropped without a message.

## Closing and loading

* Closing the `board map` or freeplane stops an `active`, not `paused` item **before** the save prompt, so the map counts as modified.
  If the user discards, the map stays as last saved.
* Loading the map reapplies appearance without marking the map as modified. It only adds what is missing; icons added by hand are not removed and `nodes` without `status` are not touched.
