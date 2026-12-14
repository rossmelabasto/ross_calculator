/**
 * Pure TypeScript math parser & evaluator mirroring Android's MathEngine.kt:
 * - Decimal precision cleanup (0.1 + 0.2 === 0.3)
 * - Contextual percentages (100 + 10% = 110, 200 - 15% = 170, 50 * 20% = 10)
 * - Implicit multiplication (2π, 2(3+4), 3sin(30), 2√(9))
 * - Scientific, inverse trig, hyperbolic, factorial (!), RAD/DEG, ANS
 * - Reusable AST compilation with variable 'x' for fast 2D graphing
 */

export type Token =
  | { type: 'num'; value: string }
  | { type: 'ident'; name: string }
  | { type: 'op'; symbol: string }
  | { type: 'lparen' }
  | { type: 'rparen' }
  | { type: 'comma' }
  | { type: 'percent' }
  | { type: 'fact' };

export type AstNode =
  | { kind: 'num'; value: number }
  | { kind: 'var'; name: string }
  | { kind: 'unary'; op: '+' | '-'; operand: AstNode }
  | { kind: 'percent'; operand: AstNode }
  | { kind: 'fact'; operand: AstNode }
  | { kind: 'binary'; op: string; left: AstNode; right: AstNode }
  | { kind: 'func'; name: string; args: AstNode[] };

const CONSTANTS = new Set(['pi', 'e', 'x', 'ans']);
const EPS = 1e-12;

export function autoCloseParens(expr: string): string {
  let open = 0;
  let close = 0;
  for (const ch of expr) {
    if (ch === '(') open++;
    else if (ch === ')') close++;
  }
  return open > close ? expr + ')'.repeat(open - close) : expr;
}

function preprocess(raw: string): string {
  const s = raw
    .replaceAll('×', '*')
    .replaceAll('÷', '/')
    .replaceAll('−', '-')
    .replaceAll('π', 'pi')
    .replaceAll('√', 'sqrt')
    .replaceAll('∛', 'cbrt')
    .replaceAll('sin⁻¹', 'asin')
    .replaceAll('cos⁻¹', 'acos')
    .replaceAll('tan⁻¹', 'atan')
    .replace(/\s+/g, '');
  return autoCloseParens(s);
}

function tokenize(input: string): Token[] {
  const tokens: Token[] = [];
  let i = 0;
  while (i < input.length) {
    const c = input[i];
    if ((c >= '0' && c <= '9') || c === '.') {
      const start = i;
      let hasDot = c === '.';
      i++;
      while (i < input.length && ((input[i] >= '0' && input[i] <= '9') || (!hasDot && input[i] === '.'))) {
        if (input[i] === '.') hasDot = true;
        i++;
      }
      if (i < input.length && (input[i] === 'E' || input[i] === 'e')) {
        const expStart = i;
        let j = i + 1;
        if (j < input.length && (input[j] === '+' || input[j] === '-')) j++;
        const dStart = j;
        while (j < input.length && input[j] >= '0' && input[j] <= '9') j++;
        i = j > dStart ? j : expStart;
      }
      tokens.push({ type: 'num', value: input.slice(start, i) });
    } else if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')) {
      const start = i;
      i++;
      while (i < input.length && ((input[i] >= 'a' && input[i] <= 'z') || (input[i] >= 'A' && input[i] <= 'Z'))) {
        i++;
      }
      let word = input.slice(start, i).toLowerCase();
      if (word === 'log') {
        if (input.startsWith('10', i)) {
          word = 'log10';
          i += 2;
        } else if (input[i] === '2' && input[i + 1] === '(') {
          word = 'log2';
          i += 1;
        }
      }
      if (word === 'mod') tokens.push({ type: 'op', symbol: 'mod' });
      else tokens.push({ type: 'ident', name: word });
    } else if (c === '(') {
      tokens.push({ type: 'lparen' });
      i++;
    } else if (c === ')') {
      tokens.push({ type: 'rparen' });
      i++;
    } else if (c === ',') {
      tokens.push({ type: 'comma' });
      i++;
    } else if (c === '%') {
      tokens.push({ type: 'percent' });
      i++;
    } else if (c === '!') {
      tokens.push({ type: 'fact' });
      i++;
    } else if ('+-*/^'.includes(c)) {
      tokens.push({ type: 'op', symbol: c });
      i++;
    } else {
      throw new Error(`Invalid character: ${c}`);
    }
  }
  return tokens;
}

