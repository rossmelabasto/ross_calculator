// Remaining shared calculation engines (Programmer, Finance, Matrices & Equations, Date, Statistics)

export type WordBits = 64 | 32 | 16 | 8;

export function maskSigned(v: bigint, bits: WordBits): bigint {
  return BigInt.asIntN(bits, v);
}

export function maskUnsigned(v: bigint, bits: WordBits): bigint {
  return BigInt.asUintN(bits, v);
}

function groupRight(s: string, size: number): string {
  if (s.length <= size) return s;
  let out = '';
  let count = 0;
  for (let i = s.length - 1; i >= 0; i--) {
    if (count > 0 && count % size === 0) out = ' ' + out;
    out = s[i] + out;
    count++;
  }
  return out;
}

export function formatRadix(v: bigint, radix: 16 | 10 | 8 | 2, bits: WordBits): string {
  if (radix === 10) return maskSigned(v, bits).toString(10);
  const u = maskUnsigned(v, bits);
  const raw = u.toString(radix).toUpperCase();
  return groupRight(raw, radix === 8 ? 3 : 4);
}

export function applyBitOp(a: bigint, b: bigint, op: string, bits: WordBits): bigint | null {
  const la = maskSigned(a, bits);
  const lb = maskSigned(b, bits);
  const shift = lb & BigInt(bits - 1);
  let res: bigint;
  switch (op) {
    case '+': res = la + lb; break;
    case '-': res = la - lb; break;
    case '*': res = la * lb; break;
    case '/': if (lb === 0n) return null; res = la / lb; break;
    case 'MOD': if (lb === 0n) return null; res = la % lb; break;
    case 'AND': res = la & lb; break;
    case 'OR': res = la | lb; break;
    case 'XOR': res = la ^ lb; break;
    case 'NAND': res = ~(la & lb); break;
    case 'NOR': res = ~(la | lb); break;
    case '<<': res = la << shift; break;
    case '>>': res = la >> shift; break;
    default: return null;
  }
  return maskSigned(res, bits);
}

// --- Finance ---
export function compoundInterest(principal: number, monthly: number, ratePct: number, years: number, n = 12) {
  const p = Math.max(0, principal);
  const c = Math.max(0, monthly);
  const y = Math.max(0, years);
  const r = ratePct / 100;
  const deposited = p + c * 12 * y;
  if (y === 0) return { finalAmount: p, totalDeposited: p, totalInterest: 0 };
  if (r === 0) return { finalAmount: deposited, totalDeposited: deposited, totalInterest: 0 };
  const pFuture = p * Math.pow(1 + r / n, n * y);
  const effMonthly = Math.pow(1 + r / n, n / 12) - 1;
  const months = y * 12;
  const cFuture = effMonthly === 0 ? c * months : c * ((Math.pow(1 + effMonthly, months) - 1) / effMonthly);
  const finalAmount = pFuture + cFuture;
  return { finalAmount, totalDeposited: deposited, totalInterest: finalAmount - deposited };
}

export function loanPayment(amount: number, ratePct: number, months: number) {
  const p = Math.max(0, amount);
  const m = Math.max(1, Math.round(months));
  const r = ratePct / 100 / 12;
  const monthly = r === 0 ? p / m : (p * (r * Math.pow(1 + r, m))) / (Math.pow(1 + r, m) - 1);
  const total = monthly * m;
  return { monthlyPayment: monthly, totalPayment: total, totalInterest: total - p };
}

export function discountCalc(price: number, discountPct: number, taxPct: number) {
  const p = Math.max(0, price);
  const savings = p * (discountPct / 100);
  const sub = Math.max(0, p - savings);
  const tax = sub * (taxPct / 100);
  return { savings, subtotal: sub, tax, finalPrice: sub + tax };
}

// --- Matrices & Equations ---
const MEPS = 1e-10;
const mClean = (v: number) => (Math.abs(v) < MEPS ? 0 : v);
export const fmtMatNum = (v: number) => {
  const c = mClean(v);
  return Number.isInteger(c) ? String(c) : Number(c.toFixed(4)).toString();
};

