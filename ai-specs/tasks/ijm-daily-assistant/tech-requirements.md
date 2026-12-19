---
description: Platform constraints and stack choices for the ijm-daily-assistant.
last_updated: 2026-12-19 00:30:48
status: Q&A complete
---

> Derived from [mission.md](mission.md). On conflict, `mission.md` wins; conflicts are never resolved silently.

# Context

| Topic | Decision |
|---|---|
| Audience | personal fork, possibly contributed upstream later |
| Delivery | Igor builds and runs the whole fork; small core changes are allowed |
| Platforms | Linux only is verified; nothing deliberately platform-specific |
| Scale | `history` stays usable for 1-2 years of use, order of 10,000 `records` |

# Stack

* Java 8 source and target level, as the core. No Java 9+ APIs or language features.
* Swing, standard Freeplane look and components.
* Gradle, run with the `gradle` command. OSGi bundle (Knopflerfish).
* No new third-party dependencies without consulting Igor.

# Code location

* A new plugin module `freeplane_plugin_ijm_dailyassistant`, base package `org.freeplane.plugin.ijm.dailyassistant`, included in `settings.gradle`, depending on `freeplane`.
* Bundle symbolic name and plugin directory follow the build convention: `org.freeplane.plugin.ijm_dailyassistant`.
* Core changes only where a spec requirement can't be met from the plugin. Each one is small, generic (no `assistant` concepts in core) and listed in [Core changes](#core-changes).
* The panel is added left of the map through the mode's `UserInputListenerFactory`, see [interface.md](interface.md#freeplane-integration-points).
* The unfinished `freeplane_plugin_workscheduler` is ignored; nothing is copied from it.

## Core changes

Three hooks, see [interface.md](interface.md#required-core-changes): a delete confirmation hook, a before-close hook and a node outline hook. Besides them only menu entries and English texts are added to core resource files.

# Modularity

Data model, interfaces, GUI and actions are separate modules with explicit interfaces, so a change in one doesn't force changes in another.

* The data model is the package `model`, with `Board` as its entry point; the set of highlighted `nodes` is derived from it there, without Swing and `java.time.Clock` as the injected clock. The `record` class is `WorkRecord`, to avoid the clash with `java.lang.Record`.
* Persistence is the package `persistence`. It uses only the public interface of the model.
* Action logic is the package `action`: `WorkActions`, `BoardActions`, `NewDay`, `Availability` and `Alerts`. What a `record` shows of its `node` comes through the `RecordFactory` interface.
* The `status` colors are the package `appearance`. What the board shows is computed without Swing in the package `view`. The panel is the package `gui`. The connection to Freeplane is the package `integration`.

* Data model and action logic have no Swing dependency.
* The GUI reads the model and triggers actions; it never modifies board data or nodes directly.
* Persistence is replaceable without changing the model's interface.
* Current time is injected, so date-dependent behaviour (`new day`, reminders) is testable.

# Compatibility

* A map saved by a Freeplane without the `assistant` keeps all board data, `status` and `records` unchanged. This is verified by an automated round-trip test.
* Maps without a `board` are not modified by the plugin.
* Plain XML inside the map file is sufficient; no compression or separate files.

# Language

* All user-visible text goes through translation keys.
* Only English texts are provided for now.
* `gradle format_translation` is run after changing resource files.

# Code standards

As in `CLAUDE.md`: no comments or Javadoc, self-documenting names, single responsibility, no speculative generality, small incremental steps.

# Testing

* JUnit 4 with AssertJ and Mockito.
* Business logic is extracted from UI handlers and unit tested: model, actions, alerts, persistence.
* Milestones with something to see have a written manual GUI checklist, see [tasks2.md](tasks2.md#rules). No automated GUI tests.
* Before committing: compile and test the affected modules.

# Open points

None.
