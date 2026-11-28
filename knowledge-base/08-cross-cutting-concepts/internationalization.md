---
description: Freeplane's translation file system and required encoding/escaping conventions
last_updated: 2026-11-28 10:08:12
---

# Internationalization

**Status:** 🟡 Draft — file locations and languages verified; contribution workflow still TODO

## Translation Files

- Translations: `freeplane/src/editor/resources/translations/Resources_*.properties`
- English base texts: `freeplane/src/viewer/resources/translations/Resources_en.properties`
- 25+ languages including RTL (Arabic); there is no Hebrew translation file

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
