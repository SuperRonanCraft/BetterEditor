# Define safe configuration round trips

Research completed 2026-12-11. This document specifies implementation behavior; it does not claim a working server integration. The dual backup locations and unlimited retention are confirmed user requirements. The owner confirmed unconditional overwrite without detecting intervening server changes. Activation instructions were subsequently confirmed by the owner: no automatic reload.

## Backup contract — confirmed requirement

Before replacing EssentialsX's config, save identical copies of the exact current bytes to both locations:

- `plugins/BetterEditor/backups/essentialsx/config-N.yml`
- `<Essentials data folder>/config-N.yml` (normally `plugins/Essentials/config-N.yml`).

Start N at 1. Choose a number above all existing numbered backups in either location and any persisted allocation counter. Reserve files with create-new semantics; never overwrite an existing name or renumber older files. A collision or concurrent allocation retries at a higher number. Keep every backup, with no automatic deletion. A missing copy or incomplete attempt may leave a numbering gap, which is acceptable.

Both copies contain the pre-apply configuration, not the edited candidate. Write and close both copies, check their length and checksum against the snapshot, and flush files before live replacement where supported. If either backup fails, leave the live config untouched and report the failure. Keep a successfully written copy even if its partner fails; do not delete useful recovery material. A pair of files in different directories is not a filesystem transaction: crashes may leave a partial pair. The live file must not be deliberately replaced before both copies are verified.

Keep backup permissions no broader than the original where supported. Local backups stay local and are not uploaded to Minecentral. An optional local operation manifest can record the number, paths, hashes, time and result without recording tokens or config contents. Report both backup paths to the administrator. Two folders on one disk provide convenience, not off-server disaster recovery.

Do not create backups for an upload, download, failed validation, token rejection. Once an apply reaches the backup stage, retain those backups even if the subsequent write fails. Full disk blocks the change rather than silently disabling backups.

## Overwrite behavior — confirmed requirement

Apply overwrites the receiving configuration without detecting whether it changed since editing began. Do not compare the live file with the editor baseline, reject conflicts, merge changes, require a fresh session after apply, or add a confirmation specifically for intervening edits.

The original document remains useful for preserving unknown fields during editing and for existing upload refresh checks; it is not a server write precondition. Manual/default configurations can generate apply commands for a compatible target even when its current file differs.

Read the current server file solely to create both pre-write backups. Capture one snapshot and write identical bytes to both locations. Receiver-only settings or changes made after the editing session started may be replaced; the owner's later overwrite instruction supersedes preservation of such intervening receiver changes. Unknown settings in the document being edited still remain unchanged.

## Preservation and serialization

Use the browser YAML syntax tree for form edits; do not recreate the file from generated defaults or serialize a plain JavaScript object. Keep unknown keys and values, comments on retained nodes, key order and explicit nulls. Changes may normalize whitespace or quoting: promise preserved meaning/comments, not byte-identical output for the entire edited file.

Define a schema-owned path as an explicitly declared property or a dynamic property accepted by an explicit typed `additionalProperties` schema. A permissive boolean `additionalProperties` does not make every unknown field editable. Before offering sync or a validated download, compare unknown subtrees in original versus edited content, including their existence and type. Reject additions, removal or modifications of unknown settings. Parent removal must not erase unknown descendants. Arrays containing unknown structured fields cannot be reordered or removed unless preservation can be verified; reject ambiguous transformations in v1.

Apply this validation to raw-YAML edits as well as generated controls. Users may recover unvalidated text as an explicitly raw download, but it is not an approved apply candidate. Schema-owned fields may be added/removed only according to their declared optional/collection behavior. Do not materialize all defaults into older server files automatically.

On the server, validate the original and candidate independently, and repeat unknown-value preservation checks rather than trusting the website. Write the candidate text unchanged; never run it through Bukkit's serializer before writing. Do not compare unknown fields against the receiving file: preservation checks apply to the source document and its edited candidate.

The current BetterSync parser normalizes into Bukkit configuration structures. This is insufficient proof that missing keys, explicit nulls, dotted keys and comments survive. Implement a raw YAML node inspection path with duplicate detection and presence/type distinctions for preservation checks, using a Java-8-compatible pinned safe parser rather than Bukkit object construction. Its dependency/version selection and conformance fixtures are implementation tasks; no library is selected by this research. Retain bounded parsing and reject unsupported structures clearly. Never use absent/null equivalence to bypass preservation.

## Validation boundaries

Retain current limits initially: 128 KiB UTF-8 config, at most 4,000 lines, bounded nesting and at most 1,000 list entries. Reject duplicate mapping keys, aliases, custom tags and Bukkit object-deserialization constructs. Existing lexical checks also reject some otherwise valid text; align website and companion acceptance with shared fixtures and report unsupported YAML without altering it.

