---
description: OSGi bundle lifecycle, activators, and extension point architecture in Freeplane
last_updated: 2026-11-28 13:53:07
---

# OSGi Plugin Architecture

**Status:** 🟡 Draft — extension registration, core hooks and one worked example verified; framework lifecycle still TODO

## Bundle Lifecycle

TODO: Knopflerfish framework, `Bundle-Activator`, start/stop lifecycle.

## Extension Points

A plugin registers an `IModeControllerExtensionProvider` OSGi service, with a `mode` property naming
the mode it applies to. Its `installExtension(modeController, options)` wires the plugin into that mode.

### Single-instance core hooks

| Interface | Registered on | Called from | Purpose |
|---|---|---|---|
| `NodeDeletionInterceptor` | `ModeController` | `freeplane/src/main/java/org/freeplane/features/map/mindmapmode/DeleteAction.java:66` | Wraps a deletion made through `DeleteAction`; the interceptor decides whether to run it |
| `MapClosingListener` | `Controller` | `freeplane/src/main/java/org/freeplane/view/swing/map/mindmapmode/MMapViewController.java:202` | Notified at the start of `saveModifiedIfNotCancelled`, before the save prompt |

Each holds one implementation only: `ExtensionContainer.addExtension` throws if a different instance is
already registered for the class. `freeplane_plugin_ijm_dailyassistant` currently occupies both.

TODO: other extension points.

## Bundle Dependencies

TODO: `Require-Bundle: org.freeplane.core`, `Bundle-ClassPath` externalization (per root CLAUDE.md).

## Example: Adding a New Plugin

`freeplane_plugin_ijm_dailyassistant`:

1. Add the module to `settings.gradle`.
2. `freeplane_plugin_ijm_dailyassistant/build.gradle` declares `implementation project(':freeplane')`.
3. The root `build.gradle` derives the plugin id from the project name
   (`org.freeplane.plugin.ijm_dailyassistant`) and copies output to `BIN/plugins/{plugin.id}/`.
4. The default activator is `{plugin.id}.Activator`. This plugin's package is `...plugin.ijm.dailyassistant`,
   so it overrides `ext.bundleActivator`.
5. `freeplane_plugin_ijm_dailyassistant/src/main/java/org/freeplane/plugin/ijm/dailyassistant/Activator.java` registers the provider for
   mind-map mode, which registers map persistence and installs actions, listeners and the board panel.
6. Menu entries go in `mindmapmodemenu.xml` with a `plugin=` attribute; English texts go in
   `freeplane/src/viewer/resources/translations/Resources_en.properties`.
