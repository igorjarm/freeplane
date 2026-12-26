---
description: Integration points of the ijm-daily-assistant with Freeplane; there are no external integrations.
last_updated: 2026-12-26 19:00:25
status: Q&A complete
---

> Derived from [mission.md](mission.md), which defines the terms used here. On conflict, `mission.md` wins; conflicts are never resolved silently.

# Scope

* No external integrations and no placeholders for them. Jira logging is designed when its time comes, on top of the time log.
* No public API for scripts or other plugins.

# User-facing integration

* Panel left of the map, see [gui.md](gui.md#panel).
* Every `action` is a registered Freeplane action, so hotkeys can be assigned.
* A "Daily assistant" submenu under Tools: show board, add board, `new day`, work and board `actions` including `bookmark` and `remove bookmark`, and the checkbox "Show highlights", see [gui.md](gui.md#highlight).
* A context menu on the date nodes of `history` with `rename date`; it is not a registered Freeplane action.
* Entries in the `node` context menu, including `start new`, which is offered in the context menus only, with no Tools entry.
* All texts are translation keys, see [tech-requirements.md](tech-requirements.md#language).

# Configuration

| File | Content |
|---|---|
| `<freeplane user directory>/ijm-dailyassistant/pause-reasons.txt` | the reasons offered by `pause`, see [mission.md](mission.md#pause-reasons) |

* Example on Linux with Freeplane 1.12.x: `/home/igor/.config/freeplane/1.12.x/ijm-dailyassistant/pause-reasons.txt`. The version directory depends on the Freeplane installation, so each installation has its own copy.
* Plain text, one reason per line, in dialog order. Blank lines are ignored; a line starting with `#` is a comment. Reasons are shown as typed, they are not translation keys.
* Created with the default reasons when missing; read each time the `pause` dialog opens.
* An empty or unreadable file falls back to the built-in defaults and logs a warning.

# Freeplane integration points

| Need | Freeplane mechanism |
|---|---|
| panel | `addToolBar` with `ViewController.LEFT`, in a `CollapseableBoxBuilder` box |
| show and hide the panel | `ToggleToolbarAction` |
| load and store board data | map reader and writer extension on the root node, registered for the mind map mode; a map extension, so it is not copied with the root node |
| follow rename, move, icon and color changes | `INodeChangeListener`, `IMapChangeListener` |
| node deletion | `IMapChangeListener.onPreNodeDelete` / `onNodeDeleted` |
| map opened and removed | `IMapLifeCycleListener` |
| current map | map selection listener |
| undo | the mode controller's undoable actors |
| `highlight` | the `NodeOutlines` extension of the mode controller, see [Required core changes](#required-core-changes); the plugin keeps the set of highlighted node IDs, derived from the `board` and rebuilt after every `board` change and on load; not stored in the map |
| bookmark icon on the `node` | Freeplane's `IStateIconProvider`, registered on the mode controller's `IconController` like the built-in bookmarks do, but driven by the `assistant`'s own `bookmarks` list and its own icon, never by Freeplane's `MapBookmarks`; nothing is stored on the `node`. The `assistant` neither reads nor changes Freeplane's built-in bookmarks |
| copy of the summary | the system clipboard through the AWT toolkit, as plain text, from the `Copy` button of a dialog; nothing is read from the clipboard |
| new `subnode` of `start new` | Freeplane's own new-child creation, as last child; its undo is part of the same undo step as the `start` |

# Required core changes

The three are generic and carry no `assistant` concepts. Menu entries, toolbar icons and English texts are added to core resource files.

1. **Delete confirmation hook.** `onPreNodeDelete` can't cancel a deletion. `DeleteAction` asks the `NodeDeletionInterceptor` extension of the mode controller, which runs or drops the deletion. Cut uses another path and is not affected.
2. **Before-close hook.** An `active` item must be paused before the save prompt on map close and application quit. The existing listeners (`IMapLifeCycleListener.onRemove`, `ApplicationLifecycleListener.onApplicationStopped`) run too late. `MMapViewController.saveModifiedIfNotCancelled` calls the `MapClosingListener` extension of the controller.
3. **Node outline hook.** The map view paints no per-node mark of its own beyond the selection frame. `MapView` asks the `NodeOutlines` extension of the mode controller, for each `node` view it paints inside the clip, whether the `node` has an outline: a color and a width at 100% zoom, or none. It draws the outline around the content of the `node` in the same pass as the selection frame, just before it, on screen only (not when exporting or printing), and not for a `node` drawn as a plain filled rectangle. The lookup is cheap, so its cost grows with the visible part of the map only. The core has no change notification: when the outlines change, the `assistant` repaints all map views, which covers the margin outside the `node` bounds where the outline lies. The `assistant` provides the extension; it holds no `assistant` concepts, only node IDs, colors and widths.

Deletions not made through `DeleteAction` (for example by scripts) remove the `live item` without a warning.

# Cut and paste

Data of a cut `node` is hidden, not deleted, so a later paste restores it. Deleting removes the `live item` at once.
Entries of still missing `nodes` are dropped when the map is next loaded, unless the map has locked encrypted `nodes`, which would look missing.
