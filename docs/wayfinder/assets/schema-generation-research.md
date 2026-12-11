# Define schema generation and version compatibility

Research completed 2026-12-11. This is a planning decision, not an implemented generator or a claim of tested server compatibility.

## Finding

Use deterministic generation from a pinned EssentialsX default configuration, plus versioned metadata for cases where defaults cannot establish meaning. Generate every active configuration path, not a handpicked settings list. Minecentral can reuse its schema vocabulary, but the current renderer and publishing pipeline require changes before this is a working EssentialsX editor.

## Evidence and reproducibility

GitHub's latest stable release endpoint returned **2.22.0**, commit `100f575293afff1c2bc8e1468ce1cffc153319fc`. The immutable source and checksum are in [source provenance](essentialsx-source.json).

- [Pinned upstream config](https://github.com/EssentialsX/Essentials/blob/100f575293afff1c2bc8e1468ce1cffc153319fc/Essentials/src/main/resources/config.yml)
- [Pinned upstream runtime requirements](https://github.com/EssentialsX/Essentials/blob/100f575293afff1c2bc8e1468ce1cffc153319fc/README.md)
- [Release and supported platforms](https://github.com/EssentialsX/Essentials/releases/tag/2.22.0)
- Minecentral inspection baseline: `5754444e6ae728107f56d1596ec1558459234a43`, working tree files `src/lib/editor/{schema,document,validation,collections}.ts`, `src/components/config-form-tree.tsx`, `scripts/fetch-editor-schemas.mjs`, and `docs/web-editor.md`.
- BetterSync inspection baseline: `a0328675d615438620e68f31b34a3b3f48696975`, `pom.xml`.

A local probe using Minecentral's installed `yaml` parser found 55,914 bytes, 1,312 lines, 156 top-level keys, 18 mapping nodes, three sequence nodes, and 17 null-valued paths. Parsing reported no errors or warnings. The current lexical rejection guard did not reject these defaults. This is a parsing audit, not an end-to-end editor test. The [audit script](audit-defaults.mjs) reproduces the structural counts and checksum using a downloaded source file.

Null-valued paths: `nick-blacklist`, `item-spawn-blacklist`, `overridden-commands`, `disabled-commands`, `enabledSigns`, `unprotected-sign-names`, `afk-timeout-commands`, `no-god-in-worlds`, `command-cooldowns`, `default-enabled-confirm-commands`, `command-costs`, `chat.group-formats`, `chat.world-aliases`, `protect.alert.on-break`, `protect.blacklist.break`, `protect.blacklist.piston`, `protect.blacklist.dispenser`.

The source also contains disabled settings and examples in comments, including `locale`, `currency-format`, and `spawn-on-join`. A regex cannot safely turn all comment-like mappings into fields: prose also contains colons, and a field may have several alternative examples.

## Generation contract

1. Pin release tag, resolved commit, source path and SHA-256 before generation. Use upstream defaults, never an uploaded server configuration, as the schema source. Keep the original file separately from the schema.
2. Parse a YAML syntax tree, preserving source order and associating comments with their owning key. In this parser, descriptions frequently belong to `pair.key.commentBefore`, not the value. Handle document/collection-leading comments deliberately; do not attach the first child's description to its parent. Remove decorative section borders, retain useful prose, and render it as plain text.
3. Generate strings and booleans from parsed values. Default numeric values to `number`; an integral example is not proof that fractions are forbidden. Use `integer` only when reviewed metadata establishes that restriction. Preserve quoted numeric strings as strings.
4. Recursively generate object properties. Preserve unknown properties; do not infer that sample keys such as home ranks form a closed set. Dynamic maps need metadata for their value schema and generic add/remove/rename controls.
5. Generate sequence item schemas from observed values, with diagnostic review for empty or heterogeneous lists. Do not infer the complete allowed domain from example entries.
6. Null/blank values do not determine the non-null type. Generate a diagnostic and retain the default; add reviewed metadata for supported non-null shapes. Never auto-convert blank values to empty strings or empty lists on upload.
7. Commented-out settings are not active defaults. An explicit metadata entry may expose one as an optional field, without inserting it into the file until the user chooses it. Comment examples must never be activated automatically.
8. Keep descriptions, defaults and structural types separate from semantic policy. Ranges, enums, units, sensitive values, conditional module requirements, and cross-field rules cannot reliably be inferred from YAML alone. Metadata supplements those facts; it does not replace generation with a curated form.
9. Fail schema publication on new unresolved structural ambiguities. The author must add metadata or explicitly classify a path as requiring YAML editing. Record such cases visibly; do not claim every setting has a usable generated control when it does not. Do not require all default fields: existing installations may omit them legitimately.

The [representative schema](essentialsx-schema-example.json) shows existing format compatibility and two cases requiring metadata. It is deliberately incomplete and is not a published schema. Full schema coverage and all ambiguity resolutions are implementation acceptance requirements.

## Existing editor constraints

- `Schema` already supports properties, additionalProperties, items, type unions, defaults, descriptions and enums. `x-bettersync` supplies identity. Separate schema revision from EssentialsX version in a manifest; the sample version string is illustrative.
- `validateShape` checks types, required fields and size/depth limits, not enums or cross-field semantics. Even `additionalProperties: false` does not reject an unknown key through the current validation call, which falls back to an empty schema. Do not treat the current validator as complete JSON Schema validation.
- `ConfigFormTree` traverses actual values, not purely schema properties. It includes plugin-specific collection and world logic; null values fall back to YAML. It does not yet provide a general switch from null to a list/map, dynamic map editing, or a complete schema-first optional-field workflow.
- Unknown values are currently traversed too. BetterEditor's requirement to preserve unknown settings needs explicit form visibility/edit rules rather than assuming the renderer already implements it.
- `document.ts` mutates YAML AST nodes, a useful starting point for preservation. The round-trip ticket must verify the actual preservation guarantees.
- `detectPlugin` does not recognize EssentialsX. The new editor should pass explicit target identity; unknown YAML must not fall through to BetterRTP.
- The current publication script fetches the latest schema release per configured editor and imports only that default version. It cannot yet deliver a version catalog merely by leaving old JSON files on disk.

## Version and release policy

Start the schema research baseline at the verified stable release 2.22.0. This does not declare older releases unsupported forever or claim runtime testing of 2.22.0.

BetterEditor owns the generated EssentialsX schema artifacts. Regeneration runs explicitly when adopting an upstream release; it must not silently replace a supported schema with whatever upstream publishes next. Record generator version, metadata revision, upstream identity, config hash and generated schema hash. Repeating generation with identical inputs must produce identical output.

Keep an explicit mapping from supported EssentialsX releases to immutable schema revisions. Share a revision across releases only after checking defaults and relevant semantics. Do not match arbitrary development builds by stripping suffixes, and do not equate the Minecraft version with the EssentialsX configuration version.

The companion reports the actual target plugin version. Manual users select their target EssentialsX version; a configuration header can suggest a version but cannot prove it. Until an exact or explicitly verified compatible mapping exists, do not issue a supported apply command or silently open another version's guided form. Keep the original file recoverable and explain the mismatch. The final owner review will confirm this user-facing behavior.

## Runtime scope

The pinned EssentialsX README declares Java 8+ and lists server versions from 1.8.8 through 26.1.2. Its release notes prioritize Paper, retain lower-priority Spigot support and exclude Folia. These are upstream claims, not BetterEditor certification. Modern server software imposes its own higher Java requirement.

Local BetterSync targets Java 8 and compiles against Spigot API 1.8.8. That makes a broad-compatibility companion plausible, but does not prove all combinations work. Keep Java 8-compatible companion code as a provisional target; choose the actual supported/tested matrix after the integration investigation. No Java/server restriction applies to manual browser editing itself.

## Handoff

The route to schema generation is clear. Remaining work belongs to existing tickets: integration establishes the bridge and supported runtime matrix; configuration round trips establish preservation and apply behavior; the final owner review agrees the complete specification and user-facing tradeoffs. No production implementation was made in this investigation.
