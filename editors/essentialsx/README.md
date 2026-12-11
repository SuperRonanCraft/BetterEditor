# EssentialsX defaults

Vendored unchanged from EssentialsX 2.22.0, commit 100f575293afff1c2bc8e1468ce1cffc153319fc, Essentials/src/main/resources/config.yml. Source and checksum are pinned in ../catalog.json.

Upstream: https://github.com/EssentialsX/Essentials . Retain the accompanying upstream license. This is third-party configuration data; BetterEditor does not claim authorship of EssentialsX.

Blank values have no inferable non-null type. The generator marks them for YAML fallback rather than inventing a type. Metadata overrides can add an explicit schema for any path without adding website code.

## Authored editor metadata

`metadata.json` supplies titles, concise help, sections and explicit types for the
current `2.22.0-r2` profile. Keys are JSON-encoded YAML paths. Upstream defaults
remain unchanged; their comments are retained in downloaded YAML but are not used
as help text in this profile. Edit metadata, rebuild the catalog and publish it to
update the website without introducing target-specific UI code.

`x-section` groups top-level settings without changing YAML structure.
`x-emptyType` gives a blank value a form control without changing it until the
user edits it. `x-editor.collection: map` enables named entry creation/removal.
`x-yamlFallback` keeps multi-format settings editable as a local YAML field.
The older r1 profile remains available for existing sessions. The current profile
is listed first so the companion selects it for new sessions on the same version.
