export interface UnitDef {
  id: string;
  symbol: string;
  nameEn: string;
  nameEs: string;
  toBase: number;
}

export interface UnitCategory {
  id: string;
  nameEn: string;
  nameEs: string;
  defaultFrom: string;
  defaultTo: string;
  units: UnitDef[];
}

export const UNIT_CATEGORIES: UnitCategory[] = [
  {
    id: 'length', nameEn: 'Length', nameEs: 'Longitud', defaultFrom: 'ft', defaultTo: 'cm',
    units: [
      { id: 'mm', symbol: 'mm', nameEn: 'Millimeters', nameEs: 'Milímetros', toBase: 0.001 },
      { id: 'cm', symbol: 'cm', nameEn: 'Centimeters', nameEs: 'Centímetros', toBase: 0.01 },
      { id: 'm', symbol: 'm', nameEn: 'Meters', nameEs: 'Metros', toBase: 1 },
      { id: 'km', symbol: 'km', nameEn: 'Kilometers', nameEs: 'Kilómetros', toBase: 1000 },
      { id: 'in', symbol: 'in', nameEn: 'Inches', nameEs: 'Pulgadas', toBase: 0.0254 },
      { id: 'ft', symbol: 'ft', nameEn: 'Feet', nameEs: 'Pies', toBase: 0.3048 },
      { id: 'yd', symbol: 'yd', nameEn: 'Yards', nameEs: 'Yardas', toBase: 0.9144 },
      { id: 'mi', symbol: 'mi', nameEn: 'Miles', nameEs: 'Millas', toBase: 1609.344 },
      { id: 'nmi', symbol: 'nmi', nameEn: 'Nautical Miles', nameEs: 'Millas Náuticas', toBase: 1852 },
    ],
  },
  {
    id: 'area', nameEn: 'Area', nameEs: 'Área', defaultFrom: 'm2', defaultTo: 'ft2',
    units: [
      { id: 'mm2', symbol: 'mm²', nameEn: 'Sq Millimeters', nameEs: 'Milímetros²', toBase: 1e-6 },
      { id: 'cm2', symbol: 'cm²', nameEn: 'Sq Centimeters', nameEs: 'Centímetros²', toBase: 1e-4 },
      { id: 'm2', symbol: 'm²', nameEn: 'Sq Meters', nameEs: 'Metros²', toBase: 1 },
      { id: 'ha', symbol: 'ha', nameEn: 'Hectares', nameEs: 'Hectáreas', toBase: 10000 },
      { id: 'km2', symbol: 'km²', nameEn: 'Sq Kilometers', nameEs: 'Kilómetros²', toBase: 1e6 },
      { id: 'in2', symbol: 'in²', nameEn: 'Sq Inches', nameEs: 'Pulgadas²', toBase: 0.00064516 },
      { id: 'ft2', symbol: 'ft²', nameEn: 'Sq Feet', nameEs: 'Pies²', toBase: 0.09290304 },
      { id: 'yd2', symbol: 'yd²', nameEn: 'Sq Yards', nameEs: 'Yardas²', toBase: 0.83612736 },
      { id: 'ac', symbol: 'ac', nameEn: 'Acres', nameEs: 'Acres', toBase: 4046.8564224 },
      { id: 'mi2', symbol: 'mi²', nameEn: 'Sq Miles', nameEs: 'Millas²', toBase: 2589988.110336 },
    ],
  },
  {
    id: 'temperature', nameEn: 'Temperature', nameEs: 'Temperatura', defaultFrom: 'c', defaultTo: 'f',
    units: [
      { id: 'c', symbol: '°C', nameEn: 'Celsius', nameEs: 'Celsius', toBase: 1 },
      { id: 'f', symbol: '°F', nameEn: 'Fahrenheit', nameEs: 'Fahrenheit', toBase: 1 },
      { id: 'k', symbol: 'K', nameEn: 'Kelvin', nameEs: 'Kelvin', toBase: 1 },
    ],
  },
  {
    id: 'volume', nameEn: 'Volume', nameEs: 'Volumen', defaultFrom: 'l', defaultTo: 'gal',
    units: [
      { id: 'ml', symbol: 'mL', nameEn: 'Milliliters', nameEs: 'Mililitros', toBase: 0.001 },
      { id: 'l', symbol: 'L', nameEn: 'Liters', nameEs: 'Litros', toBase: 1 },
      { id: 'm3', symbol: 'm³', nameEn: 'Cubic Meters', nameEs: 'Metros³', toBase: 1000 },
      { id: 'tsp', symbol: 'tsp', nameEn: 'Teaspoons', nameEs: 'Cucharaditas', toBase: 0.00492892159 },
      { id: 'tbsp', symbol: 'tbsp', nameEn: 'Tablespoons', nameEs: 'Cucharadas', toBase: 0.01478676478 },
      { id: 'floz', symbol: 'fl oz', nameEn: 'Fluid Ounces', nameEs: 'Onzas líquidas', toBase: 0.02957352956 },
      { id: 'cup', symbol: 'cup', nameEn: 'Cups', nameEs: 'Tazas', toBase: 0.2365882365 },
      { id: 'pt', symbol: 'pt', nameEn: 'Pints', nameEs: 'Pintas', toBase: 0.473176473 },
      { id: 'qt', symbol: 'qt', nameEn: 'Quarts', nameEs: 'Cuartos', toBase: 0.946352946 },
      { id: 'gal', symbol: 'gal', nameEn: 'Gallons (US)', nameEs: 'Galones (US)', toBase: 3.785411784 },
    ],
  },
  {
    id: 'mass', nameEn: 'Mass', nameEs: 'Masa', defaultFrom: 'kg', defaultTo: 'lb',
    units: [
      { id: 'mg', symbol: 'mg', nameEn: 'Milligrams', nameEs: 'Miligramos', toBase: 1e-6 },
      { id: 'g', symbol: 'g', nameEn: 'Grams', nameEs: 'Gramos', toBase: 0.001 },
      { id: 'kg', symbol: 'kg', nameEn: 'Kilograms', nameEs: 'Kilogramos', toBase: 1 },
      { id: 't', symbol: 't', nameEn: 'Metric Tons', nameEs: 'Toneladas', toBase: 1000 },
      { id: 'oz', symbol: 'oz', nameEn: 'Ounces', nameEs: 'Onzas', toBase: 0.028349523125 },
      { id: 'lb', symbol: 'lb', nameEn: 'Pounds', nameEs: 'Libras', toBase: 0.45359237 },
      { id: 'st', symbol: 'st', nameEn: 'Stones', nameEs: 'Stones', toBase: 6.35029318 },
    ],
  },
  {
    id: 'data', nameEn: 'Data', nameEs: 'Datos', defaultFrom: 'GB', defaultTo: 'MB',
    units: [
      { id: 'bit', symbol: 'b', nameEn: 'Bits', nameEs: 'Bits', toBase: 0.125 },
      { id: 'byte', symbol: 'B', nameEn: 'Bytes', nameEs: 'Bytes', toBase: 1 },
      { id: 'kb', symbol: 'Kb', nameEn: 'Kilobits', nameEs: 'Kilobits', toBase: 125 },
      { id: 'KB', symbol: 'KB', nameEn: 'Kilobytes', nameEs: 'Kilobytes', toBase: 1024 },
      { id: 'mb', symbol: 'Mb', nameEn: 'Megabits', nameEs: 'Megabits', toBase: 125000 },
      { id: 'MB', symbol: 'MB', nameEn: 'Megabytes', nameEs: 'Megabytes', toBase: 1048576 },
      { id: 'gb', symbol: 'Gb', nameEn: 'Gigabits', nameEs: 'Gigabits', toBase: 125000000 },
      { id: 'GB', symbol: 'GB', nameEn: 'Gigabytes', nameEs: 'Gigabytes', toBase: 1073741824 },
      { id: 'TB', symbol: 'TB', nameEn: 'Terabytes', nameEs: 'Terabytes', toBase: 1099511627776 },
    ],
  },
  {
    id: 'speed', nameEn: 'Speed', nameEs: 'Velocidad', defaultFrom: 'kmh', defaultTo: 'mph',
    units: [
      { id: 'ms', symbol: 'm/s', nameEn: 'Meters/sec', nameEs: 'Metros/seg', toBase: 1 },
      { id: 'kmh', symbol: 'km/h', nameEn: 'Kilometers/h', nameEs: 'Kilómetros/h', toBase: 1 / 3.6 },
      { id: 'mph', symbol: 'mph', nameEn: 'Miles/h', nameEs: 'Millas/h', toBase: 0.44704 },
      { id: 'fts', symbol: 'ft/s', nameEn: 'Feet/sec', nameEs: 'Pies/seg', toBase: 0.3048 },
      { id: 'kn', symbol: 'kn', nameEn: 'Knots', nameEs: 'Nudos', toBase: 0.5144444444 },
    ],
  },
  {
    id: 'time', nameEn: 'Time', nameEs: 'Tiempo', defaultFrom: 'h', defaultTo: 'min',
    units: [
      { id: 'ms', symbol: 'ms', nameEn: 'Milliseconds', nameEs: 'Milisegundos', toBase: 0.001 },
      { id: 's', symbol: 's', nameEn: 'Seconds', nameEs: 'Segundos', toBase: 1 },
      { id: 'min', symbol: 'min', nameEn: 'Minutes', nameEs: 'Minutos', toBase: 60 },
      { id: 'h', symbol: 'h', nameEn: 'Hours', nameEs: 'Horas', toBase: 3600 },
      { id: 'd', symbol: 'd', nameEn: 'Days', nameEs: 'Días', toBase: 86400 },
      { id: 'wk', symbol: 'wk', nameEn: 'Weeks', nameEs: 'Semanas', toBase: 604800 },
      { id: 'yr', symbol: 'yr', nameEn: 'Years (365d)', nameEs: 'Años (365d)', toBase: 31536000 },
    ],
  },
  {
    id: 'pressure', nameEn: 'Pressure', nameEs: 'Presión', defaultFrom: 'bar', defaultTo: 'psi',
    units: [
      { id: 'pa', symbol: 'Pa', nameEn: 'Pascal', nameEs: 'Pascal', toBase: 1 },
      { id: 'kpa', symbol: 'kPa', nameEn: 'Kilopascal', nameEs: 'Kilopascal', toBase: 1000 },
      { id: 'bar', symbol: 'bar', nameEn: 'Bar', nameEs: 'Bar', toBase: 100000 },
      { id: 'atm', symbol: 'atm', nameEn: 'Atmosphere', nameEs: 'Atmósfera', toBase: 101325 },
      { id: 'psi', symbol: 'psi', nameEn: 'PSI', nameEs: 'PSI', toBase: 6894.757293168 },
      { id: 'mmhg', symbol: 'mmHg', nameEn: 'mmHg (Torr)', nameEs: 'mmHg (Torr)', toBase: 133.322387415 },
    ],
  },
  {
    id: 'energy', nameEn: 'Energy', nameEs: 'Energía', defaultFrom: 'kcal', defaultTo: 'kj',
    units: [
      { id: 'j', symbol: 'J', nameEn: 'Joules', nameEs: 'Julios', toBase: 1 },
      { id: 'kj', symbol: 'kJ', nameEn: 'Kilojoules', nameEs: 'Kilojulios', toBase: 1000 },
      { id: 'cal', symbol: 'cal', nameEn: 'Calories', nameEs: 'Calorías', toBase: 4.184 },
      { id: 'kcal', symbol: 'kcal', nameEn: 'Kilocalories', nameEs: 'Kilocalorías', toBase: 4184 },
      { id: 'wh', symbol: 'Wh', nameEn: 'Watt-hours', nameEs: 'Vatio-hora', toBase: 3600 },
      { id: 'kwh', symbol: 'kWh', nameEn: 'Kilowatt-hours', nameEs: 'Kilovatio-hora', toBase: 3600000 },
      { id: 'btu', symbol: 'BTU', nameEn: 'BTU', nameEs: 'BTU', toBase: 1055.05585262 },
    ],
  },
  {
    id: 'power', nameEn: 'Power', nameEs: 'Potencia', defaultFrom: 'kw', defaultTo: 'hp',
    units: [
      { id: 'w', symbol: 'W', nameEn: 'Watts', nameEs: 'Vatios', toBase: 1 },
      { id: 'kw', symbol: 'kW', nameEn: 'Kilowatts', nameEs: 'Kilovatios', toBase: 1000 },
      { id: 'mw', symbol: 'MW', nameEn: 'Megawatts', nameEs: 'Megavatios', toBase: 1000000 },
      { id: 'hp', symbol: 'hp', nameEn: 'Horsepower', nameEs: 'Caballos de fuerza', toBase: 745.69987158 },
    ],
  },
  {
    id: 'angle', nameEn: 'Angle', nameEs: 'Ángulo', defaultFrom: 'deg', defaultTo: 'rad',
    units: [
      { id: 'deg', symbol: '°', nameEn: 'Degrees', nameEs: 'Grados', toBase: 1 },
      { id: 'rad', symbol: 'rad', nameEn: 'Radians', nameEs: 'Radianes', toBase: 180 / Math.PI },
      { id: 'grad', symbol: 'grad', nameEn: 'Gradians', nameEs: 'Gradianes', toBase: 0.9 },
      { id: 'turn', symbol: 'rev', nameEn: 'Revolutions', nameEs: 'Revoluciones', toBase: 360 },
    ],
  },
];

export function convertUnit(value: number, categoryId: string, fromId: string, toId: string): number {
  if (fromId === toId) return value;
  if (categoryId === 'temperature') {
    const c = fromId === 'c' ? value : fromId === 'f' ? ((value - 32) * 5) / 9 : value - 273.15;
    return toId === 'c' ? c : toId === 'f' ? (c * 9) / 5 + 32 : c + 273.15;
  }
  const cat = UNIT_CATEGORIES.find((x) => x.id === categoryId);
  if (!cat) return value;
  const from = cat.units.find((u) => u.id === fromId);
  const to = cat.units.find((u) => u.id === toId);
  if (!from || !to) return value;
  return (value * from.toBase) / to.toBase;
}
