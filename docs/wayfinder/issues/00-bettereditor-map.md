---
id: 00-bettereditor-map
title: "Plan the first BetterEditor release"
status: closed
labels: [wayfinder:map]
parent: null
assignee: null
blocked_by: []
---

## Destination

An implementation-ready specification for editing EssentialsX's main `config.yml` through Minecentral, with both manual upload/download and the optional BetterEditor server round trip, plus acceptance checks.

## Notes

- Product direction is recorded in the [starting brief](../starting-brief.md), including schema generation from upstream defaults and preservation of unknown settings.
- Planning only: investigate and resolve decisions before implementing the product.
- Follow the wayfinder skill and this repository's local tracker conventions. Human decisions require live conversation, one question at a time.
- Inspect current Minecentral and BetterSync code before assuming reuse. Minecentral editors must use its shared editor layout, controls, and theme; consult its `docs/web-editor.md` and applicable AGENTS instructions.
- The archived BetterHooks effort supplies no requirements for this map.

## Decisions so far

- [Define schema generation and version compatibility](01-schema-generation.md) — generate from pinned defaults, supplement ambiguous shapes with metadata, and map explicit target versions to immutable schemas.

- [Define the website and companion integration](02-editor-integration.md) — reuse protocol 4 and the manual editor; extend BetterSync with explicit target adapters and preserve target-version metadata.

- [Define safe configuration round trips](03-config-round-trip.md) — retain numbered backups in both folders; preserve source-document unknown fields; owner confirmed unconditional overwrite, dual backups and save-only apply with command/restart suggestions.

- [Agree the first-release specification and acceptance checks](04-implementation-handoff.md) — reviewed product behavior, selected parser, and recorded implementation sequence and acceptance checks.

## Not yet specified

No remaining planning blockers. Implementation and runtime verification follow the reviewed specification; reopen planning if those reveal a material product tradeoff.

## Out of scope

- Implementing or deploying production code during this planning effort.
- EssentialsX kits/messages, additional target plugins, and replacing EssentialsX gameplay functionality in the first release.
- Webhook/event routing and the abandoned BetterHooks product.
- New payment or subscription benefits.