function insertImplicitMul(tokens: Token[]): Token[] {
  const out: Token[] = [];
  for (let idx = 0; idx < tokens.length; idx++) {
    const curr = tokens[idx];
    if (idx > 0) {
      const prev = tokens[idx - 1];
      const prevEnds =
        prev.type === 'num' ||
        prev.type === 'rparen' ||
        prev.type === 'percent' ||
        prev.type === 'fact' ||
        (prev.type === 'ident' && CONSTANTS.has(prev.name));
      const currStarts = curr.type === 'num' || curr.type === 'lparen' || curr.type === 'ident';
      if (prevEnds && currStarts) {
        out.push({ type: 'op', symbol: '*' });
      }
    }
    out.push(curr);
  }
  return out;
}

class Parser {
  private pos = 0;
  private readonly tokens: Token[];
  constructor(tokens: Token[]) {
    this.tokens = tokens;
  }

  isAtEnd(): boolean {
    return this.pos >= this.tokens.length;
  }

  private peek(): Token | undefined {
    return this.tokens[this.pos];
  }

  private consume(): Token {
    return this.tokens[this.pos++];
  }

  parseExpression(): AstNode {
    return this.parseAddSub();
  }

  private parseAddSub(): AstNode {
    let left = this.parseMulDiv();
    while (true) {
      const t = this.peek();
      if (t?.type === 'op' && (t.symbol === '+' || t.symbol === '-')) {
        this.consume();
        left = { kind: 'binary', op: t.symbol, left, right: this.parseMulDiv() };
      } else break;
    }
    return left;
  }

  private parseMulDiv(): AstNode {
    let left = this.parseUnary();
    while (true) {
      const t = this.peek();
      if (t?.type === 'op' && (t.symbol === '*' || t.symbol === '/' || t.symbol === 'mod')) {
        this.consume();
        left = { kind: 'binary', op: t.symbol, left, right: this.parseUnary() };
      } else break;
    }
    return left;
  }

  private parseUnary(): AstNode {
    const t = this.peek();
    if (t?.type === 'op' && (t.symbol === '+' || t.symbol === '-')) {
      this.consume();
      return { kind: 'unary', op: t.symbol, operand: this.parseUnary() };
    }
    return this.parsePower();
  }

  private parsePower(): AstNode {
    const base = this.parsePostfix();
    const t = this.peek();
    if (t?.type === 'op' && t.symbol === '^') {
      this.consume();
      return { kind: 'binary', op: '^', left: base, right: this.parseUnary() };
    }
    return base;
  }

  private parsePostfix(): AstNode {
    let node = this.parsePrimary();
    while (true) {
      const t = this.peek();
      if (t?.type === 'percent') {
        this.consume();
        node = { kind: 'percent', operand: node };
      } else if (t?.type === 'fact') {
        this.consume();
        node = { kind: 'fact', operand: node };
      } else break;
    }
    return node;
  }

  private parsePrimary(): AstNode {
    const t = this.peek();
    if (!t) throw new Error('Unexpected end');
    if (t.type === 'num') {
      this.consume();
      const val = Number(t.value);
      if (Number.isNaN(val)) throw new Error('Invalid number');
      return { kind: 'num', value: val };
    }
    if (t.type === 'ident') {
      this.consume();
      if (this.peek()?.type === 'lparen') {
        this.consume();
        const args: AstNode[] = [];
        if (this.peek()?.type !== 'rparen') {
          args.push(this.parseExpression());
          while (this.peek()?.type === 'comma') {
            this.consume();
            args.push(this.parseExpression());
          }
        }
        if (this.peek()?.type !== 'rparen') throw new Error('Missing )');
        this.consume();
        return { kind: 'func', name: t.name, args };
      }
      if (CONSTANTS.has(t.name)) return { kind: 'var', name: t.name };
      return { kind: 'func', name: t.name, args: [this.parseUnary()] };
    }
    if (t.type === 'lparen') {
      this.consume();
      const inner = this.parseExpression();
      if (this.peek()?.type !== 'rparen') throw new Error('Missing )');
      this.consume();
      return inner;
    }
    throw new Error('Unexpected token');
  }
}

function factorial(n: number): number {
  if (!Number.isInteger(n) || n < 0 || n > 170) throw new Error('Factorial domain');
  let acc = 1;
  for (let i = 2; i <= n; i++) acc *= i;
  return acc;
}

export function compileExpression(expr: string): AstNode {
  const cleaned = preprocess(expr);
  if (!cleaned) throw new Error('Empty');
  const tokens = insertImplicitMul(tokenize(cleaned));
  const parser = new Parser(tokens);
  const ast = parser.parseExpression();
  if (!parser.isAtEnd()) throw new Error('Unexpected trailing token');
  return ast;
}

