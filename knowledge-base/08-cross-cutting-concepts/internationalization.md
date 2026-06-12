---
description: Freeplane's translation file system and required encoding/escaping conventions
last_updated: 2026-06-12 01:06:27
---

# Internationalization

**Status:** 🔴 Not started

## Translation Files

- Location: `freeplane/src/editor/resources/translations/Resources_*.properties`
- 25+ languages including RTL (Arabic, Hebrew)

## Encoding Rules (documented in root CLAUDE.md)

- Properties files use ISO-8859-1 encoding with Unicode escapes (`\uXXXX`)
- MANDATORY: use `native2ascii` for UTF-8 → escaped conversion; never edit with generic tools
- Validation: `file *.properties` must show "ASCII text"; check for broken escape patterns
- Always run `gradle format_translation` after changes
- Alphabetical sorting (case-insensitive) is enforced

## Key Conventions

- `OptionPanel.{key}={value}` for UI preference keys
- `OptionPanel.separator.{name}={title}` for section headers
- Choice values use same key as preference choice value

TODO: expand with the translation contribution workflow (Weblate integration) and how new keys get added end-to-end.
