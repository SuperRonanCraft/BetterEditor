---
id: 03-config-round-trip
title: "Define safe configuration round trips"
status: closed
labels: [wayfinder:research]
parent: 00-bettereditor-map
assignee: codex
blocked_by: [01-schema-generation, 02-editor-integration]
---

## Question

How should manual downloads and server applies preserve settings absent from the schema while editing supported values?

Using the schema and integration findings, specify parsing/serialization, preservation of unknown values and comments, sensitive-field treatment, validation limits, stale-file conflicts, backup/write failure behavior, and the supported EssentialsX reload or restart workflow. Clearly distinguish schema checks from actual plugin semantic validation.

## Evidence to carry forward

Read the [integration constraints](../assets/editor-integration-research.md): current writes intentionally allow intervening changes; validation does not enforce preservation; manual commands can target another server; Essentials uses its own settings/reload path. Resolve these behaviors explicitly rather than inheriting assumptions from existing editors.

## Resolution

[Backup and configuration round-trip contract](../comments/03-config-round-trip/2026-12-11.md).

[Owner correction: manual activation blueprint](../comments/03-config-round-trip/2026-12-11-activation-update.md).
