---
description: Freeplane's proprietary logging utilities and when to use them vs standard Java logging
last_updated: 2026-06-12 01:06:27
---

# Logging

**Status:** 🔴 Not started

## Proprietary Logging (documented in root CLAUDE.md)

- Freeplane uses proprietary logging utilities, not standard `java.util.logging` directly for app code
- `logging.properties` only configures Swing/other Java log records — not Freeplane's own logging
- Use `LogUtils.warn()` and similar for Freeplane-specific logging

TODO: enumerate `LogUtils` methods, log levels, output destinations (console/file), and how plugins should log.
