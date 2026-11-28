---
description: Freeplane's LogUtils wrapper around java.util.logging and where log output is configured
last_updated: 2026-11-28 10:08:12
---

# Logging

**Status:** 🟡 Draft — relation to `java.util.logging` verified; levels and plugin usage still TODO

## `LogUtils`

- `LogUtils` (`freeplane/src/main/java/org/freeplane/core/util/LogUtils.java`) is a thin wrapper around the
  `java.util.logging` logger named `org.freeplane`
- Use `LogUtils.info()`, `warn()` and `severe()` in application code
- `LogInitializer` (`core/util/logging/internal/`) adds a file handler writing to `logs/` in the Freeplane
  user directory
- The only `logging.properties` in the repository is `freeplane_debughelper/logging.properties`

TODO: log levels, console output, and how plugins should log.
