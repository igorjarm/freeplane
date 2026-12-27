---
description: Screen layout, components and interaction of the ijm-daily-assistant panel.
last_updated: 2026-12-27 16:14:19
status: Q&A complete
---

> Derived from [mission.md](mission.md), which defines the terms used here. On conflict, `mission.md` wins; conflicts are never resolved silently.
> Mocks are in [gui/](gui/). Where text and mock disagree, the text wins.

# Panel

A panel of its own left of the map, standard Freeplane look. From left to right: icon toolbar, `board`, outline, map.

* The handle on its right edge resizes it by dragging and collapses or expands it by clicking.
* `Tools > Daily assistant > Show board` does the same and can get a keyboard shortcut.
* Visibility and width are kept in Freeplane's settings, visibility separately for full screen. On first start it is open.

Content, top to bottom:

1. toolbar
2. `history`, `bookmarks`, `recurring`, `urgent` and `work` subpanes, in this order, vertically resizable, see [mission.md](mission.md#gui-layout)
3. status bar, empty, reserved

Dragging the dividers between the subpanes changes their heights. The heights are kept in Freeplane's settings, the same for every map.
The title bar of the `work` subpane reads `Work - <title of the active item>`, text only, and `Work` while nothing is `active` or the `active` item's `node` is not in the map. Only the item title is shortened, by the same method as on the rows. The tooltip of the title bar shows the full path.
A click on a title bar collapses or expands a subpane or section. The `history` subpane starts expanded, the `bookmarks` subpane starts collapsed.
A `live item` whose `node` is not in the map, for example while cut, is not shown.

## Toolbar

A small icon toolbar like the one in the notes panel, with tooltips:

| Button | Acts on |
|---|---|
| `start` | selection |
| `pause` / `resume` (one toggle) | `active` item |
| `stop` | `active` item |
| `finish`, `goto` | selection, otherwise `active` item |
| `new day` | board |
| `create` in `backlog`, `pending`, `urgent` | selected map `node` |

There is no toolbar button for `create` in `recurring`; use the `node` context menu or drag and drop.

Buttons are disabled when the `action` is unavailable, see [actions.md](actions.md#availability).

## Empty states

| Situation | Content |
|---|---|
| no `board map` is open, current map has no board | short explanation and an "Add board" button for the current map |
| no map is open | short explanation only |

If the board of the current map can't be read, a short explanation says so, without the button.

No alerts in any of these cases.

# Work items

* One row per item: title, hand-set icons, stop sign, colors of the `node`.
* Title is the `node` path without the map root, shortened from the left; tooltip shows the full path.
* Rows use the tree font of the look and feel, as the `history` year, month and date labels do, also for `history` `records`. No font style is forced. Title bars are bold.
* The `active` item has a red border; its font does not differ.
* Click selects. Double click is `goto`. Nothing is started by clicking.
* Right click selects the item and opens the context menu with the available `actions`, including `start new` on `live items`. `create` is left out of it.
* At most one item is selected. A click in the map clears the selection, and a selection counts only while the panel is visible.
* A selected item that moves to another place stays selected.
* When `create` finds an existing item, its section is expanded, and the item is scrolled to and selected.

## Record hint

The tooltip of a `record` in the `top list` and in `history` shows the full path, then one more line for the work session of that `record`. The `active` `live item` gets the same line for its running session, see below:

* `<start> : <work time>`, for example `09:32 : 1d 23h 59m 59s`.
* `<start>` is `HH:mm` in the system time zone. `yyyy-MM-dd HH:mm` when the date of the start differs from the date the `record` is filed under: its date in `history`, today in the `top list` and for the `active` item.
* `<work time>` is the length of the session without its pauses. Largest nonzero unit first, every smaller unit shown even when zero, seconds always: `5m 3s`, `2h 0m 4s`, `0s`.
* A `record` without a work session (made by `finish` or `mark irrelevant` on an item that was not `active`) shows the line "no work session".
* `records` made before the session was stored show the path only.
* The `active` item shows the line on every row it has (`bottom list`, and `urgent` or `recurring` where it also shows). `<start>` is the start of its running session, `<work time>` the time worked in it so far without pauses, computed when the tooltip opens and not updated while it stays visible. While `paused` the work time is frozen at the start of the pause and shows no marker. The line never reads "no work session"; the `active` item has no `record` yet.
* All other `live items` keep the path-only tooltip.

## Top list

The context menu of a `record` offers `summary of work done` for the whole `top list`, see [mission.md](mission.md#summary-of-work-done).

Framed. `records` keep their colors; a transparent grey overlay over them gives the grayed out look.

* As high as its `records`, at most 5 of them, then it has a vertical scrollbar inside the frame. Titles are shortened to the width left beside it. The `bottom list` is not limited.
* Scrolled to the bottom when a board is opened and when a `record` is added. Otherwise the scroll position is kept.
* The mouse wheel scrolls the `work` subpane once the `top list` can't scroll further in that direction.

## Bookmarks subpane

Titled `Bookmarks`, between `history` and `recurring`; collapsible by its title bar, collapsed on first opening. Rules are in [mission.md](mission.md#bookmarks); this is how it looks and behaves.

* Rows: one per `bookmark`, user ordered, reorderable by drag and drop. A row has the path title and the colors and hand-set icons of its `node`, like a `record`, without the grey overlay, and no bookmark icon of its own. Title shortened from the left, tooltip with the full path, path only, no extra line.
* A row follows its `node` live: rename, move, color and icon changes show at once.
* Click selects. Double click is `goto`. Right click selects the row and opens a context menu with `goto` and `remove bookmark`. At most one item is selected in the whole panel, as for other rows.
* A `bookmark` whose `node` is not in the map, for example while cut, is not shown.
* An empty pane shows no placeholder text.
* No alert belongs to it: it never flashes and its title never changes. No toolbar button.
* The bookmark icon on the map `node` is a state icon drawn by the map view, see [interface.md](interface.md#freeplane-integration-points).
* When `bookmark` finds an existing `bookmark`, the pane is expanded, and the row is scrolled to and selected.
* Its height is kept like that of the other subpanes. The saved heights of the four earlier subpanes no longer match five, so the default heights apply once after the update.

## Urgent subpane

Ordered by the time of flagging, newest at the bottom. Not reorderable.

## Recurring subpane

Titled `Recurring`, between `bookmarks` and `urgent`; collapsible by its title bar, expanded on first opening. Rows as in [Work items](#work-items), ordered by the user, reorderable by drag and drop. A started item shows here exactly as before, with the usual `active` red border when it is `active`; it also shows in the `bottom list`. The subpane never flashes: no alert belongs to it. Its height is kept like that of the other subpanes.

## History

Read-only tree as in [mission.md](mission.md#history). Its `records` offer selection, `goto`, `reopen` and `summary of work done`, without the grey overlay. A date node offers `rename date` and `summary of work done` in its context menu; year and month nodes offer nothing.

A year or month that `new day` adds to `history` appears expanded; its dates are collapsed.
The tree scrolls to the bottom when a board is opened and when `history` changes.

# Drag and drop

| Drag | Drop on | Effect |
|---|---|---|
| item in `backlog`, `pending`, `recurring` | `backlog`, `pending`, `recurring` | `move` or reorder, also across subpanes |
| unfinished, not `active` item in `execution` | `backlog`, `pending`, `recurring` | `move`; for an item already in `recurring` onto `recurring` it only takes it out of the `bottom list` |
| map `node` | `backlog`, `pending`, `recurring` | `create` at the drop position; the `node` does not move |
| map `node` | `urgent` | `create` with target `urgent` |
| map `node` | `bookmarks` | `bookmark` at the drop position; the `node` does not move |
| `bookmark` row | `bookmarks` | reorder |

* If the dragged `node` already has a `live item`, it is selected and nothing changes. If it already has a `bookmark`, the row is selected and nothing changes.
* A `bookmark` row dragged onto `backlog`, `pending`, `recurring`, `urgent` or `execution` is rejected, and so is a `work item` or `record` dragged onto `bookmarks`.
* A drop on the title bar of a section or of the `recurring` or `bookmarks` subpane adds the item at the end, also when it is collapsed. A collapsed section or subpane stays collapsed.
* Dragging an item from `recurring` onto `execution` or the `bottom list` is rejected: dragging never starts an item.
* A line shows where the item will be inserted.
* All other drops are rejected. Dragging never starts an item.

# Dialogs

| Dialog | Content |
|---|---|
| `pause` | reason from a single drop-down, filled from the configured list, see [mission.md](mission.md#pause-reasons); optional text; the last reason used is preselected, the first of the list when there is none or it is no longer in the list; Enter confirms; Cancel leaves the item not paused |
| `new day` | proposed date, editable; confirm or cancel |
| `summary of work done` | title `Summary of work done - Today` for the `top list`, `Summary of work done - <date>` for a date of `history`; an editable multi-line text area with the lines, a fixed width and a height of about 10 lines that scrolls; buttons `Copy` and `Close`; Enter copies and closes, Esc closes; the text area is focused with nothing selected |
| `rename date` | the same date control as `new day`, prefilled with the old date; OK and Cancel; OK is disabled, with a short message, while the date is unchanged, in the future or already in `history` |
| `new day` reminder | "Run new day now?" yes / no |
| `start new` | shows the path of the parent `node` ("New subnode of: <path>"); empty single-line input field, focused; buttons OK and Cancel; OK is disabled while the field is empty or blank; Enter confirms (when OK is enabled), Esc or Cancel aborts |
| delete `node` with `live item` | warning; confirm or cancel |

# Highlight

Rules are in [mission.md](mission.md#highlight); this is how they look and behave.

* Drawn by the map view around the content of the `node`, never part of the `node`: its size, colors, font and icons stay as they are, and the map layout does not change.
* A black band, 2 px thick at 100% zoom, scaled with the zoom of the map, never thinner than 1 px. It lies directly against the content of the `node`, with no margin, so the red selection frame, which keeps its own distance, is drawn outside it when the `node` is selected.
* The shape is a plain rectangle, without rounded corners, around the content of the `node`.
* Not drawn for a `node` that is so small that the map view draws it as a plain filled rectangle (zoomed far out).
* A band may overlap neighbouring `nodes` and their bands; it never hides the text or icons of a `node`, because it lies outside the content of its own `node` and is drawn below the red selection frame.
* On screen only. Not drawn when the map is exported or printed.
* `Tools > Daily assistant > Show highlights` is a checkbox, on by default, remembered across restarts. Unchecking it hides every `highlight` at once; checking it shows them again.
* A `bookmark` adds no `highlight`; the bookmark icon and the `highlight` are independent.
* It appears and disappears at once when the `board` changes: `create`, `remove`, `finish`, `new day`, `start new`, `complete`, `uncomplete`, undo and redo, deleting a `node`, loading the map.

# Alerts

Conditions, titles and colors are in [mission.md](mission.md#alerts).

* Toggles every 1 s: background between alert color and normal, title between the normal title and the alert title. The alert title does not name the `active` item, so the `paused` alert alternates `Work - <title>` and `Work - PAUSED, RESUME WORK`.
* The title bar of the subpane flashes its background and title text, whether the subpane is collapsed or expanded.
* Flashing never steals focus or changes selection or scroll position.
* An expanded subpane flashes its content background as well.
* The colors are `#ff00ff` for magenta and `#6d9eeb` for blue.
