---
description: Data the ijm-daily-assistant stores in the map file and the rules it obeys.
last_updated: 2026-12-26 19:00:25
status: Q&A complete
---

> Derived from [mission.md](mission.md), which defines the terms used here. On conflict, `mission.md` wins; conflicts are never resolved silently.

# Storage

* All data is stored inside the `board map` file, as an extension of the root node. It is plain XML.
* All data is keyed by node ID. Nothing is stored on the individual `nodes` except their appearance.
* The data carries a format version.
* A save by a Freeplane without the `assistant` keeps it unchanged (see [tech-requirements.md](tech-requirements.md#compatibility)).
* Data that can't be read (another format version or damaged) is kept unchanged in the file and offers no `board`.

## XML layout, format version 1

On the root node: `<hook NAME="plugins/ijm_dailyassistant/Board">` with the single child `<ijm_daily_assistant_board format_version="1">`.
That child name must stay unique, because Freeplane's own readers would otherwise claim it.

| Where | Content |
|---|---|
| board attributes | `last_action_date`, `active` (node ID), `paused` |
| `node_entries` | `node_entry`: `node_id`, `status`, `status_before_block`, `urgent_since` |
| `backlog`, `pending`, `recurring`, `bottom_list`, `without_place` | `live_item` in order: `node_id`, `started`, `created_as_urgent` |
| `top_list`, `history/day[date]` | `record`: `node_id`, `title`, `status`, `urgent`, `background_color`, `text_color`, `without_session` (only if `true`), `session_start` and `work_seconds` (only when known), child `icon[name]` |
| `time_log` | `work` and `pause`: `node_id`, `start`, `end`; `pause` also `reason` (free text, or `Closed` for a pause made by closing the `board map` or freeplane; the label as chosen; older boards hold `LUNCH`, `CALL`, `INTERRUPTION`, `PRIVATE`, `OTHER`, read as they are), `note` |
| `completed_nodes` | `completed_node`: `node_id`, `original_parent_id` |
| `bookmarks` | `bookmark` in order: `node_id` |
| `view_state` | `collapsed_section`, `expanded_year`, `expanded_month`, `expanded_date`, each with `value` |

`completed_nodes` is optional and additive like `recurring`: absent in boards saved before it existed and then read as empty; the format version stays 1.

`bookmarks` is optional and additive in the same way: absent in boards saved before it existed and then read as empty; the format version stays 1. It is always written, also when empty; its absence marks a board saved before bookmarks, which is read with the `bookmarks` pane collapsed.

The `recurring` list is optional and additive: it is absent in boards saved before it existed and then read as empty. The format version stays 1. A started recurring item has one `live_item` in `recurring` and one in `bottom_list`, with the same `node_id`.

# Entities

## Board

| Content | Notes |
|---|---|
| format version | |
| node entries | by node ID |
| `live items` | |
| `top list` | `records`, oldest first |
| `history` | `records` grouped by date |
| completed nodes | node ID to original parent ID, see [mission.md](mission.md#completed) |
| `bookmarks` | node IDs in the user's order, see [Bookmark](#bookmark) |
| time log | |
| last action date | for the `new day` reminder |
| view state | see [View state](#view-state) |

## Node entry

Exists for every `node` that has a `status` or an urgent flag.

| Field | Notes |
|---|---|
| node ID | |
| `status` | optional: a `node` can be flagged urgent without having a `status` |
| urgent flag | set on `nodes` with or without a `work item`; only removed by `unmark urgent`; survives `remove` and `new day`; stored as the time of flagging, which orders the `urgent` subpane |
| status before block | present while `blocked`; determines the color kept under the stop sign |

## Live item

At most one per `node`.

| Field | Notes |
|---|---|
| node ID | title, color and icons are read from the `node` |
| places | position in `backlog`, `pending`, `recurring` or `bottom list`; urgent items also show in `urgent`; a started `recurring` item has two places, `recurring` and the `bottom list` |
| started | whether it was ever started, decides the result of `unblock`; cleared for items in `recurring` at `new day` |
| created as urgent | for `unmark urgent` on a never started item |
| active, paused | at most one item is `active`; `paused` applies only to it |

## Record

A frozen snapshot. Never changed after creation.

| Field | Notes |
|---|---|
| node ID | for `goto` and grouping |
| title | full `node` path without the map root |
| `status` | the state **after** the `action` that made the `record`, e.g. `finish` gives a `DONE` record |
| urgent flag | |
| icons | all of them: stop sign and hand-set `meeting`, `call`, `message`, `chore items` |
| color | background and text color, as it looked |
| session start, work time | for a `record` made when an `active` item stopped: the start of that work session and its length without pauses, as they were; absent on `records` made before they were stored |
| without session | made by `finish` or `mark irrelevant` on an item that was not `active`; no work session belongs to it |

A `record` belongs to the `top list` or to one `history` date. Its date is the one confirmed at `new day`, or the one set later by `rename date`; the time log keeps the real times and is not changed by it.

## Bookmark

At most one per `node`. Not part of any `node entry`: a `node` can have a `bookmark` without a `status`, a `live item` or a `record`.

| Field | Notes |
|---|---|
| node ID | title, colors and icons are read from the `node`; nothing else is stored |

Part of the undo snapshot, in its list order. A deleted `node` loses its `bookmark` with it; undo restores both. A cut `node` hides its `bookmark` like a `live item`, and entries of still missing `nodes` are dropped at the next load, as in [interface.md](interface.md#cut-and-paste).

## Completed node

| Field | Notes |
|---|---|
| node ID | the `completed node` |
| original parent ID | where `uncomplete` puts it back; removed with the entry when the `node` is deleted |

Part of the undo snapshot. The `status` and `node entry` of the `node` are not changed by `complete`.

## Time log

* One entry per work session (node ID, start, end) and per pause (node ID, start, end, reason text, optional free text). The reason is stored as text, not as a fixed set of values, so the configured list can change without touching recorded pauses.
* A running session or pause has no end yet.
* A session lasts from the moment the item becomes `active` until it stops being `active`. Its pauses lie within it.
* Never deleted. Displayed only as the session line of a `record` and of the `active` item (see [gui.md](gui.md#record-hint)); the running session and its pauses give the elapsed work time of the `active` item. There is no reporting yet.

## View state

* Collapsed state of sections and subpanes, expanded state of the `history` tree.
* Stored in the map. Changing it does not mark the map as modified; it is written with the next save.

# Rules

## Copy, move, delete

* A copied `node` gets no `status`, no urgent flag, no `work item`, no `records` and no `bookmark`. It keeps only the visual appearance.
* Cut and paste within the `board map` keeps all data linked.
* Moving a `node` to another map counts as deleting it.
* A deleted `node` loses its `live item` and its `bookmark`. Its `records` and time log entries stay, with `goto` disabled.

## Appearance

* The `assistant` sets background and text color as direct formatting on the `node`, overwriting manual colors.
* Manual changes of color or stop sign do not change the stored `status`. They stay until the next `action` on the `node` or the next time the map is loaded.
* Loading the map reapplies color and stop sign from the node entry. It only adds what is missing and does not mark the map as modified.
* The count in the `completed container` title is not stored by the `assistant`; it is the title text of the `node` and is recounted from the `nodes` under the container.
* The `completed container` gets font size 8, text color and edge color `#A4A4A4` as direct formatting, set when a `node` is completed into it; the `completed node` itself is not changed.
* Hand-set icons are never changed by the `assistant`.
* The bookmark icon on a `node` is a state icon drawn by the map view for every `node` ID in `bookmarks`. It is not stored on the `node` or in the map, and not part of the `highlight` set. It is never an icon of the `node`, so the `assistant` never adds or removes a hand-set icon for it.
* The `highlight` is not stored on the `node` or in the map. The set of highlighted `nodes` is derived from the `board`: the node IDs of all `live items` and of all `records` in the `top list` and `history`. It is rebuilt after every change of the `board` and on load, and undo and redo follow the `board` automatically.

## Summary of work done

* Nothing is stored. The text is computed from the `records` of the `top list` or of one date of `history` and, for the `top list`, from the running session in the time log, see [mission.md](mission.md#summary-of-work-done). It is not part of undo.

## Undo

* One undo step reverts the whole `action`: board data, `node` appearance and time log. For `start new` this includes the creation of the new `node`.
* The view state is not part of undo. For `rename date` the undo step reverts the dates of `history`.

# Open points

None.
