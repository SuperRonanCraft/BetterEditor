import { test } from 'node:test';
import assert from 'node:assert/strict';
import { generateSchema, build } from './build-catalog.mjs';
import { fileURLToPath } from 'node:url';
test('generation preserves types and comments, and leaves blank shapes for YAML', () => {
  const schema = generateSchema('# Delay\ndelay: 0\nquoted: "004"\nblank:\nlist: [one, two]\n');
  assert.equal(schema.properties.delay.type, 'number');
  assert.equal(schema.properties.delay.description, 'Delay');
  assert.equal(schema.properties.quoted.type, 'string');
  assert.equal(schema.properties.blank.type, undefined);
  assert.equal(schema.properties.blank['x-yamlFallback'], true);
  assert.equal(schema.properties.list.items.type, 'string');
  assert.throws(() => generateSchema('a: 1\na: 2\n'), /Invalid defaults/);
});
test('catalog generation is deterministic and covers pinned defaults', async () => {
  const root = fileURLToPath(new URL('../', import.meta.url));
  const first = await build(root), second = await build(root);
  assert.deepEqual(first, second);
  const editor = first.editors[0];
  assert.equal(editor.id, 'bettereditor-essentialsx');
  assert.equal(Object.keys(editor.profiles[0].schema.properties).length, 156);
  assert.equal(editor.profiles[0].schema['x-bettersync'].plugin, editor.id);
});

test('authored metadata wins over comments and can omit imported comments', () => {
  const metadata = { '["delay"]': { title: 'Teleport delay', description: 'Wait before teleporting.' } };
  assert.equal(generateSchema('# Old comments\ndelay: 0\n', '1.1', metadata).properties.delay.description, 'Wait before teleporting.');
  assert.equal(generateSchema('# Header\ndelay: 0\n', '1.1', {}, false).properties.delay.description, undefined);
});

test('current EssentialsX profile has complete authored help and typed empty collections', async () => {
  const catalog = await build(fileURLToPath(new URL('../', import.meta.url)));
  const editor = catalog.editors[0];
  const current = editor.profiles.find(p => p.schemaVersion === editor.defaultProfile);
  assert.equal(current.schemaVersion, '2.22.0-r2');
  function check(schema, path = []) {
    for (const [key, child] of Object.entries(schema.properties ?? {})) {
      assert.ok(child.title && child.description, [...path, key].join('.'));
      assert.ok(!child.description.includes('####'), key);
      if (!path.length) assert.ok(child['x-section'], key);
      check(child, [...path, key]);
    }
  }
  check(current.schema);
  assert.equal(current.schema.properties['nick-blacklist']['x-emptyType'], 'array');
  assert.equal(current.schema.properties['command-costs'].additionalProperties.type, 'number');
  assert.ok(editor.profiles.some(p => p.schemaVersion === '2.22.0-r1'), 'Existing sessions remain supported');
});

test('YAML 1.1 booleans match SnakeYAML without consuming y/n names', () => {
  const schema = generateSchema('y: 70\nname: n\nflag: yes\n');
  assert.equal(schema.properties.y.type, 'number');
  assert.equal(schema.properties.name.type, 'string');
  assert.equal(schema.properties.flag.type, 'boolean');
});