export function matAdd(a: number[][], b: number[][]): number[][] {
  return a.map((r, i) => r.map((v, j) => mClean(v + b[i][j])));
}

export function matSub(a: number[][], b: number[][]): number[][] {
  return a.map((r, i) => r.map((v, j) => mClean(v - b[i][j])));
}

export function matMul(a: number[][], b: number[][]): number[][] {
  const n = a.length;
  return Array.from({ length: n }, (_, i) =>
    Array.from({ length: n }, (_, j) => {
      let s = 0;
      for (let k = 0; k < n; k++) s += a[i][k] * b[k][j];
      return mClean(s);
    }),
  );
}

export function matTranspose(a: number[][]): number[][] {
  const n = a.length;
  return Array.from({ length: n }, (_, i) => Array.from({ length: n }, (_, j) => a[j][i]));
}

export function matTrace(a: number[][]): number {
  return mClean(a.reduce((acc, row, i) => acc + row[i], 0));
}

export function matDet(a: number[][]): number {
  const n = a.length;
  const m = a.map((r) => [...r]);
  let det = 1;
  for (let col = 0; col < n; col++) {
    let pivot = col;
    for (let r = col + 1; r < n; r++) if (Math.abs(m[r][col]) > Math.abs(m[pivot][col])) pivot = r;
    if (Math.abs(m[pivot][col]) < MEPS) return 0;
    if (pivot !== col) {
      [m[col], m[pivot]] = [m[pivot], m[col]];
      det = -det;
    }
    det *= m[col][col];
    for (let r = col + 1; r < n; r++) {
      const f = m[r][col] / m[col][col];
      for (let k = col; k < n; k++) m[r][k] -= f * m[col][k];
    }
  }
  return mClean(det);
}

export function matInverse(a: number[][]): number[][] | null {
  const n = a.length;
  const aug = a.map((r, i) => [...r, ...Array.from({ length: n }, (_, j) => (i === j ? 1 : 0))]);
  for (let col = 0; col < n; col++) {
    let pivot = col;
    for (let r = col + 1; r < n; r++) if (Math.abs(aug[r][col]) > Math.abs(aug[pivot][col])) pivot = r;
    if (Math.abs(aug[pivot][col]) < MEPS) return null;
    if (pivot !== col) [aug[col], aug[pivot]] = [aug[pivot], aug[col]];
    const d = aug[col][col];
    for (let k = 0; k < 2 * n; k++) aug[col][k] /= d;
    for (let r = 0; r < n; r++) {
      if (r === col) continue;
      const f = aug[r][col];
      for (let k = 0; k < 2 * n; k++) aug[r][k] -= f * aug[col][k];
    }
  }
  return aug.map((r) => r.slice(n).map(mClean));
}

export function solveQuadratic(a: number, b: number, c: number): string[] {
  if (Math.abs(a) < MEPS) {
    if (Math.abs(b) < MEPS) return [];
    return [`x = ${fmtMatNum(-c / b)}`];
  }
  const d = b * b - 4 * a * c;
  if (d > MEPS) {
    const s = Math.sqrt(d);
    return [`Δ = ${fmtMatNum(d)}`, `x₁ = ${fmtMatNum((-b + s) / (2 * a))}`, `x₂ = ${fmtMatNum((-b - s) / (2 * a))}`];
  }
  if (Math.abs(d) <= MEPS) {
    return ['Δ = 0', `x₁ = x₂ = ${fmtMatNum(-b / (2 * a))}`];
  }
  const re = fmtMatNum(-b / (2 * a));
  const im = fmtMatNum(Math.sqrt(-d) / (2 * a));
  return [`Δ = ${fmtMatNum(d)}`, `x₁ = ${re} + ${im}i`, `x₂ = ${re} − ${im}i`];
}

