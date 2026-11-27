---
description: Screen layout, components and interaction of the ijm-daily-assistant tab.
last_updated: 2026-11-27 14:22:25
status: Q&A complete
---

> Derived from [mission.md](mission.md), which defines the terms used here. On conflict, `mission.md` wins; conflicts are never resolved silently.
> Mocks are in [gui/](gui/). Where text and mock disagree, the text wins.

# Tab

A tab in Freeplane's side panel, standard Freeplane look. Top to bottom:

1. toolbar
2. `history`, `urgent` and `work` subpanes, vertically resizable, see [mission.md](mission.md#gui-layout)
3. status bar, empty, reserved

Dragging the dividers between the subpanes changes their heights. The heights are kept in Freeplane's settings, the same for every map.
A click on a title bar collapses or expands a subpane or section. The `history` subpane starts expanded.
A `live item` whose `node` is not in the map, for example while cut, is not shown.

## Toolbar

A small icon toolbar like the one in the notes panel, with tooltips:

| Button | Acts on |
|---|---|
| `pause` / `resume` (one toggle) | `active` item |
| `stop` | `active` item |
| `finish`, `goto` | selection, otherwise `active` item |
| `new day` | board |
| `create` in `backlog`, `pending`, `urgent` | selected map `node` |

Buttons are disabled when the `action` is unavailable, see [actions.md](actions.md#availability). There is no `start` button.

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
* The `active` item has a red border.
* Click selects. Double click is `goto`. Nothing is started by clicking.
* Right click opens the context menu with the available `actions`.

## Top list

Framed. `records` keep their colors; a transparent grey overlay over them gives the grayed out look.

## Urgent subpane

Ordered by the time of flagging, newest at the bottom. Not reorderable.

## History

Read-only tree as in [mission.md](mission.md#history). Its `records` offer selection and `goto` only, without the grey overlay.

A year or month that `new day` adds to `history` appears expanded; its dates are collapsed.
The tree scrolls to the bottom when a board is opened and when `history` changes.

# Drag and drop

| Drag | Drop on | Effect |
|---|---|---|
| item in `backlog`, `pending` | `backlog`, `pending` | `move` or reorder |
| unfinished, not `active` item in `execution` | `backlog`, `pending` | `move` |
| map `node` | `backlog`, `pending` | `create` at the drop position; the `node` does not move |
| map `node` | `urgent` | `create` with target `urgent` |

* If the dragged `node` already has a `live item`, it is selected and nothing changes.
* All other drops are rejected. Dragging never starts an item.

# Dialogs

| Dialog | Content |
|---|---|
| `pause` | reason (lunch, call, interruption, private, other), optional text; last reason preselected; Enter confirms; Cancel leaves the item not paused |
| `new day` | proposed date, editable; confirm or cancel |
| `new day` reminder | "Run new day now?" yes / no |
| delete `node` with `live item` | warning; confirm or cancel |

# Alerts

Conditions, titles and colors are in [mission.md](mission.md#alerts).

* Toggles every 1 s: background between alert color and normal, title between the plain subpane name and the alert title.
* A collapsed subpane flashes its title bar.
* Flashing never steals focus or changes selection or scroll position.
