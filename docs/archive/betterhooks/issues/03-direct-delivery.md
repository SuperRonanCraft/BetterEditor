---
id: 03-direct-delivery
title: "Define bounded direct delivery to JSON and Discord"
status: open
labels: [wayfinder:research]
parent: 00-betterhooks-map
assignee: null
blocked_by: ["01-first-proof", "02-event-contract"]
---

## Question

What is the smallest reliable direct HTTP delivery contract for both generic JSON and Discord raw-JSON messages? Establish envelope/version/event ID, endpoint credentials, Discord size and escaping behavior, request timeouts, asynchronous queue bounds, retry/rate-limit policy, duplicate-delivery semantics, shutdown behavior, and how failures are visible locally. Identify tradeoffs requiring a human decision rather than silently deciding them.
