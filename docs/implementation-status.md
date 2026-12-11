# First implementation status

Implemented locally on 2026-12-11 across BetterEditor, BetterSync and Minecentral. No commits, releases or deployments were performed.

- BetterEditor owns a multi-editor catalog, pinned upstream defaults, deterministic schema generation and release asset workflow.
- Minecentral imports and validates catalogs at build time, discovers grouped routes, profiles, schemas and commands without per-target source edits or database catalog rows, and retains existing editors.
- The companion reads the same catalog, opens temporary uploads, redeems saved configurations, validates source-document preservation, overwrites without conflict detection, makes both numbered backups and suggests manual activation.
- BetterSync's new save-only helper and public transport support the companion; existing clients keep their behavior. Backup files inherit source POSIX permissions where supported.

Verification: generator tests, companion parser/schema tests, BetterSync tests including numbered backups and failure protection, targeted website/token/config-library regressions, typechecking, lint, offline catalog/schema checks and the optimized Next build passed. The build used local placeholder auth/database configuration because real Discord credentials are absent. HTTP smoke checks passed for the owner and target pages; an unknown target rendered Next's documented streamed not-found boundary. This is not browser interaction coverage or live Minecraft validation.

The generated catalog was imported through explicit local-development mode. Normal remote catalog builds require the first matching release asset to be published. BetterEditor currently packages the locally installed BetterSync 2.1.0-SNAPSHOT; publish a compatible immutable library release and update that dependency before a production release. The remote and Minecentral catalog source now point to SuperRonanCraft/BetterEditor after the repository rename.

Remaining release acceptance: exercise player/console uploads and sync on actual supported Minecraft versions; permission revocation/target-disable behavior; both-location failure scenarios on actual server filesystems; confirm restart/reload suggestions. No runtime compatibility claim is made from unit tests alone.
