import test from 'node:test';
import assert from 'node:assert/strict';
import { evaluateExpression, compileExpression, evalAst } from '../src/lib/mathEngine.ts';
import { convertUnit, UNIT_CATEGORIES } from '../src/lib/unitEngine.ts';
import {
  applyBitOp,
  formatRadix,
  compoundInterest,
  loanPayment,
  discountCalc,
  matDet,
  matInverse,
  matMul,
  solveQuadratic,
  solveLinearSystem,
  analyzeStats,
  dateDiff,
  addDateInterval,
} from '../src/lib/engines.ts';

test('mathEngine: exact decimal, contextual percent, implicit mul, scientific, mod', () => {
  assert.equal(evaluateExpression('0.1+0.2')?.formatted, '0.3');
  assert.equal(evaluateExpression('100+10%')?.formatted, '110');
  assert.equal(evaluateExpression('200-15%')?.formatted, '170');
  assert.equal(evaluateExpression('2(3+4)')?.formatted, '14');
  assert.equal(evaluateExpression('5!')?.formatted, '120');
  assert.equal(evaluateExpression('10mod3')?.formatted, '1');
  assert.equal(evaluateExpression('log2(8)')?.formatted, '3');
  assert.equal(evaluateExpression('sin(90)', false)?.formatted, '1');
  assert.equal(evaluateExpression('cos(90)', false)?.formatted, '0');
  assert.equal(evaluateExpression('1/0'), null);
  const ast = compileExpression('x^2 - 4');
  assert.equal(evalAst(ast, true, 0, 2), 0);
});

test('unitEngine: all 12 categories round-trip & temperature', () => {
  assert.equal(UNIT_CATEGORIES.length, 12);
  for (const cat of UNIT_CATEGORIES) {
    const fwd = convertUnit(25, cat.id, cat.defaultFrom, cat.defaultTo);
    const back = convertUnit(fwd, cat.id, cat.defaultTo, cat.defaultFrom);
    assert.ok(Math.abs(back - 25) < 1e-6, `round-trip failed for ${cat.id}`);
  }
  assert.ok(Math.abs(convertUnit(-40, 'temperature', 'c', 'f') - -40) < 1e-6);
});

test('programmer, finance, matrix, equations, stats, date', () => {
  assert.equal(formatRadix(255n, 16, 32), 'FF');
  assert.equal(applyBitOp(127n, 1n, '+', 8), -128n);
  assert.equal(applyBitOp(6n, 3n, 'XOR', 32), 5n);

  assert.ok(Math.abs(compoundInterest(1000, 0, 10, 1, 1).finalAmount - 1100) < 1e-6);
  assert.ok(Math.abs(loanPayment(10000, 12, 12).monthlyPayment - 888.49) < 0.01);
  assert.ok(Math.abs(discountCalc(200, 25, 10).finalPrice - 165) < 1e-6);

  const a = [[1, 2], [3, 4]];
  assert.equal(matDet(a), -2);
  const inv = matInverse(a)!;
  const prod = matMul(a, inv);
  assert.ok(Math.abs(prod[0][0] - 1) < 1e-8 && Math.abs(prod[0][1]) < 1e-8);

  const q = solveQuadratic(1, 2, 5);
  assert.ok(q.some((l) => l.includes('-1 + 2i')));

  const sys = solveLinearSystem([[2, 1], [1, -1]], [5, 1])!;
  assert.ok(Math.abs(sys[0] - 2) < 1e-8 && Math.abs(sys[1] - 1) < 1e-8);

  const st = analyzeStats([2, 4, 4, 4, 5, 5, 7, 9])!;
  assert.equal(st.mean, 5);
  assert.equal(st.median, 4.5);
  assert.deepEqual(st.modes, [4]);

  assert.equal(dateDiff('2024-02-01', '2024-03-01')?.totalDays, 29);
  assert.equal(addDateInterval('2026-01-15', true, 0, 0, 0, 15), '2026-01-30');
});
