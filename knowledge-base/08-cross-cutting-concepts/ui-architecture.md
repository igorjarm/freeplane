---
description: Swing-based MVC/MVP architecture for Freeplane's UI, plus the main-window composition tree (docking, toolbars, side panels) and how views are registered/toggled
last_updated: 2026-11-28 13:53:03
---

# UI Architecture

**Status:** 🟡 Draft — main window composition verified against current code (2026-06-12); MVC/MVP and NodeView sections still TODO

## Main Window Composition Tree

The main application window is built as a fixed nesting of containers, assembled in
`ApplicationViewController` (`freeplane/src/main/java/org/freeplane/main/application/ApplicationViewController.java`).
Per frame, the structure (outermost → innermost) is:

```
JFrame
└─ AuxiliarySplitPanes.getRootPane()          (AuxiliarySplitPanes.java, numLevels=2 by default)
   └─ Level 1 AuxillaryEditorSplitPane         (outer split: "outline" docked here, left by default)
      └─ Level 0 AuxillaryEditorSplitPane      (inner split: "notes" docked here, bottom by default)
         └─ BookmarkToolbarPane                (per-frame root content container)
            ├─ rootWindow (CENTER)             = MapViewDockingWindows.getRootWindow() — InfoNode RootWindow
            │    └─ per-tab: MapViewPane       (wraps the real MapView + map-overview overlay)
            └─ BookmarkToolbar (SOUTH)         present for mind-map editor tabs; shown per property
```

Key points:
- **`AuxiliarySplitPanes`** (`AuxiliarySplitPanes.java`, added 2025-08-23) is a generic N-level nested
  split-pane manager. Level 0 is hardcoded for the **Notes** panel (`MNoteController` calls
  `insertComponentIntoSplitPane(notePanel)`, and `ApplicationViewController` adds level 0 and the mode
  name); level 1 is hardcoded for the **Outline** panel (`MapAwareOutlinePane`, auto-created in the
  constructor when `numLevels >= 2`, lines 71-76).
  A level's visibility can be bound to a property via `bindAuxiliaryVisibilityToProperty(...)`. Only
  level 1 (Outline, `outlineVisible`) uses it; `note_location` sets the side of the Notes panel, not its
  visibility.
- **`BookmarkToolbarPane`** (`view/swing/map/overview/BookmarkToolbarPane.java`) is a thin
  `BorderLayout` wrapper: the docking `rootWindow` in CENTER, and a `BookmarkToolbar` in SOUTH that's
  added or removed depending on whether the active tab is a mind-map editor, and shown or hidden by the
  `bookmarksToolbarVisible` property. It's structurally load-bearing (holds the docking root) but the toolbar
  it contains is a separable sub-feature.
- **`MapViewDockingWindows`** (`main/application/MapViewDockingWindows.java`) wraps the InfoNode
  Docking Windows library (`idw-gpl`, `net.infonode.docking.RootWindow`) — this is what gives Freeplane its
  tabbed/splittable/floatable map windows.
- **`MapViewPane`** (`view/swing/map/overview/MapViewPane.java`) is the per-tab container docked
  inside the RootWindow. It holds the actual `MapView` (in a `JScrollPane`, CENTER) plus the
  **map-overview thumbnail** as an overlay child (`mapOverviewPanel`/`MapOverviewImage`, toggled via
  `mapOverviewVisible`). `MapViewDockingWindows` does `instanceof MapViewPane` checks, so this class
  itself can't be removed, but the overview overlay inside it is a separable sub-feature.

## Toolbar & Side-Panel Registration

Standard toolbars/panels for mind-map mode are registered in one place:
`MModeControllerFactory.createStandardControllers()` / `createAddIns()`
(`main/mindmapmode/MModeControllerFactory.java:265-359` and `:172-217`), via
`userInputListenerFactory.addToolBar(id, side, component)`:

| ID | Side | Component | Visibility property |
|---|---|---|---|
| `/main_toolbar` | TOP | `FreeplaneToolBar` | `toolbarVisible` |
| `/fbuttons` | TOP | `FButtonBar` (also wired into global `IKeyStrokeProcessor` for F-key bindings) | `fbarVisible` |
| `/filter_toolbar` | `FilterController.TOOLBAR_SIDE` | `FilterController.getFilterToolbar()` | `filter_toolbar_visible` (action `ShowFilterToolbarAction`) |
| `/status` | BOTTOM | `FrameController.getStatusBar()` (statusPanel) | `statusVisible` |
| `/format` | RIGHT | `JTabbedPane` in a `CollapseableBoxBuilder` box — tabs: **Format Panel** (`StyleEditorPanel`) and **Attributes and Tags** (`AttributePanelManager` + `TagPanelManager`, combined in `createAttributesPanel()`). Further tabs are added to the same pane, see below | `styleScrollPaneVisible` |
| `/icon_toolbar` | LEFT | `MIconController.getIconToolBarScrollPane()` | `leftToolbarVisible` (`CollapseableBoxBuilder` box, toggled via `ToggleLeftToolbarAction`) |

