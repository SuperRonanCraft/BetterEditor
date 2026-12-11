---
id: 01-schema-generation
title: "Define schema generation and version compatibility"
status: closed
labels: [wayfinder:research]
parent: 00-bettereditor-map
assignee: codex
blocked_by: []
---

## Question

How can EssentialsX's default `config.yml` produce a schema compatible with Minecentral's renderer, without selecting a fixed subset of settings?

Inspect the existing schema format and upstream defaults. Determine extraction of types, comments/descriptions, lists, maps, nulls, and defaults; identify any metadata that cannot be inferred. Define provenance, version selection, regeneration, and handling of unsupported versions. Record supported server/Java requirements based on the chosen integration, not assumptions. Include a small representative schema example as a research asset.

## Resolution

[Research findings and generation contract](../comments/01-schema-generation/2026-12-11.md).
