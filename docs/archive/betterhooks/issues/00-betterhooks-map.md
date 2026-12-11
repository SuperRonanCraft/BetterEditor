---
id: 00-betterhooks-map
title: "Chart BetterHooks from server events to webhook delivery"
status: open
labels: [wayfinder:map]
parent: null
assignee: null
blocked_by: []
---

## Destination

An implementation-ready specification for the smallest BetterHooks plugin and
Minecentral editor flow that sends a supported event directly to a JSON endpoint
or Discord webhook, with an explicit end-to-end acceptance plan.

## Notes

Planning only. Charting creates the map and its dependencies; do not also resolve
a ticket. In later sessions resolve at most one ticket, claim it first, and record
its answer in a resolution comment. Follow `docs/agents/issue-tracker.md`.

Consult the wayfinder skill. For human decisions use a live interview, one
question at a time; never supply the user's answer. Dedicated grilling/domain-modeling
skills were not available during charting; the initial interview was conducted in
conversation. Read repository instructions before implementation or prototypes.

Accepted constraints and the preliminary source inspection are recorded in
[BetterHooks starting requirements](../assets/starting-requirements.md).
The plugin lives in BetterHooks; the hosted editor lives in Minecentral and must
follow its shared editor layout and temporary-session conventions.

Keep the first proof small. Broad plugin coverage is an extension direction, not a
prerequisite to demonstrating one event arriving at one endpoint. “A-to-B test” means
an end-to-end delivery proof, not a statistical experiment.

## Decisions so far

<!-- Append linked-title summaries only as child tickets are resolved. -->

## Not yet specified

The usable event catalog can grow after the initial event contract and platform
boundaries are settled. Developer onboarding and integration distribution may need
more investigation once the smallest registration API is known. Operational guidance
and release sequencing should be refined after delivery and editor constraints are
understood; avoid a general automation platform in the first milestone.

## Out of scope

- Implementing or deploying the production plugin/app during this planning effort.
- Event routing or event-history storage on Minecentral.
- Persistent server registration, paid access, and billing changes.
- Incoming remote commands, general server management, and two-way automation.
- Filters, scripting, customizable message templates, or a visual workflow builder.
- Guaranteed discovery or serialization of every arbitrary third-party event.
