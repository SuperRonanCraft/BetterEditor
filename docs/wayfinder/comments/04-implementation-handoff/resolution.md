# Resolution: Agree the first-release specification and acceptance checks

The owner confirmed YAML fallback, unconditional overwrite without change detection, two numbered backups with no pruning, and manual activation through per-plugin command blueprints. Use existing-style command names as implementation defaults.

The [first-release specification](../../assets/first-release-specification.md) records the agreed behavior, implementation sequence and acceptance checks. The [parser investigation](../../assets/parser-selection.md) selects a concrete dependency and documents probes and remaining implementation tests. No production implementation or server certification was performed.

The planning route is clear; hand off to implementation. Do not interpret completed planning as successful runtime validation.
