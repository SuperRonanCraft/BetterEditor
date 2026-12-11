# Parser selection and conformance plan

Select `org.yaml:snakeyaml:2.6`, shaded and relocated into the companion's private namespace. This is an explicitly pinned investigated version, not a claim that it is the latest release. Use its node composition API rather than constructing arbitrary Java objects or Bukkit ConfigurationSections. Preserve the original candidate text for writing; this parser is for validation and comparison, not reserialization.

The locally cached Maven artifact declares Java 8 source/target/release. `javap` confirms the Yaml class has major version 52. The research probe compiled with `javac --release 8` and ran on Java 21; an actual Java 8 runtime test is still an implementation acceptance requirement.

Artifact SHA-256: `c8f7a98e7394adda02f6317249710e4d1b4c7a25aa8c7eace0c2eea52eb8bf85`.

Evidence: [LoaderOptions API](https://javadoc.io/static/org.yaml/snakeyaml/2.6/org/yaml/snakeyaml/LoaderOptions.html), inspected Maven POM and bytecode, and the local [ParserProbe](ParserProbe.java). Compile that probe with the selected JAR on the classpath and run it with the upstream config path as its optional argument.

The probe preserved missing-versus-null distinction, quoted numeric text, literal dotted keys and comments. It composed all 156 top-level keys in the pinned EssentialsX defaults. Crucially, compose retained duplicate keys despite disabling duplicates in LoaderOptions; duplicate detection must be implemented in the node walker. Do not assume constructor-time validation protects composition-only code.

Use YAML 1.1 resolution for this EssentialsX adapter in both browser and companion. The browser's installed `yaml` package supports explicit `version: '1.1'`; a matching probe passed for defaults and representative values. This must be an adapter-scoped parse option, not a silent global change to existing editors. Include schema generation, document edits and all server-side website validation in that choice.

Implementation must scan events and nodes before accepting a document: reject aliases (including scalar aliases), anchors, custom/unsupported tags, complex keys, merge keys, duplicates and multiple documents. Permit only the supported scalar/map/sequence tags; treat timestamps and unsupported numeric forms consistently, rejecting rather than changing meaning. Reject a `%YAML` directive selecting another dialect for this adapter. Use literal string mapping keys and explicit presence records, not dotted configuration paths. Normalize supported numbers and boolean/null values consistently for type checks without changing original text.

Keep byte, depth and list limits before/while parsing. Set bounded LoaderOptions, then enforce node-walk limits too. Zero max aliases for collections alone is not sufficient to prohibit all aliases. The probe is not a complete hardened parser implementation.

Shared conformance fixtures must cover nested unknowns, null/missing, dotted keys, quoted numeric text, YAML 1.1 boolean tokens, leading-zero/hex/scientific numbers, nonfinite numbers, duplicate keys, aliases/anchors, tags, merge keys, extra documents and size/depth limits. Exercise them in Java and the browser/website parser and compare acceptance plus canonical typed trees. On a mismatch, fix the adapter or explicitly reject that form; do not bypass checks. After validation, write the submitted candidate bytes without serialization.

Keep both numbered backup copies and unconditional-overwrite behavior unchanged; parser comparison concerns source-document preservation, never detection of intervening receiver edits.
