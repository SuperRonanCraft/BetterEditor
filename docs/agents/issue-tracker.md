# Local issue tracker

## Wayfinding operations

This repository uses a local Markdown tracker because no tracker convention was configured when the platform map was charted. Issues live in `docs/wayfinder/issues/`; each has YAML frontmatter containing `id`, `title`, `status`, `labels`, `parent`, `assignee`, and `blocked_by`. IDs are stable filenames without the extension. Refer to issues by linked title in user-facing text.

- Maps have the `wayfinder:map` label. Child issues reference the map ID in `parent`.
- `status` is `open` or `closed`; `assignee: null` means unclaimed.
- Before investigating a ticket, set `assignee` to the developer driving the session. Do not claim tickets while only charting a map.
- This tracker has no native blocking support: `blocked_by` lists prerequisite issue IDs. A ticket is unblocked only when every prerequisite is closed.
- Find the frontier by reading child frontmatter: open, unassigned, and all blockers closed. Choose in ascending filename order. Read full ticket bodies only as needed.
- Resolution comments live in `docs/wayfinder/comments/<issue-id>/` as timestamped Markdown files. Record the answer there, close the issue, and add a linked-title gist to the map's Decisions so far. Link the resolution comment from the ticket.
- Create all new issue files before adding dependency references. Keep research/prototype assets in `docs/wayfinder/assets/` and link them from resolution comments.
- Resolve at most one ticket per work session. Charting ends after creation and dependency wiring; no tickets are resolved during charting.
