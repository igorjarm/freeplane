---
description: Integration points of the ijm-daily-assistant with Freeplane; there are no external integrations.
last_updated: 2026-12-08 20:58:12
status: Q&A complete
---

> Derived from [mission.md](mission.md), which defines the terms used here. On conflict, `mission.md` wins; conflicts are never resolved silently.

# Scope

* No external integrations and no placeholders for them. Jira logging is designed when its time comes, on top of the time log.
* No public API for scripts or other plugins.

# User-facing integration

* Panel left of the map, see [gui.md](gui.md#panel).
* Every `action` is a registered Freeplane action, so hotkeys can be assigned.
* A "Daily assistant" submenu under Tools: show board, add board, `new day`, work and board `actions`.
* A context menu on the date nodes of `history` with `rename date`; it is not a registered Freeplane action.
* Entries in the `node` context menu, including `start new`, which is offered in the context menus only, with no Tools entry.
* All texts are translation keys, see [tech-requirements.md](tech-requirements.md#language).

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
| new `subnode` of `start new` | Freeplane's own new-child creation, as last child; its undo is part of the same undo step as the `start` |

# Required core changes

Both are generic and carry no `assistant` concepts. Menu entries, toolbar icons and English texts are added to core resource files.

1. **Delete confirmation hook.** `onPreNodeDelete` can't cancel a deletion. `DeleteAction` asks the `NodeDeletionInterceptor` extension of the mode controller, which runs or drops the deletion. Cut uses another path and is not affected.
2. **Before-close hook.** An `active` item must be stopped before the save prompt on map close and application quit. The existing listeners (`IMapLifeCycleListener.onRemove`, `ApplicationLifecycleListener.onApplicationStopped`) run too late. `MMapViewController.saveModifiedIfNotCancelled` calls the `MapClosingListener` extension of the controller.

Deletions not made through `DeleteAction` (for example by scripts) remove the `live item` without a warning.

# Cut and paste

Data of a cut `node` is hidden, not deleted, so a later paste restores it. Deleting removes the `live item` at once.
Entries of still missing `nodes` are dropped when the map is next loaded, unless the map has locked encrypted `nodes`, which would look missing.
