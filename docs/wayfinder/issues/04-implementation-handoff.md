---
id: 04-implementation-handoff
title: "Agree the first-release specification and acceptance checks"
status: closed
labels: [wayfinder:grilling]
parent: 00-bettereditor-map
assignee: codex
blocked_by: [03-config-round-trip]
---

## Question

Do the proposed manual and companion workflows meet the owner's expectations, and is the route to implementation clear?

Bring the research findings into a concise specification and implementation sequence. Confirm remaining product tradeoffs through live conversation. Include acceptance checks for schema-generated fields, manual use, temporary sessions, explicit apply, unknown-setting preservation, version mismatch, and failure behavior. Record unresolved blockers rather than treating them as approved.

## Concrete review inputs

- [Schema generation](../assets/schema-generation-research.md)
- [Website/companion integration](../assets/editor-integration-research.md)
- [Configuration round trips](../assets/config-round-trip-research.md)

YAML fallback is confirmed. Use the proposed command names as implementation defaults. The owner rejected stale-file detection: apply overwrites without comparing the receiver to the editing baseline. Save-only apply with per-plugin activation blueprints and dual numbered backups with unlimited retention are already confirmed and do not need another approval. Select the concrete Java parser dependency and conformance strategy before claiming the implementation specification is complete; promote a focused research ticket if that selection needs separate investigation.

- [Confirmed activation blueprint](../assets/activation-blueprint.md): no automatic reload, including after a successful save.

## Review draft

[First-release specification and acceptance checks](../assets/first-release-specification.md). Review in progress; no resolution recorded.

[Owner decision: unconditional overwrite](../comments/04-implementation-handoff/overwrite-decision.md).

## Resolution

[Reviewed specification and implementation handoff](../comments/04-implementation-handoff/resolution.md).
