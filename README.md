# ross_calculator

Monorepo de **ross_calculator** (`v2.2.0`): suite completa de **11 calculadoras** disponible como **app Android nativa** y **web estática bilingüe (ES/EN)** con la identidad visual `ross_brand` (oscuro OLED `#000000` + `#afff00` y claro `#f3f3f3` + `#8002fe`).

- **Web en vivo:** https://calc.rossmel.com/
- **Descarga Android (APK v2.2.0, 2.5 MB):** https://github.com/rossmelabasto/ross_calculator/releases/latest/download/ross_calculator.apk
- **Portafolio:** https://rossmel.com

## Estructura del monorepo

```
ross_calculator/
├── android/   # App nativa Kotlin + Jetpack Compose (com.rossmel.calculator)
└── web/       # Sitio estático Astro 5 + Tailwind v4 + SEO (calc.rossmel.com)
```

## Los 11 modos incluidos (Android + Web)

1. **Básica** — porcentajes contextuales (`100 + 10% = 110`), memoria (`MC/MR/M+/M-`), historial persistente y exportación PDF (Android)
2. **Científica** — trigonometría directa/inversa/hiperbólica, `RAD/DEG`, `2nd`, `log/ln/log2`, factoriales (`5!`), `mod`, `ANS` y multiplicación implícita
3. **Conversor de Unidades** — 12 categorías (longitud, área, temperatura, volumen, masa, datos, velocidad, tiempo, presión, energía, potencia, ángulo)
4. **Divisas** — 166 monedas vía `open.er-api.com` (incluye `BOB`), caché diaria de 24 h y respaldo offline
5. **IMC y Salud** — IMC con barra de rangos, peso saludable estimado y TMB (Mifflin-St Jeor) con datos persistidos localmente
6. **Programador** — `HEX / DEC / OCT / BIN` sincronizados, 64/32/16/8 bits con signo y operaciones bit a bit (`AND`, `OR`, `XOR`, `NOT`, `NAND`, `NOR`, `<<`, `>>`)
7. **Graficadora 2D** — hasta 3 funciones `f(x)` simultáneas, zoom/pan, trazado de coordenadas `(x, y)` y exportación PNG en web
8. **Matrices y Ecuaciones** — matrices 2×2 a 4×4 (`A+B`, `A−B`, `A×B`, `Det`, `Traza`, `Aᵀ`, `A⁻¹`) y ecuaciones (lineal, cuadrática con raíces complejas, sistemas 2×2 y 3×3)
9. **Finanzas** — interés compuesto con aportes mensuales, préstamos/cuotas y descuentos con IVA/propina
10. **Fechas** — diferencia entre fechas, sumar/restar intervalos y calculadora de edad exacta
11. **Estadística** — media, mediana, moda, varianza/desviación muestral y poblacional, cuartiles Q1/Q2/Q3/IQR y gráfico de barras

## Desarrollo y build

### Android (`android/`)
Requiere Android SDK (API 36) y JDK 21:
```bash
cd android
JAVA_HOME=/usr/lib/jvm/java-21-openjdk ./gradlew testDebugUnitTest assembleRelease --no-daemon
```
Para firma `release`, colocar el archivo de propiedades en `android/keystore.properties` o `~/Documents/secretos/ross_calculator-keystore.properties` (nunca versionado).

### Web (`web/`)
```bash
cd web
npm install
npm test        # tests unitarios de motores TS
npm run check   # validación Astro + TypeScript
npm run build   # genera dist/ (23 páginas estáticas + sitemap-index.xml)
```

## Actualizaciones in-app (Android)
La app consulta `https://calc.rossmel.com/app/version.json` (con fallback a GitHub Releases `rossmelabasto/ross_calculator`) y descarga e instala el APK nuevo desde la propia aplicación.

## Licencia

[MIT](LICENSE)
