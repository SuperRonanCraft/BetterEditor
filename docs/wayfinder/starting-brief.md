# BetterEditor — starting brief

Restarted on 2026-12-11. Initial charting is complete; this brief records the product direction, not a completed implementation specification. See the [planning map](issues/00-bettereditor-map.md).

## Direction

Build an online configuration editor for existing Minecraft plugins, with a companion server plugin that opens an editing session and applies the resulting configuration through a server command. Minecentral hosts the editor. The target plugin continues to own gameplay behavior.

## Confirmed initial scope

- Start with EssentialsX's main `config.yml` only; kits and messages are outside the first release.
- Follow the existing schema-driven editor approach: produce an editor schema file and let Minecentral render controls from that schema.
- Do not curate a fixed subset of supported settings or build a bespoke EssentialsX form. The schema defines the exposed settings and their controls.
- Fields without a suitable generated control remain editable through the YAML view, as in existing editors.
- Generate the schema ahead of time from EssentialsX's default `config.yml`. The server's actual configuration supplies the values being edited.
- BetterEditor is recommended but optional. Users can open the website editor, upload their configuration, and download the edited file without installing the companion plugin, consistent with the other Minecentral editors.
- Before a server apply, automatically back up the current config both inside BetterEditor's folder and beside the target plugin's config, using numbered names such as `config-1.yml`. Keep every backup for now; no automatic pruning.
- Apply only saves the file: never automatically reload a plugin or restart the server. Each plugin has a versioned command blueprint that suggests its built-in reload command or a server restart; see [activation blueprint](assets/activation-blueprint.md).
- Preserve settings absent from the schema in the source document being edited. Apply overwrites the server file without detecting intervening changes; server-only additions or edits may be replaced and are captured in the pre-write backups.
- Research defines pinned schemas, explicit compatibility mappings and metadata for ambiguous fields. Final review and parser selection are complete; see the [implementation specification](assets/first-release-specification.md).

## Proposed first workflow

1. A server administrator opens a temporary editing session from the server.
2. Minecentral presents an editor for the supported configuration.
3. The administrator saves and runs an explicit apply command on the server.
4. The companion validates and backs up the configuration before writing it, with clear instructions on when changes take effect.

One companion plugin with adapters for supported third-party plugins is the proposed architecture. Research identifies BetterSync reuse through explicit target adapters and a save-only apply path; it is not compatible unchanged.

## Proposed planning destination

An implementation-ready specification for the first supported editor and its complete server-to-browser-to-server round trip, including acceptance checks.

## Investigation areas

- How can the default configuration reliably produce field types, descriptions, and defaults, and where is supplemental metadata necessary?
- How much of the existing schema format, rendering, and release pipeline can be reused for a third-party plugin?
- How should supported plugin versions, unknown settings, comments, and sensitive values be handled?
- How will temporary sessions, validation, stale-file detection, backups, and applying changes work with the existing Minecentral editor infrastructure?

The active map now tracks these investigations. Technical details remain open until their tickets are resolved.

## Previous idea

The BetterHooks webhook plan is [archived](../archive/betterhooks/README.md). Its requirements and outstanding tickets do not apply to this project.