export function solveLinearSystem(a: number[][], b: number[]): number[] | null {
  const n = a.length;
  const aug = a.map((r, i) => [...r, b[i]]);
  for (let col = 0; col < n; col++) {
    let pivot = col;
    for (let r = col + 1; r < n; r++) if (Math.abs(aug[r][col]) > Math.abs(aug[pivot][col])) pivot = r;
    if (Math.abs(aug[pivot][col]) < MEPS) return null;
    if (pivot !== col) [aug[col], aug[pivot]] = [aug[pivot], aug[col]];
    const d = aug[col][col];
    for (let k = col; k <= n; k++) aug[col][k] /= d;
    for (let r = 0; r < n; r++) {
      if (r === col) continue;
      const f = aug[r][col];
      for (let k = col; k <= n; k++) aug[r][k] -= f * aug[col][k];
    }
  }
  return aug.map((r) => mClean(r[n]));
}

// --- Statistics ---
export function analyzeStats(values: number[]) {
  if (values.length === 0) return null;
  const sorted = [...values].sort((a, b) => a - b);
  const n = sorted.length;
  const sum = sorted.reduce((acc, v) => acc + v, 0);
  const mean = sum / n;
  const med = (arr: number[]) => (arr.length % 2 === 1 ? arr[(arr.length - 1) / 2] : (arr[arr.length / 2 - 1] + arr[arr.length / 2]) / 2);
  const median = med(sorted);
  const freq = new Map<number, number>();
  for (const v of sorted) freq.set(v, (freq.get(v) ?? 0) + 1);
  const maxFreq = Math.max(...freq.values());
  const modes = maxFreq > 1 ? [...freq.entries()].filter(([, f]) => f === maxFreq).map(([k]) => k).sort((a, b) => a - b) : [];
  const sqSum = sorted.reduce((acc, v) => acc + (v - mean) ** 2, 0);
  const varPop = sqSum / n;
  const sdPop = Math.sqrt(varPop);
  const varSample = n > 1 ? sqSum / (n - 1) : null;
  const sdSample = varSample !== null ? Math.sqrt(varSample) : null;
  const lower = sorted.slice(0, Math.floor(n / 2));
  const upper = sorted.slice(n % 2 === 0 ? n / 2 : Math.floor(n / 2) + 1);
  const q1 = lower.length ? med(lower) : median;
  const q3 = upper.length ? med(upper) : median;
  return {
    count: n, sum, mean, median, modes,
    min: sorted[0], max: sorted[n - 1], range: sorted[n - 1] - sorted[0],
    varPop, sdPop, varSample, sdSample, q1, q2: median, q3, iqr: q3 - q1,
  };
}

// --- Date ---
export function dateDiff(isoStart: string, isoEnd: string) {
  let d1 = new Date(`${isoStart}T00:00:00Z`);
  let d2 = new Date(`${isoEnd}T00:00:00Z`);
  if (Number.isNaN(d1.getTime()) || Number.isNaN(d2.getTime())) return null;
  if (d1 > d2) [d1, d2] = [d2, d1];
  const totalDays = Math.round((d2.getTime() - d1.getTime()) / 86400000);
  let years = d2.getUTCFullYear() - d1.getUTCFullYear();
  let months = d2.getUTCMonth() - d1.getUTCMonth();
  let days = d2.getUTCDate() - d1.getUTCDate();
  if (days < 0) {
    months--;
    const prevMonthLastDay = new Date(Date.UTC(d2.getUTCFullYear(), d2.getUTCMonth(), 0)).getUTCDate();
    days += prevMonthLastDay;
  }
  if (months < 0) {
    years--;
    months += 12;
  }
  return {
    years, months, days, totalDays,
    totalWeeks: Math.floor(totalDays / 7),
    remDays: totalDays % 7,
    totalHours: totalDays * 24,
  };
}

export function addDateInterval(isoBase: string, isAdd: boolean, y: number, m: number, w: number, d: number): string | null {
  const dt = new Date(`${isoBase}T00:00:00Z`);
  if (Number.isNaN(dt.getTime())) return null;
  const sign = isAdd ? 1 : -1;
  dt.setUTCFullYear(dt.getUTCFullYear() + sign * y);
  dt.setUTCMonth(dt.getUTCMonth() + sign * m);
  dt.setUTCDate(dt.getUTCDate() + sign * (w * 7 + d));
  return dt.toISOString().slice(0, 10);
}
