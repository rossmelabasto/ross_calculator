import test from 'node:test';
import assert from 'node:assert/strict';
import { BUILT_IN, TTL_MS, isFresh, offlineRates, parseCache } from '../src/lib/rates.ts';

const now = 1_800_000_000_000;
const saved = (age: number) => parseCache(JSON.stringify({ ts: now - age, label: 'Fri, 25 Dec 2026', rates: { USD: 1, BOB: 9.5 } }));

test('saved rates skip the network for one day', () => {
  assert.equal(isFresh(saved(TTL_MS - 1), now), true);
  assert.equal(isFresh(saved(TTL_MS), now), false);
  assert.equal(isFresh(null, now), false);
});

test('without connection, saved rates win over the built-in ones even after a day', () => {
  const r = offlineRates(saved(TTL_MS * 30));
  assert.equal(r.rates.BOB, 9.5);
  assert.equal(r.label, 'Fri, 25 Dec 2026');
  assert.equal(offlineRates(null), BUILT_IN);
});

test('broken saved data counts as nothing saved', () => {
  for (const raw of [null, '', '{', 'null', '{"ts":1}', '{"ts":"x","rates":{"USD":1}}', '{"ts":1,"rates":{}}']) assert.equal(parseCache(raw), null);
});
