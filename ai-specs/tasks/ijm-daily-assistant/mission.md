---
description: Canonical source-of-truth requirements and glossary for the "ijm-daily-assistant"; all specs are derived from and validated against this file.
last_updated: 
status: 
followup: ready to begin initial grilling of the user
---

> **Status: authoritative.** This file is the source of truth for the project.
> Everything in [overview.md](overview.md), [gui.md](gui.md), [actions.md](actions.md), [data-model.md](data-model.md),
> [interface.md](interface.md), [tech-requirements.md](tech-requirements.md), and [tasks.md](tasks.md) is derived from and must stay consistent with this file.
> See [Working agreement](#working-agreement) below for the full process this implies.
> This file does not contain the full specifications, it is intended as a starting point.

# Glossary

The following terms MUST be used throughout the specifications to refer to the solution and to always mean the same thing.

1. `assistant` - this is the user-facing GUI solution that this mission.md describes
2. `node` - freeplane node from the opened freeplane file
3. `action` - user action that user can perform in any of the available ways freeplane supports
4. `status` - this is a new node metadata that will be used and maintained by the user via transition actions
   a. `information` - containing just useful information
   b. `TBD` - to be determined, possible candidate for `TODO`, but has to be looked at and decided
   c. `TODO` - work item waiting for user's execution
   d. `in progress` - work item the user is actually working on at the moment
   e. `blocked` - work item that can't be worked on due to something blocking its execution
   f. `DONE` - work item fully completed
5. `board` - this is a GUI concept used to display `work items` grouped and ordered within their parent `phase`
6. `work item` - this is a GUI concept representing a reference to the freeplane node on the `board`.
   There may be more than one `work item` per `node`, but NEVER more than one `nodes` per `work item`.
   `work item` is displayed similar to, but not necessarily identical to its referenced `node`.
7. `phase` - this is a GUI concept used to group all the `work items` of the same phase in an ordered list
   `work item` MUST NOT exist without its `phase`
   a. `backlog` - this is a GUI concept used to group all the `work items` the user marked as available for work sometime in the future
   b. `pending` - this is a GUI concept used to group all the `work items` the user planned for work next in order
   c. `execution` - this is a GUI concept used to group all the `work items` that were marked by the user as being worked on
   d. `urgent` - this is a GUI concept used to group all the `work items` the user marked as urgent for immediate attention
   e. `history` - this is a GUI concept used to group all the `work items` that have been worked on in the past and have been copied to history the next day. The `history` is a just a historical record.
8. transition actions of a `work item`
   a. `start` - start work
   b. `stop` - stop work
   c. `pause` - pause work - the user is off to something, will resume when he's back
   d. `resume` - resume work - the user is back, the work continues
   e. `block` - the user can't continue work, will continue when possible
   f. `finish` - the user completed work
   g. `reopen` - the user finds out a finished `work item` is not finished yet
   h. `undetermine` - the user can't determine, puts `work item` to `TBD` 
9. other user actions
   a. `create` - creates a new `work item` in (dropdown : `backlog`, `pending`)
   b. `remove` - deletes selected `work item`
   c. `goto` - selected `work item` ensures its `node` is visible and selected
10. `archive`

# Problems a solution must solve

## Current workflow - must be greatly improved and automated

All planning, all task scheduling, all task history

* user uses freeplane for daily scheduling long lived related and unrelated tasks in a mind map
* the same mind map is used for several years, editing the `nodes` and state of `nodes` daily
* color coding and icons are used to mark the `status` of the `node`, used only as a visual reference
* user must invest a lot of time and manual work each day to manage the lists
* information on actually worked-on tasks is lost, maintained only in user's head
* information on time spent on a worked-on task is lost even more, maintained only in user's head
* logging work time in jira (potentially other solutions as well) is all done manually from the head, using the mind map only as a visual reference and reminder

An example of current workflow, color coding and icons can be seen in the screenshot ![Current workflow](current-workflow.png). This screenshot must be read when deciding on user actions, colors, visual representation and user flows in a new solution.

## Wanted state

### Concepts currently missing in freeplane

1. a `board` of `work items`
2. `work item` CRUD
   a. create adds `work item` based on a single `node` to board
   b. read
   c. update is done via transitioning the `work item` or moving it between `phases`
   d. delete is removing the `
4. `phase` for `work item`
   a. `backlog` - can contain only one instance of the same `work item`
   b. `pending` - can contain only one instance of the same `work item`
   c. `urgent` - can contain only one instance of the same `work item`
      how `work item` gets to be here must be different, determine with grilling. such `work item` must be actually flagged as urgent and retain this flag even when `DONE`, unless it is manually removed
   d. `execution` - can contain multiple instances of the same `work item`.
      what exactly this means, must be grilled with the user, it is historical record of the user working on the same `work item` / `node` several times during one day
   e. `history` - can contain multiple instances of the same `work item`
5. user actions on a `work item`, not all actions are available
   a. `start` - available in all phases except `history`
   b. `stop` - stop work
   c. `pause` - pause work - the user is off to something, will resume when he's back
       cause of the pause to be recorded, maybe dropdown with presets (lunch, call, interruption, private, other ...) with optional additional free text
   d. `resume` - resume work - the user is back, the work continues
   e. `block` - the user can't continue work, will continue when possible
   f. `finish` - the user completed work
   g. `reopen` - the user finds out a finished `work item` is not finished yet
   h. manual moving of a `work item` between phases `backlog`, `pending`, `urgent`, `execution`
      for this, `status` must not be `in progress` or `DONE` and `urgent` flag must not be set
6. alerting the user action is needed
   a. there is no current work going on
      a good enough solution is to make the application visibly irritating, impossible for the user to miss that no `work item` is currently `in progress`
   b. `urgent` `work item` is waiting
      a good enough solution is to make the `urgent` and `execution` visibly irritating, impossible for the user to miss that at least one `urgent` `work item` is waiting attention
7. when a new day starts
   a. copy everything from `execution` to `history` within its own `date` container with the date of the last user action perfomed on any `work item` from `execution`
      `history` is in this way an evidence of what the user has been working on on a given date
      TODO what happens with late work, when a new day arrives, but the user has not finished yet? perhaps it should not be automatic, but manual action
   b. after the copy, all `DONE` `work items` from removed from `execution`
   c. when finished `node` is removed from the users view, and put into `archive
8. when a new year starts
   TODO perform archival of the whole document in some way, what this means has to be decided
9. collapsible `phases`
   all phases are collapsible, by default the history is collapsed, all others are expanded
10. each `work item` is linked to its `node`
11. via `goto` the user can quickly jump to the `node`

### potential improvements in the future
1. keeping record of all time spent on `work item`
2. logging work to jira or other solutions

# tech requirements
1. i want everything to be defined and implemented modularly and independently
   a. data models, interfaces, gui, actions etc must be independent. A change in one aspect must not cause changes in others
2. user actions must be achievable in any of the usual ways (menu, context menu, keyboard shortcut, ...), but not necessarily all of them
3. plan in such a way, that work can start and continue in such a way that open TODOs can't break anything already defined or implemented

# Derived specifications

The requirements above have to be elaborated, through Q&A with Igor, into the following specs. Each must remain
consistent with this file — see the status note at the top of this document for the conflict policy.

- [overview.md](overview.md) — index and source-of-truth policy
- [gui.md](gui.md) — screen layout and components, TODO mockup
- [actions.md](actions.md) — every user action, trigger, and effect
- [data-model.md](data-model.md) — on-disk folder layout and JSON schema
- [interface.md](interface.md) — interfaces and integrations within freeplane and with external systems
- [tech-requirements.md](tech-requirements.md) — platform constraints and stack choice
- [tasks.md](tasks.md) — ordered implementation milestones, checked off as work proceeds

# Working agreement

These rules govern how every change — to the implementation or to a spec — is made, for anyone (human or AI)
working on this project:

1. **Specs stay in sync with implementation.** Any change that actually gets implemented (code, data model, CSS,
   behavior) is matched by updating every spec file that describes it, as part of that same piece of work — not
   deferred to a later catch-up pass. A change isn't done until the specs describing it are.
2. **Before introducing any change, check it against the existing state first:**
   1. Check whether it conflicts with anything already decided — a requirement in this file, a derived spec, or
      already-implemented behavior.
   2. If it does conflict, that conflict is **never resolved silently**. Stop and consult Igor before changing
      anything, implementation or specs, to decide how it's resolved.
3. **This file validates the other files, not the other way round.** [overview.md](overview.md),
   [gui.md](gui.md), [actions.md](actions.md), [data-model.md](data-model.md), [interface.md](interface.md),
   [tech-requirements.md](tech-requirements.md), and [tasks.md](tasks.md) are all derived from this file and must
   stay consistent with it. When checking any spec for correctness, check it against this file.
4. **Igor may add or change requirements in this file at any time.** When that happens, treat it as a trigger to
   resolve the new/changed details through the same kind of Q&A this spec set was originally built with, then
   update every affected spec (see rule 1).
