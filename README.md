# BetterEditor

One Minecraft companion plugin with multiple Minecentral configuration editors. The first target is EssentialsX 2.22.0's main config.yml. The catalog owns the target schemas, defaults, permissions, command blueprints and activation instructions; Minecentral generates editor pages at build time.

## Build locally

Requires Node 22+, npm and a JDK for Maven (output targets Java 8).

```sh
npm ci
npm test
npm run build
./mvnw verify
```

The companion currently uses the unpublished BetterSync `2.1.0-SNAPSHOT` integration. For this development workspace, build/install `/config/BetterSync` first with `./mvnw install`. CI builds BetterSync from the immutable commit pinned in the workflow. This development dependency is not available from a public repository yet.

Output: `target/BetterEditor-0.1.0-SNAPSHOT.jar`. Tests/builds do not constitute live Minecraft compatibility testing.

## Server use

Install the JAR alongside the supported EssentialsX version. The default website is https://www.minecentral.net; for development, set `website` in BetterEditor's config.yml to your test website.

- `/bettereditor essentials editor` opens a private temporary editor session.
- `/bettereditor essentials editorsync <token>` saves an edited config.
- Operators, `bettereditor.*`, or `bettereditor.essentials` may use the Essentials editor.

Apply overwrites the current file without checking for intervening edits. It first saves identical numbered backups in `BetterEditor/backups/essentialsx/` and beside Essentials' config.yml. Both backups must succeed, all backups are retained, and the write is atomic. It never reloads a plugin or restarts the server. Follow the suggested reload command or restart instruction yourself.

## Add or update an editor

Edit `editors/catalog.json`, add pinned default YAML and its upstream attribution/license, then build. An editor's profiles define explicit supported target versions, schema version, YAML dialect, defaults source and activation blueprint. Optional `overrides` are keyed by JSON-encoded path arrays and supplement generated metadata. Blank/ambiguous fields use YAML fallback; existing controls are generic.

The build produces one `dist/bettereditor.editors.json` asset. The release workflow tests and packages this catalog alongside the shaded JAR. Minecentral registers this repository once and discovers all included editors when rebuilt. Existing single-plugin editors are unaffected. Never change an existing schema revision's meaning; increment the revision and retain profiles required by supported companion releases.

The companion supports catalog-owned YAML 1.1 files, text pages and UTF-8 properties overrides. File entries use `parent`, `fileSlug`, `fileLabel` and `category` metadata to share one plugin page with seamless file switching. Each file has its own identity, commands, revisions and community configs. Adding a compatible target or file requires catalog/defaults changes only. The generic companion discovers installed target plugins at command time.

## Website development

From Minecentral:

```sh
EDITOR_CATALOG_DIR=/config/BetterEditor/dist pnpm editor:catalogs
pnpm editor:catalogs:check
```

Pages: `/plugins/bettereditor/editor` and `/plugins/bettereditor/editor/essentialsx`.

Repository: https://github.com/SuperRonanCraft/BetterEditor. On main, set the project version in pom.xml to a new X.Y.Z and push to publish both assets together as vX.Y.Z. The plugin descriptor inherits the Maven version. Snapshot and existing versions build without publishing. Use Run workflow on main to retry a failed build. Avoid publishing empty releases manually because MineCentral imports the JAR on publication. Before production use, install a compatible BetterEditor build, rebuild/deploy Minecentral with the matching catalog, and complete live server round-trip testing.

- [Specification](docs/wayfinder/assets/first-release-specification.md)
- [Planning map](docs/wayfinder/issues/00-bettereditor-map.md)
- [Archived BetterHooks planning](docs/archive/betterhooks/README.md)

## EssentialsX files

The catalog covers the five fixed YAML files (`config.yml`, `kits.yml`, `worth.yml`, `custom_items.yml`, `tpr.yml`), five text pages (`motd.txt`, `rules.txt`, `info.txt`, `custom.txt`, `book.txt`), and 48 shipped message override filenames under `messages/`. Message defaults contain only override instructions; missing keys fall back to the configured server locale, then English. Runtime player/world records, arbitrary modular kits and per-player/group text variants are not shared configuration entries.

Main-file commands remain `/bettereditor essentials editor` and `/bettereditor essentials editorsync <token>`. Other files add the catalog file key, for example `/bettereditor essentials kits editor` and `/bettereditor essentials kits editorsync <token>`. File links use `/plugins/bettereditor/editor/essentialsx?file=kits`.

Existing files receive two retained numbered backups using their own stem/extension. An absent optional file can be created; no previous version exists to back up. BetterEditor only suggests activation commands and never reloads the target automatically.
