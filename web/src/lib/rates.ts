export type Rates = Record<string, number>;
export type CachedRates = { ts: number; label: string; rates: Rates };

export const TTL_MS = 24 * 60 * 60 * 1000;

/** Rates shipped with the page, for a first visit without connection (open.er-api.com, 2026-12-14). */
export const BUILT_IN: CachedRates = {
  ts: 0,
  label: '2026-12-14',
  rates: {
    USD: 1, BOB: 12.082225, EUR: 0.926923, GBP: 0.77397, ARS: 1629.1393,
    BRL: 5.743835, CLP: 1035.031, PEN: 3.476069, COP: 3520.4475, MXN: 19.84738,
    CAD: 1.4, JPY: 161.4, CNY: 7.25, CHF: 0.88,
  },
};

/** Reads what the browser saved. Anything broken or incomplete counts as nothing saved. */
export function parseCache(raw: string | null): CachedRates | null {
  try {
    const c = JSON.parse(raw ?? 'null');
    return c && typeof c.ts === 'number' && c.rates?.USD ? { ts: c.ts, label: String(c.label ?? ''), rates: c.rates } : null;
  } catch {
    return null;
  }
}

/** Saved rates are used without asking the network only during one day. */
export const isFresh = (c: CachedRates | null, now: number): c is CachedRates => !!c && now - c.ts < TTL_MS;

/** Without connection, old saved rates are still better than the ones shipped with the page. */
export const offlineRates = (c: CachedRates | null): CachedRates => c ?? BUILT_IN;
