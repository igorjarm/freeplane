---
description: Ordered implementation milestones of the ijm-daily-assistant, checked off as work proceeds.
last_updated: 2026-11-27 11:51:44
status: not started
---

> Derived from [mission.md](mission.md). On conflict, `mission.md` wins; conflicts are never resolved silently.

# Rules

* Milestones are layered: model, persistence, actions, integration, GUI.
* After every milestone Freeplane builds, runs, functions properly, and shows the new features that are meant to be visible.
* Work stops after each milestone until Igor has run its manual checklist and approved it.
* Commit per small step, when Igor has allowed committing.
* Every milestone includes: unit tests for its logic, a manual GUI checklist, and spec updates.

# Milestones

## M0 - Module skeleton

- [ ] module `freeplane_plugin_ijm_dailyassistant` in `settings.gradle`, bundle activator
- [ ] Freeplane starts with the plugin loaded, no visible change

## M1 - Data model ([data-model.md](data-model.md))

- [ ] board, node entry, `live item`, `record`, time log, view state
- [ ] places and ordering rules
- [ ] injected clock

## M2 - Persistence

- [ ] read and write the root node extension with format version
- [ ] automated round trip with and without the plugin's reader
- [ ] maps without a board stay unmodified

## M3 - Action logic ([actions.md](actions.md))

- [ ] work actions and availability
- [ ] board actions, urgent
- [ ] `new day`, proposed date, reminder condition
- [ ] time recording
- [ ] alert conditions

## M4 - Freeplane integration ([interface.md](interface.md))

- [ ] undo as one step per `action`
- [ ] node appearance, reapplied on load
- [ ] rename, move, copy, cut, delete
- [ ] core hook: delete confirmation
- [ ] core hook: before close
- [ ] registered actions, Tools submenu, `node` context menu, `new day` and `pause` dialogs, reminder

Visible result: all actions work from menus and hotkeys, shown by node appearance.

## M5 - Board display ([gui.md](gui.md))

- [ ] side panel tab, empty states, "Add board"
- [ ] `work` sections, `urgent`, `history` tree
- [ ] item appearance, `active` border, top list overlay
- [ ] view state

## M6 - Board interaction

- [ ] selection, double click `goto`, context menus
- [ ] toolbar
- [ ] drag and drop, including from the map

## M7 - Alerts

- [ ] flashing background and title for `start work`, `paused`, `urgent`
