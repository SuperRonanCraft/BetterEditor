// Research probe of the installed browser YAML parser, not the apply implementation.
// node audit-round-trip.mjs /absolute/path/to/Minecentral/package.json
import assert from 'node:assert/strict';
import { createRequire } from 'node:module';
import { createHash } from 'node:crypto';
const { parseDocument } = createRequire(process.argv[2])('yaml');
const source = '# header\nteleport-delay: 0 # delay\n# custom setting\ncustom-extra:\n  quoted: "004"\n  blank:\n  nested: [one, two]\n';
const doc = parseDocument(source);
const before = doc.toJS();
doc.getIn(['teleport-delay'], true).value = 5;
const edited = doc.toString({ lineWidth: 0 });
const after = parseDocument(edited).toJS();
assert.equal(after['teleport-delay'], 5);
assert.deepEqual(after['custom-extra'], before['custom-extra']);
for (const text of ['# header', '# delay', '# custom setting']) assert.ok(edited.includes(text));
assert.equal(after['custom-extra'].quoted, '004');
assert.equal(after['custom-extra'].blank, null);
assert.ok(parseDocument('key: 1\nkey: 2\n', { uniqueKeys: true }).errors.length);
const hash = text => createHash('sha256').update(text).digest('hex');
assert.notEqual(hash(source), hash(source + '# local edit\n'));
console.log('Passed: scalar edit, unknown nested values, comments, quoted numeric string, null, duplicate-key detection, and byte-baseline change detection.');
