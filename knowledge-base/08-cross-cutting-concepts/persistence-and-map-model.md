---
description: The .mm XML map format and Freeplane's node/map data model
last_updated: 2026-11-28 01:12:20
---

# Persistence & Map Model

**Status:** 🟡 Draft — plugin persistence example verified; format and model sections still TODO

## `.mm` File Format

TODO: XML schema overview, versioning/backward-compatibility approach.

## Node & Map Model Classes

TODO: `MapModel`, `NodeModel`, attributes, extensions (`IExtension`), clouds, icons, styles, rich text content.

## Serialization / Deserialization

### Plugin data in a map: `freeplane_plugin_ijm_dailyassistant`

`freeplane_plugin_ijm_dailyassistant/src/main/java/org/freeplane/plugin/ijm/dailyassistant/persistence/BoardPersistence.java`:

- registers `BoardExtension` with `MapExtensions.registerMapExtension`, a `hook` element handler on the
  `ReadManager` and an extension element writer on the `WriteManager`
- stores the board as `<hook NAME="plugins/ijm_dailyassistant/Board">` on the root node
- if the board cannot be read, keeps the original XML and writes it back unchanged

TODO: core reader/writer classes and the general extension (de)serialization mechanism.
