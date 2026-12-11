# Activation instructions blueprint — confirmed direction

The owner confirmed that BetterEditor must never reload a target plugin, dispatch its reload command, or restart the server. Apply ends after backups, file replacement and persisted-file verification. Runtime activation is always an administrator action.

Each supported plugin has an author-maintained, versioned command blueprint. The installed target/version selects it dynamically; a server does not need a hand-written integration. This interprets “dynamically per server” as resolving the installed supported adapter, not accepting arbitrary executable commands from the website. Custom per-server command overrides are not required for v1.

The same descriptor supplies website instructions and the companion's post-save message. Keep it separate from generated field types, but publish/package it alongside the schema and compatibility manifest. This extends the existing Minecentral `editorCommand` mapping into explicit launch, sync and activation templates.

See the [illustrative descriptor](activation-blueprint-example.json). Names and version formatting are examples; the behavior is the confirmed requirement.

## Contract

- `commands.open` and `commands.sync` describe BetterEditor's commands. Only the sync template accepts a validated token placeholder.
- `activation.kind` is `suggest-command` or `restart-required`.
- `suggest-command` requires a fixed built-in reload command, including any fixed arguments. The companion displays it; a player click may populate chat using SUGGEST_COMMAND, never RUN_COMMAND. Console users receive plain text; the website may offer copy-to-clipboard.
- `restart-required` contains no command to run. Display a server-restart instruction, without dispatching stop/restart or assuming a hosting control panel command.
- A versioned `restartRequiredPaths` list overrides the normal reload suggestion if a changed setting requires restart. Paths are arrays of literal key segments, avoiding ambiguity for dotted keys. Metadata is adapter-owned rather than guessed from prose at runtime.
- Resolve this descriptor from the locally packaged trusted adapter. The downloaded config/payload cannot replace it or inject commands. Match website and companion descriptor revisions in the compatibility manifest.
- Render fixed templates with bounded validated placeholders, not shell evaluation. Do not substitute config values into activation commands.

## EssentialsX example

For ordinary changes: “Configuration saved. To activate changes, run /essentials reload.” For changes to restart-sensitive fields: “Configuration saved. Restart the server to activate these changes.” Include backup locations in the server success message. Never claim runtime settings are active.

The known restart-sensitive fields come from the already inspected 2.22.0 defaults: chat.paper-chat-events, respawn-listener-priority, spawn-join-listener-priority. Extend metadata when adopting releases, rather than silently assuming all other future fields support reload.

## BetterSync change

Existing clients combine writing and reload callbacks. Add an explicit save-only path/outcome for BetterEditor, retaining current behavior for existing plugins. Do not emulate save-only mode with an empty reload callback: the existing code still compares loaded state and prints a reloaded-success message. BetterEditor's success condition is verified persisted bytes and completed backups; the activation blueprint supplies instructions only.

## Acceptance

Assert no reload APIs, command dispatch, server lifecycle calls or RUN_COMMAND click actions occur during BetterEditor apply. Verify normal-command suggestions, console text, restart-only adapters, changed restart-sensitive fields, and descriptor/version matching. Test that hostile payload metadata cannot alter the suggested command.
