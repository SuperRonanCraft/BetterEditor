// Research probe, not the production schema generator.
// Usage: node audit-defaults.mjs /path/to/config.yml /path/to/Minecentral/package.json
import fs from 'node:fs';
import { createRequire } from 'node:module';
import { createHash } from 'node:crypto';
const [file, packageJson] = process.argv.slice(2);
if (!file || !packageJson) throw new Error('Supply an upstream config path and the absolute Minecentral package.json path.');
const { parseDocument, isMap, isSeq } = createRequire(packageJson)('yaml');
const bytes = fs.readFileSync(file);
const content = bytes.toString('utf8');
const doc = parseDocument(content, { uniqueKeys: true });
if (doc.errors.length || doc.warnings.length) throw new Error('YAML parse diagnostics: ' + [...doc.errors, ...doc.warnings].join('; '));
const counts = { maps: 0, arrays: 0, scalars: 0, nullPaths: [] };
function walk(node, path = []) {
  if (isMap(node)) {
    counts.maps++;
    for (const pair of node.items) walk(pair.value, [...path, String(pair.key.value)]);
  } else if (isSeq(node)) {
    counts.arrays++;
    node.items.forEach((child, index) => walk(child, [...path, index]));
  } else {
    counts.scalars++;
    if (!node || node.value === null) counts.nullPaths.push(path.join('.'));
  }
}
walk(doc.contents);
console.log(JSON.stringify({ sha256: createHash('sha256').update(bytes).digest('hex'), bytes: bytes.length, lines: content.split('\n').length, topLevelKeys: doc.contents.items.length, ...counts }, null, 2));
