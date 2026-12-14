export type Lang = 'es' | 'en';

export type CalcId =
  | 'basic'
  | 'scientific'
  | 'units'
  | 'currency'
  | 'bmi'
  | 'programmer'
  | 'graphing'
  | 'matrix'
  | 'finance'
  | 'date'
  | 'statistics';

export interface CalcMeta {
  id: CalcId;
  slugEs: string; // '' for root '/'
  slugEn: string; // '' for '/en/'
  shortEs: string;
  shortEn: string;
  titlePartsEs: [string, string];
  titlePartsEn: [string, string];
  seoTitleEs: string;
  seoTitleEn: string;
  descEs: string;
  descEn: string;
  tipsEs: string[];
  tipsEn: string[];
}

export const CALCULATORS: CalcMeta[] = [
  {
    id: 'basic',
    slugEs: '',
    slugEn: '',
    shortEs: 'Básica',
    shortEn: 'Basic',
    titlePartsEs: ['Calculadora', 'Básica'],
    titlePartsEn: ['Basic', 'Calculator'],
    seoTitleEs: "Calculadora Online Gratis — Rossmel's Calculator (11 modos)",
    seoTitleEn: "Free Online Calculator — Rossmel's Calculator (11 modes)",
    descEs: 'Calculadora rápida con historial persistente, porcentajes contextuales (100 + 10% = 110), memoria y soporte de teclado físico. Gratis y sin anuncios.',
    descEn: 'Fast calculator with persistent history, contextual percentages (100 + 10% = 110), memory keys, and full keyboard support. Free, no ads.',
    tipsEs: [
      'Usa tu teclado físico: números, + - * / %, Enter (=), Backspace y Escape (C).',
      'Porcentajes reales: escribir 100 + 10% devuelve 110 y 200 - 15% devuelve 170.',
      'Tu historial se guarda localmente en tu navegador y puedes copiar cualquier resultado con un clic.',
    ],
    tipsEn: [
      'Full keyboard support: digits, + - * / %, Enter (=), Backspace, and Escape (C).',
      'Contextual percentages: 100 + 10% evaluates to 110, and 200 - 15% gives 170.',
      'Your history stays in local browser storage so you can reuse or copy any past result.',
    ],
  },
  {
    id: 'scientific',
    slugEs: 'cientifica',
    slugEn: 'scientific',
    shortEs: 'Científica',
    shortEn: 'Scientific',
    titlePartsEs: ['Calculadora', 'Científica'],
    titlePartsEn: ['Scientific', 'Calculator'],
    seoTitleEs: "Calculadora Científica Online (RAD/DEG, trig, log) — Rossmel's Calculator",
    seoTitleEn: "Scientific Calculator Online (RAD/DEG, trig, log) — Rossmel's Calculator",
    descEs: 'Calculadora científica en línea con trigonometría directa, inversa e hiperbólica, RAD/DEG, logaritmos, potencias, factoriales y multiplicación implícita.',
    descEn: 'Online scientific calculator with trig, inverse and hyperbolic functions, RAD/DEG, logarithms, powers, factorials, and implicit multiplication.',
    tipsEs: [
      'Soporta multiplicación implícita: 2π, 2(3+4), 2√(9) y factoriales como 5!.',
      'Alterna entre RAD y DEG al vuelo; el resultado previo recalcula automáticamente.',
      'Activa 2nd para acceder a sin⁻¹, cos⁻¹, tan⁻¹, funciones hiperbólicas, log₂ y mod.',
    ],
    tipsEn: [
      'Implicit multiplication works naturally: 2π, 2(3+4), 2√(9), and postfix factorials like 5!.',
      'Switch between RAD and DEG anytime; live results update immediately.',
      'Toggle 2nd to reveal sin⁻¹, cos⁻¹, tan⁻¹, hyperbolic functions, log₂, and mod.',
    ],
  },
  {
    id: 'units',
    slugEs: 'unidades',
    slugEn: 'units',
    shortEs: 'Unidades',
    shortEn: 'Units',
    titlePartsEs: ['Conversor', 'Unidades'],
    titlePartsEn: ['Unit', 'Converter'],
    seoTitleEs: "Conversor de Unidades Online (12 categorías) — Rossmel's Calculator",
    seoTitleEn: "Unit Converter Online (12 categories) — Rossmel's Calculator",
    descEs: 'Convierte longitud, área, temperatura, volumen, masa, datos (GB/MB), velocidad, tiempo, presión, energía, potencia y ángulos al instante.',
    descEn: 'Convert length, area, temperature, volume, mass, data (GB/MB), speed, time, pressure, energy, power, and angles instantly.',
    tipsEs: [
      'Conversión bidireccional en vivo: edita cualquiera de los dos campos.',
      'Incluye 12 categorías completas con temperaturas negativas (-40 °C = -40 °F) y datos binarios.',
    ],
    tipsEn: [
      'Live bidirectional conversion: edit either input field directly.',
      'Covers 12 full categories including negative temperatures (-40 °C = -40 °F) and binary data units.',
    ],
  },
  {
    id: 'currency',
    slugEs: 'divisas',
    slugEn: 'currency',
    shortEs: 'Divisas',
    shortEn: 'Currency',
    titlePartsEs: ['Conversor', 'Divisas'],
    titlePartsEn: ['Currency', 'Converter'],
    seoTitleEs: "Conversor de Divisas Online (USD, BOB, EUR, +160 monedas) — Rossmel's Calculator",
    seoTitleEn: "Currency Converter Online (USD, BOB, EUR, 160+ currencies) — Rossmel's Calculator",
    descEs: 'Convierte más de 160 monedas incluyendo USD, BOB (Boliviano), EUR, ARS, BRL, PEN, CLP y MXN con tipos de cambio actualizados diariamente y soporte offline.',
    descEn: 'Convert 160+ currencies including USD, BOB, EUR, ARS, BRL, PEN, CLP, and MXN with daily updated exchange rates and offline fallback.',
    tipsEs: [
      'Tasas actualizadas una vez al día desde open.er-api.com y cacheadas 24h en tu navegador.',
      'Accesos rápidos para monedas frecuentes de Latinoamérica, EE. UU. y Europa.',
    ],
    tipsEn: [
      'Rates refresh once per day from open.er-api.com and stay cached for 24h locally.',
      'Quick chips for popular Americas and European currencies.',
    ],
  },
  {
    id: 'bmi',
    slugEs: 'imc',
    slugEn: 'bmi',
    shortEs: 'IMC / Salud',
    shortEn: 'BMI / Health',
    titlePartsEs: ['IMC', 'Salud'],
    titlePartsEn: ['BMI', 'Health'],
    seoTitleEs: "Calculadora de IMC y Calorías (TMB) Online — Rossmel's Calculator",
    seoTitleEn: "BMI & Daily Calories (BMR) Calculator Online — Rossmel's Calculator",
    descEs: 'Calcula tu Índice de Masa Corporal (IMC), rango de peso saludable estimado y metabolismo basal (Mifflin-St Jeor). Tus medidas se guardan en local.',
    descEn: 'Calculate your Body Mass Index (BMI), estimated healthy weight range, and Basal Metabolic Rate (Mifflin-St Jeor). Measurements persist locally.',
    tipsEs: [
      'Tus datos de estatura, peso, edad y sexo se guardan automáticamente en este dispositivo.',
      'El metabolismo basal (TMB) usa la ecuación Mifflin-St Jeor con multiplicadores por actividad.',
    ],
    tipsEn: [
      'Your height, weight, age, and sex are saved automatically in local storage on this device.',
      'Basal Metabolic Rate uses the Mifflin-St Jeor equation with activity multipliers.',
    ],
  },
  {
    id: 'programmer',
    slugEs: 'programador',
    slugEn: 'programmer',
    shortEs: 'Programador',
    shortEn: 'Programmer',
    titlePartsEs: ['Modo', 'Programador'],
    titlePartsEn: ['Programmer', 'Mode'],
    seoTitleEs: "Calculadora de Programador HEX/DEC/OCT/BIN y Bit a Bit — Rossmel's Calculator",
    seoTitleEn: "Programmer Calculator HEX/DEC/OCT/BIN & Bitwise — Rossmel's Calculator",
    descEs: 'Convierte y opera en hexadecimal, decimal, octal y binario sincronizados con tamaños de palabra QWORD/DWORD/WORD/BYTE y operaciones AND, OR, XOR, NOT y shifts.',
    descEn: 'Convert and compute in HEX, DEC, OCT, and BIN simultaneously with 64/32/16/8-bit word sizes and AND, OR, XOR, NOT, NAND, NOR, and bit shifts.',
    tipsEs: [
      'Las teclas A–F y dígitos fuera de rango se bloquean automáticamente según la base activa.',
      'Cambia entre 64, 32, 16 y 8 bits con signo (complemento a dos) con un clic.',
    ],
    tipsEn: [
      'Hex digits A–F and out-of-range keys disable automatically based on the active radix.',
      'Switch between signed 64, 32, 16, and 8-bit two’s-complement arithmetic in one click.',
    ],
  },
  {
    id: 'graphing',
    slugEs: 'graficadora',
    slugEn: 'graphing',
    shortEs: 'Graficadora',
    shortEn: 'Graphing',
    titlePartsEs: ['Graficadora', '2D'],
    titlePartsEn: ['Graphing', '2D'],
    seoTitleEs: "Graficadora de Funciones 2D Online — Rossmel's Calculator",
    seoTitleEn: "2D Function Graphing Calculator Online — Rossmel's Calculator",
    descEs: 'Grafica hasta 3 funciones f(x) a la vez con zoom interactivo, arrastre libre, trazado de coordenadas (x, y) y descarga directa en PNG.',
    descEn: 'Plot up to 3 f(x) functions simultaneously with interactive zoom, pan, (x, y) coordinate tracing, and instant PNG export.',
    tipsEs: [
      'Usa la rueda del ratón para hacer zoom, arrastra para moverte y mueve/toca el cursor para leer (x, y).',
      'Soporta funciones como sin(x), cos(x), x^2 - 4, 1/x, ln(x) y abs(x).',
    ],
    tipsEn: [
      'Scroll to zoom, drag to pan, and hover or tap to trace exact (x, y) coordinates.',
      'Supports sin(x), cos(x), x^2 - 4, 1/x, ln(x), abs(x), and implicit multiplication.',
    ],
  },
  {
    id: 'matrix',
    slugEs: 'matrices',
    slugEn: 'matrices',
    shortEs: 'Matrices',
    shortEn: 'Matrices',
    titlePartsEs: ['Matrices', 'Ecuaciones'],
    titlePartsEn: ['Matrix', 'Equations'],
    seoTitleEs: "Calculadora de Matrices (2×2 a 4×4) y Ecuaciones Online — Rossmel's Calculator",
    seoTitleEn: "Matrix (2×2–4×4) & Equation Solver Online — Rossmel's Calculator",
    descEs: 'Calcula determinante, inversa, transpuesta, traza, suma y producto de matrices hasta 4×4; resuelve ecuaciones cuadráticas (reales y complejas) y sistemas 2×2 y 3×3.',
    descEn: 'Compute determinant, inverse, transpose, trace, addition, and multiplication up to 4×4 matrices; solve quadratic equations (real & complex) and 2×2 / 3×3 linear systems.',
    tipsEs: [
      'Inversa y sistemas lineales calculados con eliminación de Gauss-Jordan y pivoteo parcial.',
      'Las ecuaciones cuadráticas muestran el discriminante Δ y raíces complejas cuando Δ < 0.',
    ],
    tipsEn: [
      'Inverses and linear systems use Gauss-Jordan elimination with partial pivoting.',
      'Quadratic solver shows discriminant Δ and complex roots when Δ < 0.',
    ],
  },
  {
    id: 'finance',
    slugEs: 'finanzas',
    slugEn: 'finance',
    shortEs: 'Finanzas',
    shortEn: 'Finance',
    titlePartsEs: ['Cálculo', 'Finanzas'],
    titlePartsEn: ['Finance', 'Calculator'],
    seoTitleEs: "Calculadora Financiera Online (Interés Compuesto, Préstamos, Descuentos) — Rossmel's Calculator",
    seoTitleEn: "Finance Calculator Online (Compound Interest, Loans, Discounts) — Rossmel's Calculator",
    descEs: 'Simula interés compuesto con aportes mensuales, calcula cuotas mensuales de préstamos e hipotecas, y calcula descuentos con IVA o propina.',
    descEn: 'Simulate compound interest with monthly contributions, estimate loan monthly payments, and calculate discounts with tax or tip.',
    tipsEs: [
      'Interés compuesto con tasa anual nominal y aportes mensuales periódicos.',
      'Cuota fija de préstamo por sistema francés mostrando total pagado e intereses.',
    ],
    tipsEn: [
      'Compound interest supports recurring monthly contributions and custom compounding.',
      'Standard amortized monthly loan payment with total interest breakdown.',
    ],
  },
  {
    id: 'date',
    slugEs: 'fechas',
    slugEn: 'date',
    shortEs: 'Fechas',
    shortEn: 'Date',
    titlePartsEs: ['Cálculo', 'Fechas'],
    titlePartsEn: ['Date', 'Calculator'],
    seoTitleEs: "Calculadora de Fechas y Edad Exacta Online — Rossmel's Calculator",
    seoTitleEn: "Date Difference & Exact Age Calculator Online — Rossmel's Calculator",
    descEs: 'Calcula los días exactos entre dos fechas, suma o resta días/semanas/meses/años y conoce tu edad exacta con cuenta regresiva al próximo cumpleaños.',
    descEn: 'Calculate exact days between two dates, add or subtract intervals, and compute exact age with days until next birthday.',
    tipsEs: [
      'Maneja automáticamente años bisiestos y meses de 28, 29, 30 y 31 días.',
      'Ideal para plazos de proyectos, entregas académicas y cálculo de antigüedad.',
    ],
    tipsEn: [
      'Accurately handles leap years and varying month lengths.',
      'Great for project timelines, deadlines, and exact age calculations.',
    ],
  },
  {
    id: 'statistics',
    slugEs: 'estadistica',
    slugEn: 'statistics',
    shortEs: 'Estadística',
    shortEn: 'Statistics',
    titlePartsEs: ['Análisis', 'Estadística'],
    titlePartsEn: ['Statistics', 'Analyzer'],
    seoTitleEs: "Calculadora de Estadística Online (Media, Mediana, Desv. Estándar, Cuartiles) — Rossmel's Calculator",
    seoTitleEn: "Statistics Calculator Online (Mean, Median, Std Dev, Quartiles) — Rossmel's Calculator",
    descEs: 'Pega una lista de números y obtén al instante media, mediana, moda, rango, varianza y desviación estándar (muestral y poblacional), cuartiles Q1/Q2/Q3 e IQR.',
    descEn: 'Paste a list of numbers and instantly compute mean, median, mode, range, sample & population std dev, variance, Q1/Q2/Q3 quartiles, and IQR.',
    tipsEs: [
      'Puedes pegar datos separados por comas, espacios o saltos de línea.',
      'Incluye gráfico visual de barras con línea de referencia para la media.',
    ],
    tipsEn: [
      'Paste values separated by commas, spaces, or newlines.',
      'Includes an interactive bar distribution chart with a live mean reference line.',
    ],
  },
];

export function calcHref(calc: CalcMeta, lang: Lang): string {
  if (lang === 'es') {
    return calc.slugEs ? `/${calc.slugEs}` : '/';
  }
  return calc.slugEn ? `/en/${calc.slugEn}` : '/en/';
}

export function getCalcById(id: CalcId): CalcMeta {
  return CALCULATORS.find((c) => c.id === id) ?? CALCULATORS[0];
}