The `/format` tabbed pane is the shared `UITools.getFreeplaneTabbedPanel()`. Besides the two tabs
above, tabs are added by `PresentationController.install()` (presentation), `ReminderHook`
(calendar) and `freeplane_plugin_ai` (AI chat).

### Side areas

- `addToolBar` accepts any `JComponent`, not only toolbars (`/format` is a tabbed pane in a box).
- `FrameController` keeps one container per side and puts them around the content pane
  (`FrameController.java:219-222,252-255`): LEFT is a horizontal box, RIGHT and BOTTOM are vertical
  boxes, TOP is a `HorizontalToolbarPanel`. LEFT and RIGHT are outside the split panes that hold the
  outline and notes.
- Components are placed when `FrameController.selectMode()` (`FrameController.java:409`) runs, per side
  in registration order. It also reapplies the visibility of components that have a
  `UIComponentVisibilityDispatcher`.
- `CollapseableBoxBuilder(propertyName).createBox(component, direction)` wraps a component in a
  resizable, collapsible box. Visibility is stored in `propertyName` (`propertyName.fullscreen` in full
  screen, visible if unset), the size in `propertyName.size`. Core exports its package
  (`org.freeplane.core.ui.components.resizer`), so plugins can use it.

The **Status Bar** (`FrameController.java:162,192-196,245-247`) is a shared registry — many unrelated
features call `addStatusInfo()` / `addStatusComponent()` to inject their own widgets (update-check,
error-log button, zoom indicator, etc.), so it can't be removed without auditing all such callers.

## Visibility Toggle Pattern

Two main mechanisms toggle these views, both backed by boolean properties in `ResourceController`:
- **`UIComponentVisibilityDispatcher.install(component, propertyKey)`** — generic property↔visibility
  binding (used for main toolbar, filter toolbar, FBar, status bar).
- **Dedicated toggle Actions** (`ToggleToolbarAction`, `ToggleFBarAction`, `ToggleLeftToolbarAction`,
  `ToggleOutlineAction`, `ToggleMapOverviewAction`, `ToggleBookmarksToolbarAction`,
  `ShowFilterToolbarAction`, `ShowFormatPanel`, `ShowHideNoteAction`, `ToggleStatusAction`,
  `ToggleScrollbarsAction`, `ToggleMenubarAction`, `ToggleFullScreenAction`) — listed in the right-click
  `map_popup` menu and, except `ShowHideNoteAction` and `ToggleFullScreenAction`, in the
  `View > Controls` submenu in `freeplane/src/external/resources/xml/mindmapmodemenu.xml` (~lines 326-340, 733-745).

Note: a visibility toggle existing for a view does **not** mean the underlying feature/data model is
optional — e.g. Filter, Icons/Tags, Attributes, and Notes panels can be hidden, but `FilterController`,
`IconController`/`MIconController`, attribute storage, and `NoteController` remain core, since they're
part of the `.mm` data model and used by export/scripting regardless of panel visibility.

## Plugin UI Extension Points

Plugins (separate Gradle subprojects / OSGi bundles under `freeplane_plugin_*`) extend the UI without
core changes:
- `freeplane_plugin_codeexplorer` — registers a whole alternate `ModeController` (own mode, own UI).
- `freeplane_plugin_openmaps`, `freeplane_plugin_script` — add dialogs/viewers (`OpenMapsDialog`,
  Script Editor) plus menu entries gated by `plugin="org.freeplane.plugin.xxx"` attributes in the
  menu XML (shown only if the bundle is present).
- `freeplane_plugin_ai` — adds a persistent AI chat tab to the shared side panel.
- `freeplane_plugin_ijm_dailyassistant` — adds its own collapsible panel on the LEFT side (with its own
  toolbar inside the panel, visibility property `ijmDailyAssistantVisible`), plus main-menu and node-popup submenus gated by
  `plugin="org.freeplane.plugin.ijm_dailyassistant"`. The panel is skipped in headless mode.
- `freeplane_plugin_latex`, `_formula`, `_markdown`, `_svg`, `_jsyntaxpane` — inline node-content
  rendering hooks, no persistent panels.

## MVC/MVP Pattern

TODO: how Model (MapModel/NodeModel), View (MapView/NodeView), and Controller layers interact.

## MapView & NodeView Hierarchy

TODO: Swing component tree, custom rendering, layout.

## Modes (Browse/Edit)

TODO: mode-specific controllers and how they alter UI behavior.
