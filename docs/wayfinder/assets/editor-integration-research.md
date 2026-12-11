# Define the website and companion integration

Research completed 2026-12-11. Architecture decision and implementation requirements only; no runtime support has been implemented or certified.

## Decision

Reuse Minecentral's protocol-4 temporary uploads, independent sync payloads, shared editor UI, and BetterSync's transport/parsing/file primitives. Extend BetterSync with an explicit target adapter rather than copying it or passing EssentialsX as the owning plugin. BetterEditor owns lifecycle, commands, permissions and schemas; EssentialsX owns the configuration file and gameplay settings.

Use `essentialsx` as the stable editor/schema identity. Keep the companion identity `BetterEditor` separate. The actual Bukkit plugin to discover is named `Essentials`. Neither the browser nor a downloaded payload chooses a filesystem path.

## Evidence

Local source inspected:

- Minecentral: `src/lib/editor/{plugins,tokens,token-http,validation,schema}.ts`, `src/app/api/editor/{tokens,token,sync}/route.ts`, `src/app/editor/{file-editor,token-editor}.tsx`, `src/app/plugins/[slug]/editor/page.tsx`, `src/lib/catalog/{identity,page-data}.ts`, `src/lib/configs/service.ts`, `src/db/schema.ts`.
- BetterSync: `EditorClient.java`, `EditorHttp.java`, `EditorFiles.java`, `EditorSchema.java`, `EditorYaml.java`, `pom.xml`, and README. README's dependency example says 2.0.0 while the inspected POM says 2.0.1; use an actually published immutable compatible release during implementation, not a guessed tag.
- Source baselines remain those recorded in the [schema investigation](schema-generation-research.md); observations are of working-tree files.
- Upstream at EssentialsX commit `100f575293afff1c2bc8e1468ce1cffc153319fc`: [plugin identity](https://github.com/EssentialsX/Essentials/blob/100f575293afff1c2bc8e1468ce1cffc153319fc/Essentials/src/main/resources/plugin.yml), [settings implementation](https://github.com/EssentialsX/Essentials/blob/100f575293afff1c2bc8e1468ce1cffc153319fc/Essentials/src/main/java/com/earth2me/essentials/Settings.java), [reload implementation](https://github.com/EssentialsX/Essentials/blob/100f575293afff1c2bc8e1468ce1cffc153319fc/Essentials/src/main/java/com/earth2me/essentials/Essentials.java), and [reload command](https://github.com/EssentialsX/Essentials/blob/100f575293afff1c2bc8e1468ce1cffc153319fc/Essentials/src/main/java/com/earth2me/essentials/commands/essentials/ReloadCommand.java).

The upstream settings implementation loads its own configuration object. The reload command invokes Essentials' `reload()` method. Consequently, inherited JavaPlugin configuration APIs are not evidence that Essentials' actual settings have been refreshed. The next ticket must determine verification and restart-only behavior.

## Existing behavior worth retaining

| Area | Observed behavior | BetterEditor use |
| --- | --- | --- |
| Upload | `POST /api/editor/tokens`, protocol 4, config.yml, plugin/schema identity, content, optional worlds and target version | Retain endpoint and temporary upload |
| Browser load | `GET /api/editor/token`, bearer upload token and target header | Retain; display target version |
| Save | `PUT /api/editor/token`, original/content/schema identity; upload token optional | Retain public command generation |
| Redemption | `GET /api/editor/sync` with protocol, plugin, schema and sync-token headers | Retain single-use redemption and pre-consumption compatibility check |
| Expiration | Upload lasts 24 hours; saved command lasts 15 minutes | Match existing editors |
| Manual use | Browser file input, browser draft and Blob download | No companion or login required |
| Permissions | Client checks supplied permission predicate before work and again at apply | BetterEditor supplies its permission and target-availability checks |
| Transport | Worker-thread HTTP, bounded responses, timeouts and no redirect following | Reuse; Bukkit interaction returns to server thread |
| Files | Bounded reads, backup and atomic replacement primitives | Reuse only after the next ticket defines preservation/conflict policy |

Upload tokens provide loading and refresh persistence, not a permanent server connection. An expired or missing upload token does not prevent generating an independent sync command from an already open editor. Sync commands are bearer capabilities, not bound to the original server or player; execution still requires server permission. Current website APIs make no confirmed-applied claim because protocol 4 has no apply acknowledgement.

Do not build against the legacy protocol-2/3 session service or the result endpoint. Protocol 5 is used for the separate BetterMenus flow, not required by this single-file target.

## Companion adapter boundary

Extend BetterSync's public integration surface, retaining existing constructors with their current behavior so existing consumers are unaffected. The new adapter supplies:

- Stable editor identity and selected packaged schema.
- An explicitly resolved target file under the installed Essentials plugin's data folder.
- Target plugin version and an availability check, separate from BetterEditor's own version.
- A target-specific activation instructions blueprint, as [confirmed by the owner](activation-blueprint.md). Save and verify the file only; never invoke a reload callback or dispatch activation commands. Extend BetterSync with an explicit save-only outcome instead of a no-op reload callback.

BetterEditor remains the JavaPlugin owner passed to lifecycle/logging facilities. It discovers the enabled Essentials plugin, selects a supported schema mapping, and installs one adapter/client for that target. Recheck target availability/version before upload and immediately before apply. On shutdown close clients and stop pending work. Do not invoke Essentials' lifecycle methods or shut down its resources.

Bundle schemas and the compatibility manifest with BetterEditor; do not fetch arbitrary schemas or executable adapters at runtime. The first adapter exposes only `config.yml`. Reject arbitrary target IDs and paths.

Proposed commands, following existing editor wording:

- `/bettereditor essentials editor`
- `/bettereditor essentials editorsync <token>`

Proposed permission: `bettereditor.essentials`, default operator, with console supported. Validate the sender explicitly; do not implicitly allow every command-sender type. Resolve actual class/API linkage and optional dependency packaging during implementation; one companion should remain capable of reporting that Essentials is absent rather than crashing at class loading.

The proposed names are implementation defaults, subject to the final owner review.

## Target/version contract

Keep protocol 4 for these additive fields; require the stricter contract only for the new `essentialsx` identity, preserving existing clients.

- Existing `plugin` is the target editor ID (`essentialsx`), not `bettereditor`.
- Existing upload `version` must be the installed EssentialsX version. Currently EditorClient sends its owning plugin's version; this must change through the adapter.
- `schemaVersion` identifies an immutable schema revision; target version remains separately explicit.
- Add `targetPluginVersion` to new-target save payloads, stored sync payloads, and redemption responses. Send the receiving target version in `X-Editor-Target-Version`. Validate the declared mapping during save and redemption, before consumption; require a supported compatible receiver, not an arbitrary header string.
- Persist target version through browser state, drafts, account revisions and restores. `EditorUpload.pluginVersion` exists already, but `EditorSyncPayload` has no version field. New nullable columns/metadata and migration are needed where version is currently lost; older editors retain current behavior.
- Keep the actual server version check in the companion too. Public HTTP requests are not proof of a real server's identity.
- Distinguish browser-selected target version from the reporting server version; never trust a comment header as authoritative. If a schema is shared by verified compatible releases, the manifest may authorize those combinations explicitly.

The current `TokenEditor` snapshot type does not retain the returned `pluginVersion`, and saves omit it. Merely adding the EssentialsX plugin name to an allowlist is insufficient.

## Website changes

Use the shared `EditorLayout`, buttons and theme. Extract target configuration into an editor definition rather than growing hardcoded fallback chains: display name, defaults by version, schema catalog, launch/sync command and optional capabilities. Both file and token editors consume it. The current manual editor otherwise falls through to BetterRTP Addons defaults for a new unknown identity.

The current editor URL is coupled to a catalog plugin row and an allowlist. For the first release, add an explicitly third-party EssentialsX catalog/editor entry with stable key `essentialsx`, and link it from the editor directory. Label BetterEditor as the optional connector. Do not present EssentialsX as our plugin or require hosting its binary. Ensure the browser URL generated by BetterSync resolves the canonical editor route even if public catalog slugs change; add an adapter-provided editor path or stable route resolution rather than relying on mutable slugs equalling schema IDs.

Keep the existing manual defaults/upload/download entry flow. Add target-version selection before choosing defaults or validating an uploaded file. Render the schema's metadata with the improvements identified in the first ticket. Preserve target version through drafts and optional account saves. Existing account revision entitlements stay unchanged; manual editing and sync-command generation remain available without login.

Publish the EssentialsX schema assets from BetterEditor releases. Extend the fetch manifest to import explicitly supported schema revisions and their target-version mappings instead of only one latest schema per plugin. Keep checksum verification and fail on missing artifacts. Ship website support for a schema before releasing a companion that requires it, and retain supported earlier revisions.

## Runtime requirements and verification matrix

Target Java 8 bytecode and Bukkit/Spigot 1.8.8-compatible bridge APIs, following BetterSync. Use the JDK required by the chosen server at runtime; Java 8 bytecode does not mean modern servers run on Java 8. No Folia claim: the selected upstream EssentialsX release excludes it.

First-release adapter/schema baseline: EssentialsX 2.22.0. Compatibility candidates follow that release's documented platform list, not every intervening Minecraft version. Before advertising the broad range, require integration tests on legacy Spigot 1.8.8, intermediate Paper 1.16.5, and modern Paper 1.21.11 and 26.1.2, each with its required JVM, plus parser/transport checks for the claimed matrix. If a combination fails, narrow the release claim explicitly. These are acceptance targets, not completed tests. Older EssentialsX versions need their own manifest entries and verification.

## Constraints passed to configuration round trips

1. `EditorFiles.apply` explicitly allows intervening local file changes. It backs up the current file, then replaces it. Do not describe it as stale-file protection.
2. `EditorSchema.validate(before, after)` only parses the edited configuration; it does not preserve unknown settings. Full-file replacement can erase receiver-specific values, especially for commands generated from manual files.
3. The companion ignores the original baseline returned by redemption and snapshots the receiving file after downloading. Define source-baseline versus receiver-baseline conflict semantics before implementing apply.
4. The owner resolved activation as instructions only. No loaded-state verification is needed: verify persisted bytes and suggest the blueprint command or server restart.
5. The server uses Bukkit's YAML parser while the browser uses `yaml`; verify null, numeric, key and collection behavior across supported runtimes.
6. Limits and lexical checks may reject valid custom configurations even though default YAML passed the earlier audit. Define clear failure/recovery behavior, including sensitive settings, in the next ticket.

## Validation and handoff

Source-traced the complete upload/load/save/redeem path and compared fields with database tables and both clients. No HTTP calls were made to production, no database migration ran, and no server round trip was executed. This investigation resolves the integration architecture and identifies changes; production implementation stays outside the planning map.
