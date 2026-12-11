---
id: 02-event-contract
title: "Define event registration and supported payload fields"
status: open
labels: [wayfinder:research]
parent: 00-betterhooks-map
assignee: null
blocked_by: ["01-first-proof"]
---

## Question

Given the first-proof platform, how should BetterHooks register built-in and third-party events, expose only available supported entries, and produce stable JSON fields? Verify class-loader visibility, shared handler lists, cancellation and success semantics, synchronous/asynchronous access, plugin disable behavior, and an appropriately small developer registration API. Investigate BetterRTP and AdvancedModreq using available source; distinguish observed code behavior from runtime evidence.
