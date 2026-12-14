# BetterEditor first release — review draft

Status: planning complete. Product requirements were reviewed with the owner; command names are implementation defaults. This is an implementation specification, not a claim of implemented support or deployment approval.

## Owner/editor catalog structure — confirmed during implementation

All third-party editors belong to BetterEditor, not independent plugin catalog entries. BetterEditor publishes one versioned catalog with an editor array; each editor owns its profiles, schema, defaults, target identity, permissions and command/activation blueprints. Minecentral discovers pages at build time through a generic owner/target route. No hardcoded website registration or database row is needed for each target. This supersedes the earlier proposal for an independent EssentialsX catalog entry.

Implementation uses `/plugins/bettereditor/editor` and `/plugins/bettereditor/editor/essentialsx`. Stable payload identity is `bettereditor-essentialsx`, keeping the owner namespace distinct from existing single-plugin editors. Profiles carry explicit target-version mappings; stored schema revisions select those mappings. Adding a compatible target requires BetterEditor catalog/defaults changes, publishing its release artifact, and rebuilding the website.

## Outcome

Server owners edit EssentialsX's main `config.yml` through Minecentral's existing editor experience. BetterEditor is the optional companion for opening a temporary editor link and saving the edited file back to the server. EssentialsX remains responsible for gameplay and activation of its settings.

## Confirmed product requirements

- Generate an editor schema from upstream defaults; the schema determines fields and controls. No handpicked collection of supported settings and no bespoke EssentialsX form.
- Start with main `config.yml`; other plugins and separate kits/messages files come later.
- Support defaults, manual file upload and file download without installing BetterEditor.
- Preserve settings absent from the schema in the document being edited. Apply overwrites the server file without detecting intervening changes; both backups capture the current server file before replacement.
- Before a server write, retain numbered pre-write backups both in BetterEditor's folder and beside the target configuration. Keep every backup; never overwrite or automatically prune them.
- Save only. Never reload a plugin, execute its reload command or restart the server. A per-plugin/version command blueprint suggests the built-in reload command or a restart, including restart-sensitive settings.

## Proposed user journeys

### Website only

Select EssentialsX and its supported version, then start from defaults or upload the current config. Edit using schema-generated controls and existing YAML tools. Download the resulting config. Installation and activation remain manual; BetterEditor cannot create server-side backups for a browser-only download.

### Companion

Run `/bettereditor essentials editor`, follow the temporary link, edit and save. Run `/bettereditor essentials editorsync <token>` on the server. The companion checks compatibility and the candidate, creates both backups, saves atomically, verifies the file and prints activation instructions. Example: “Configuration saved. To activate changes, run /essentials reload.”

These command names are proposed defaults. Suggested permission is `bettereditor.essentials`, operator by default, with console supported. Existing temporary lifetimes remain 24 hours for uploads and 15 minutes for single-use apply commands. Login is not required for basic editing or command generation.

## Implementation decisions from research

- One companion with target adapters; first target ID `essentialsx`, installed Bukkit plugin name `Essentials`.
- Extend BetterSync with explicit target file/version selection and a real save-only result. Existing consumers retain their behavior.
- Reuse Minecentral's protocol-4 endpoints and shared EditorLayout. Carry target version separately from schema revision through tokens, drafts and optional saved revisions.
- Pin upstream defaults, generator/metadata revisions and checksums. Produce every active path; metadata resolves blank values, dynamic maps and optional commented settings. Do not guess ranges or enums from sample values.
- Versioned schema/blueprint manifests determine supported mappings. First investigated target is EssentialsX 2.22.0; this is not certification of a runtime matrix.
- Backups: `BetterEditor/backups/essentialsx/config-N.yml` and the target data folder's `config-N.yml`, with both copies completed before replacement. Partial backup/write attempts retain any completed backups.
- Browser edits preserve the YAML document's unknown values and retained comments; exact whitespace preservation is not promised. Server validation independently enforces unchanged unknown fields.

## Final implementation choices

Fields without a generated control remain editable through YAML. Use the proposed command names above as implementation defaults. Apply overwrites without detecting intervening changes, and activation remains manual.

Use the [selected parser and conformance plan](parser-selection.md): shaded SnakeYAML 2.6 node composition and adapter-scoped YAML 1.1 parsing on the website. Explicit duplicate/event/node validation is required. The dependency choice is settled; full parser and server verification belongs to implementation acceptance.

## Implementation sequence

1. Establish a versioned EssentialsX adapter manifest, generated-schema tooling, explicit ambiguity metadata, shared parsing fixtures and preservation validation. Implement the selected parser contract before integrating writes.
2. Extend BetterSync with adapter-owned target identity/path and save-only apply, unconditional overwrite, both numbered backups, atomic replacement and activation suggestions. Verify old clients keep their behavior.
3. Add the EssentialsX editor definition and schema/version catalog to Minecentral, using its shared frame and controls. Complete generic null/optional/dynamic-map controls; retain manual upload/download.
4. Extend temporary payloads and optional revision/draft metadata to preserve target version, then connect the companion round trip. Make additive migrations compatible with existing editors.
5. Run end-to-end and failure acceptance checks, document actual tested support, publish schema/website support before a companion release requiring it. Production release/deployment is separate from this planning effort.

## Acceptance checks

| Scenario | Required result |
| --- | --- |
| Default schema regeneration | Deterministic artifact and pinned provenance; every active path accounted for |
| Manual editing | Works without companion/login; download includes edits and unchanged unknown settings |
| Version mismatch | Clear rejection before writing; no silent fallback to another schema |
| Server apply | Both identical pre-write backups exist, file matches candidate, no automatic activation |
| Backup numbering | Existing files never overwritten; gaps allowed; all backups retained |
| Either backup fails | Live config unchanged; completed recovery files retained |
| Intervening server edit | Apply still overwrites without conflict detection; both backups contain the current pre-write snapshot |
| Unknown nested values | Preserve value, type and presence; reject destructive parent edits |
| YAML variations | Website and server agree on duplicates, nulls, quoted numbers, dotted keys and unsupported syntax |
| Expired/consumed token | No write; clear recovery to generate another command |
| Permission/target changes | Rechecked before write; no write if invalid |
| Activation blueprint | Correct reload suggestion or restart instruction; no dispatch, reload API or RUN_COMMAND action |
| Failure after backup | Backups retained; truthful status; no automatic stale rollback |
| Existing editors | Their schemas, commands, sessions and account entitlements continue to work |

Parser probes so far cover only synthetic browser-side cases. Runtime integration tests and actual multi-version server support remain unverified.

## Evidence

- [Schema investigation](schema-generation-research.md)
- [Integration investigation](editor-integration-research.md)
- [Round-trip investigation](config-round-trip-research.md)
- [Confirmed activation blueprint](activation-blueprint.md)