export function evalAst(node: AstNode, isRadian = true, ans = 0, x?: number): number {
  switch (node.kind) {
    case 'num':
      return node.value;
    case 'var':
      if (node.name === 'pi') return Math.PI;
      if (node.name === 'e') return Math.E;
      if (node.name === 'ans') return ans;
      if (node.name === 'x') {
        if (x === undefined) throw new Error('x undefined');
        return x;
      }
      throw new Error(`Unknown var ${node.name}`);
    case 'unary': {
      const v = evalAst(node.operand, isRadian, ans, x);
      return node.op === '-' ? -v : v;
    }
    case 'percent':
      return evalAst(node.operand, isRadian, ans, x) / 100;
    case 'fact':
      return factorial(evalAst(node.operand, isRadian, ans, x));
    case 'binary': {
      const left = evalAst(node.left, isRadian, ans, x);
      if ((node.op === '+' || node.op === '-') && node.right.kind === 'percent') {
        const pct = evalAst(node.right.operand, isRadian, ans, x);
        const delta = (left * pct) / 100;
        return node.op === '+' ? left + delta : left - delta;
      }
      const right = evalAst(node.right, isRadian, ans, x);
      switch (node.op) {
        case '+': return left + right;
        case '-': return left - right;
        case '*': return left * right;
        case '/':
          if (right === 0) throw new Error('Div0');
          return left / right;
        case 'mod':
          if (right === 0) throw new Error('Mod0');
          return left % right;
        case '^': return Math.pow(left, right);
        default: throw new Error(`Unknown op ${node.op}`);
      }
    }
    case 'func': {
      if (node.args.length === 0) throw new Error('Missing args');
      const a = evalAst(node.args[0], isRadian, ans, x);
      const rad = isRadian ? a : (a * Math.PI) / 180;
      const fromRad = (r: number) => (isRadian ? r : (r * 180) / Math.PI);
      switch (node.name) {
        case 'sin': return Math.sin(rad);
        case 'cos': return Math.cos(rad);
        case 'tan': {
          if (!isRadian) {
            const m = ((a % 180) + 180) % 180;
            if (Math.abs(m - 90) < 1e-9) throw new Error('Undefined tan(90)');
          }
          return Math.tan(rad);
        }
        case 'asin': return fromRad(Math.asin(a));
        case 'acos': return fromRad(Math.acos(a));
        case 'atan': return fromRad(Math.atan(a));
        case 'sinh': return Math.sinh(a);
        case 'cosh': return Math.cosh(a);
        case 'tanh': return Math.tanh(a);
        case 'asinh': return Math.asinh(a);
        case 'acosh': return Math.acosh(a);
        case 'atanh': return Math.atanh(a);
        case 'ln':
          if (a <= 0) throw new Error('ln domain');
          return Math.log(a);
        case 'log':
        case 'log10':
          if (a <= 0) throw new Error('log10 domain');
          return Math.log10(a);
        case 'log2':
          if (a <= 0) throw new Error('log2 domain');
          return Math.log2(a);
        case 'sqrt':
          if (a < 0) throw new Error('sqrt domain');
          return Math.sqrt(a);
        case 'cbrt': return Math.cbrt(a);
        case 'abs': return Math.abs(a);
        case 'exp': return Math.exp(a);
        case 'fact': return factorial(a);
        case 'floor': return Math.floor(a);
        case 'ceil': return Math.ceil(a);
        case 'round': return Math.round(a);
        default: throw new Error(`Unknown function ${node.name}`);
      }
    }
  }
}

export function cleanNumber(v: number): number {
  if (!Number.isFinite(v)) throw new Error('Non-finite');
  if (Math.abs(v) < EPS) return 0;
  // Remove IEEE 754 representation dust (e.g. 0.1 + 0.2 = 0.30000000000000004)
  return Number(v.toPrecision(12));
}

export function formatNumber(v: number): string {
  const c = cleanNumber(v);
  const absV = Math.abs(c);
  if (absV > 0 && (absV >= 1e12 || absV < 1e-7)) {
    const [m, e] = c.toExponential(8).split('e');
    return `${m.replace(/\.?0+$/, '')}E${Number(e)}`;
  }
  const s = Number(c.toFixed(10)).toString();
  return s === '-0' ? '0' : s;
}

export function evaluateExpression(expr: string, isRadian = true, ans = 0): { value: number; formatted: string } | null {
  try {
    const ast = compileExpression(expr);
    const raw = evalAst(ast, isRadian, ans);
    const value = cleanNumber(raw);
    return { value, formatted: formatNumber(value) };
  } catch {
    return null;
  }
}