Keep scalar keys as strings where the target expects names, preserve quoted numeric strings, and test YAML 1.1 versus 1.2 booleans and numeric representations. Reject inconsistent interpretation between validators instead of guessing. Reject non-finite numbers and complex keys. Distinguish structural/type validity from Essentials semantic validity; passing schema validation does not prove command strings, permission names or combinations of settings work.

## Sensitive data and transmission

The user explicitly opens an upload session; do not periodically upload configs or other plugin files. The current protocol sends the whole selected file, including comments and unknown settings. Do not imply automatic secret removal. The pinned default file did not reveal dedicated password/token fields in a keyword audit, but customized strings or unknown settings can still contain secrets.

For v1, clearly describe the file upload in the editor connection instructions and retain private short-lived tokens, no-store responses, bounded retention and no content/token logging. Manual local upload/download requires no config upload to the service unless the user chooses sync or account saving. Do not add heuristic redaction: placeholders could overwrite real settings. Future adapters with known credential fields require a deliberate redacted projection/local-merge design before being enabled; generic secret detection is not claimed.

## Ordered server apply

1. Check BetterEditor permission, enabled target, actual target version and supported schema. Fetch and validate the single-use payload; recheck identity/version after download.
2. Parse bounded original/candidate documents; verify schema types and unchanged unknown fields. Do not compare the candidate or original with the live file to detect intervening edits.
3. Serialize applies for this target within BetterEditor. Prepare the candidate in a temporary file beside the live config. Capture the current bytes and create/verify both numbered backups.
4. Recheck recipient permission, target availability/version, expiry immediately before replacement. A failed permission, target/version or expiry check aborts without replacing; retain completed backups.
5. Atomically replace the live file on the same filesystem, failing if atomic replacement is unsupported. Verify persisted bytes equal the candidate. Never fall back to truncating the live file in place.
6. Report verified saved status and both backup paths. Render the adapter's activation instructions. Do not execute any reload, restart or activation action.

A lock serializes BetterEditor applies for a target. External writers are not coordinated and are not monitored for conflicts. Backups represent the bytes captured immediately before replacement, not a guarantee against simultaneous external writes. Never automatically restore a backup after a later failure.

A token may already be consumed when local validation or writing fails. Give the existing recovery instruction to save again for a new command; do not replay consumed capabilities automatically.

## Activation and failure reporting

The owner superseded the earlier reload proposal: **never automatically reload any target plugin**. Follow the [activation blueprint](activation-blueprint.md), which supplies a fixed built-in reload command suggestion or a restart instruction for each supported target/version. Changed restart-sensitive settings select restart instructions even if the plugin normally offers reload.

After writing, verify persisted bytes and report “Configuration saved,” with backup paths and the manual next step. Never report loaded-state verification, reload success or active runtime settings. Do not invoke Essentials reload APIs, dispatch commands, stop/restart the server or provide an execute-on-click action.

File-write failure remains an apply error. The administrator's later reload/restart is outside the transaction and is not monitored or rolled back by BetterEditor. Backups remain available for explicit manual recovery. A restore-command UI is outside this first implementation unless added at handoff.

## Evidence and checks

Source: Minecentral `src/lib/editor/document.ts` mutates YAML nodes; `tokens.ts` carries original but does not enforce receiver-baseline equality. BetterSync `EditorSchema.validate` parses only the edited file; `EditorFiles.apply` intentionally permits intervening writes and makes only one backup. These require extension, not merely configuration.

Upstream sources pinned to EssentialsX 2.22.0:

- [Configuration loader](https://github.com/EssentialsX/Essentials/blob/100f575293afff1c2bc8e1468ce1cffc153319fc/Essentials/src/main/java/com/earth2me/essentials/config/EssentialsConfiguration.java): load error and pending-write behavior.
- [Default configuration](https://github.com/EssentialsX/Essentials/blob/100f575293afff1c2bc8e1468ce1cffc153319fc/Essentials/src/main/resources/config.yml): reload instructions and restart-sensitive settings.
- [Integration research](editor-integration-research.md): API/lifecycle evidence and protocol constraints.

The [browser parser probe](audit-round-trip.mjs) passed scalar editing with preserved unknown nested values/comments, quoted numeric strings and nulls, duplicate detection and byte-baseline change detection. This is a synthetic research probe, not the finished preservation validator or a server test.

Implementation acceptance must cover both backup failures separately, occupied numbering, gaps, full disk, write failure, concurrent apply, successful overwrite after intervening edits without conflict detection, unknown nested/null fields, manually uploaded configs, absence of reload/command dispatch, command suggestions, restart-sensitive settings, token consumption on failure and permission/target changes. No live server or production data was changed during this investigation.
