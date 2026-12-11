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
