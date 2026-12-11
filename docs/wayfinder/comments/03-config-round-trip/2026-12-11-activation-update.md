# Owner correction: activation is manual

The owner requires save-only apply. Each supported plugin/version supplies a command blueprint suggesting its own reload command, or a server restart if reload is unavailable or insufficient. BetterEditor must never execute activation itself.

The [blueprint contract](../../assets/activation-blueprint.md) supersedes prior proposals to invoke reload or verify loaded settings. Current research documents and handoff notes have been updated. This is a correction to the completed investigation, not resolution of another ticket.
