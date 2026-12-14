# ross_calculator — Rossmel's Calculator

Monorepo de **Rossmel's Calculator**: suite completa de 11 calculadoras con la identidad visual `ross_brand` (oscuro OLED `#000000` + `#afff00` y claro `#f3f3f3` + `#8002fe`).

## Estructura

- `android/` — Aplicación nativa para Android (Kotlin + Jetpack Compose, `com.rossmel.calculator`).
- `web/` — Versión web con SEO y descarga de la app (Fase 2).

## Modos incluidos

1. **Básica** (anclada en barra inferior)
2. **Científica** (funciones trigonométricas, inversas, hiperbólicas, logaritmos, memoria y `ANS`)
3. **Conversor de Unidades** (12 categorías, edición bidireccional)
4. **IMC y Salud** (IMC, peso ideal y tasa metabólica basal)
5. **Programador** (`HEX / DEC / OCT / BIN`, 64/32/16/8 bits, bit a bit)
6. **Divisas** (166 monedas vía `open.er-api.com`, caché 24h y modo offline)
7. **Finanzas** (interés compuesto, préstamos/cuotas, descuentos y propinas)
8. **Graficadora 2D** (múltiples funciones `f(x)`, zoom, pan y trazado de puntos)
9. **Matrices y Ecuaciones** (matrices hasta 4×4, cuadráticas y sistemas 2×2 / 3×3)
10. **Fechas** (diferencia entre fechas, sumar/restar intervalos y calculadora de edad)
11. **Estadística** (media, mediana, moda, varianza, desviación estándar y cuartiles)
