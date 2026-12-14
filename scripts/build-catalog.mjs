import { readFile, writeFile, mkdir } from 'node:fs/promises';
import { createHash } from 'node:crypto';
import { fileURLToPath } from 'node:url';
import { resolve, relative } from 'node:path';
import { parseDocument, isMap, isSeq, isScalar } from 'yaml';
export function generateSchema(text, yamlVersion = '1.1', overrides = {}, includeComments = true) {
  const doc = parseDocument(text, { version: yamlVersion, uniqueKeys: true,
    // Match SnakeYAML: bare y/n remain strings (notably location coordinates).
    customTags: yamlVersion === '1.1' ? tags => tags.map(tag => tag.tag === 'tag:yaml.org,2002:bool'
      ? { ...tag, test: tag.test.test('true') ? /^(?:yes|Yes|YES|true|True|TRUE|on|On|ON)$/ : /^(?:no|No|NO|false|False|FALSE|off|Off|OFF)$/ } : tag) : undefined });
  if (doc.errors.length || doc.warnings.length) throw new Error('Invalid defaults: ' + [...doc.errors, ...doc.warnings].join('; '));
  doc.toJS({ maxAliasCount: 0 });
  function schema(node, path = []) {
    let value;
    if (isMap(node)) {
      const properties = Object.fromEntries(node.items.map(pair => {
        if (!isScalar(pair.key) || typeof pair.key.value !== 'string') throw new Error('Defaults need string mapping keys');
        const child = schema(pair.value, [...path, pair.key.value]);
        if (includeComments && pair.key.commentBefore && child.description === undefined) child.description = pair.key.commentBefore.trim();
        return [pair.key.value, child];
      }));
      value = { type: 'object', properties, additionalProperties: true };
    } else if (isSeq(node)) {
      const shapes = node.items.map((item, i) => schema(item, [...path, i]));
      const types = new Set(shapes.map(item => JSON.stringify(item.type)));
      value = { type: 'array', items: types.size === 1 ? shapes[0] : {}, default: node.toJSON() };
      if (!shapes.length || types.size !== 1 || shapes.some(s => s.type === 'object' || s.type === 'array')) {
        value.items = {}; value['x-yamlFallback'] = true;
      }
    } else if (isScalar(node) && node.value !== null) {
      if (!['number', 'boolean', 'string'].includes(typeof node.value)) throw new Error('Unsupported scalar');
      value = { type: typeof node.value, default: node.value };
    } else value = { default: null, 'x-yamlFallback': true };
    return { ...value, ...overrides[JSON.stringify(path)] };
  }
  return schema(doc.contents);
}
export async function build(root) {
  const source = JSON.parse(await readFile(resolve(root, 'editors/catalog.json'), 'utf8'));
  const catalog = structuredClone(source);
  for (const editor of catalog.editors) {
    editor.id = `${catalog.owner.id}-${editor.slug}`;
    for (const profile of editor.profiles) {
      const file = resolve(root, profile.defaultsFile);
      if (relative(root, file).startsWith('..')) throw new Error('Defaults must be inside the project');
      const bytes = await readFile(file);
      const hash = createHash('sha256').update(bytes).digest('hex');
      if (profile.source?.configSha256 && hash !== profile.source.configSha256) throw new Error('Upstream defaults checksum mismatch');
      profile.defaults = bytes.toString('utf8').replaceAll('${full.version}', profile.targetVersions[0]);
      let metadata = profile.overrides ?? {};
      if (profile.metadataFile) {
        const metadataPath = resolve(root, profile.metadataFile);
        if (relative(root, metadataPath).startsWith('..')) throw new Error('Metadata must be inside the project');
        metadata = { ...metadata, ...JSON.parse(await readFile(metadataPath, 'utf8')) };
      }
      profile.schema = editor.format && editor.format !== 'yaml' ? { type: 'string', title: editor.fileLabel, description: editor.description, default: profile.defaults } : generateSchema(profile.defaults, profile.yamlVersion, metadata, profile.includeComments ?? true);
      profile.schema['x-bettersync'] = { format: 1, plugin: editor.id, schemaVersion: profile.schemaVersion, displayName: editor.name };
      delete profile.defaultsFile; delete profile.overrides; delete profile.metadataFile; delete profile.includeComments;
    }
  }
  await mkdir(resolve(root, 'dist'), { recursive: true });
  await writeFile(resolve(root, `dist/${catalog.owner.id}.editors.json`), JSON.stringify(catalog, null, 2) + '\n');
  return catalog;
}
if (process.argv[1] === fileURLToPath(import.meta.url)) {
  const root = fileURLToPath(new URL('../', import.meta.url));
  const catalog = await build(root);
  console.log(`Generated ${catalog.editors.length} editor(s) for ${catalog.owner.name}.`);
}
