# Investigación: Onboarding animado

## 1. ¿Qué es la «vista actual»?
- **Decisión**: `pager.settledPage == pagina`. Una `LaunchedEffect(activa)` por vista: arranca al asentarse y se cancela al salir.
- **Por qué**: `currentPage` cambia a mitad del gesto; `settledPage` solo cuando el pager se detiene, así la vecina que se ve a medias no empieza (spec, caso límite 1). Cancelar la corrutina detiene el bucle sin trabajo fuera de pantalla.
- **Alternativas**: `currentPage` (empieza a mitad del gesto); un `snapshotFlow` por vista (más código para lo mismo).

## 2. Abanico
- **Decisión**: un `Animatable` de progreso `p` 0→1 con `spring(dampingRatio = 0.6, stiffness = 200)` (≈ 500 ms hasta asentarse). Una función pura da la pose: giro `±10° · p`, desplazamiento horizontal desde el centro de la del frente (apiladas) hasta su lugar de Figma `(1 − p) · ±71 dp`, escala del frente `0.94 + 0.06 · p`. El botón de reproducir: su propio `Animatable` de escala 0→1 con `spring(dampingRatio = 0.5, stiffness = 400)`, lanzado a los 250 ms.
- **Por qué**: un solo valor por grupo, leído en `graphicsLayer` (sin recomponer). El resorte con rebote leve es lo que pide DEC-28; el progreso puede pasar de 1 un poco, y eso es el rebote.
- **Valores**: ±71 dp sale de Figma (centro de la del frente x = 170; laterales x = 99 y 241).
- **Alternativas**: `updateTransition` con tres estados (más código); `animateFloatAsState` (no se reinicia con facilidad al volver a la vista).

## 3. Paralaje
- **Decisión**: en el `graphicsLayer` de cada carátula, `translationX = −d · factor · ancho`, con `d` el desplazamiento de la página respecto al centro leído al dibujar. Factores: izquierda 0.10, frente 0.20, derecha 0.30; el botón sigue a la del frente.
- **Por qué**: distinto por carátula (profundidad); al soltar sin cambiar, `d` vuelve a 0 con el pager y la carátula vuelve sola.

## 4. Letra
- **Decisión**: índice `i` (empieza en 1, la línea resaltada del diseño). Cada 2.2 s, `i + 1`; si `i` era la última, la ventana se funde (250 ms), `i` vuelve a 1 y se funde de vuelta. La ventana tiene el alto de tres líneas normales y una activa de dos renglones más los espacios (como el diseño) y recorta; la columna se desplaza con `spring(dampingRatio = 0.85, stiffness = 200)` (≈ 400 ms) hasta que la línea `i − 1` quede arriba. Opacidad por distancia con signo: activa en `primary`; +1 → 1; −1 → 0.6; resto → 0.4 (Figma).
- **Por qué**: solo la ilustración de la letra lee `i`, así que cada 2.2 s se recompone ella y no la pantalla. El desplazamiento se lee al dibujar.
- **Líneas inventadas** (originales, sin versos de canciones reales): «late la luz en la ventana», «nadie se quiere ir», «la noche apenas comienza», «y seguimos aquí».

## 5. Cronómetro
- **Decisión**: segundos desde 84; cada 1 s, +1 mientras la vista es la actual; texto `m:ss`. Fuente `timeSmall` (mono del tema, como hoy).

## 6. Sin conexión
- **Decisión**: secuencia en una sola corrutina: círculo `0.9 → 1` en 200 ms; espera 150 ms; raya `0 → 1` en 450 ms (`EaseInOut`); tarjeta `0 → 1` en 250 ms (`EaseOut`) con subida de 12 dp y fundido. La raya (gruesa del color del círculo y fina encima) se dibuja de `a` a `lerp(a, b, p)`.
- **Por qué**: «de arriba hacia abajo» es de `a` (44, 40) a `b` (106, 112), el trazo de hoy.

## 7. Reducir movimiento
- **Decisión**: todos los progresos nacen en su valor final y los efectos no se lanzan; `i = 1` y 84 s fijos. Se conserva el fundido entre páginas que ya existe (FR-015 de la spec 003).

## 8. Observación en pruebas
- **Decisión**: llaves de semántica propias (`SemanticsPropertyKey`) dentro de `clearAndSetSemantics` para línea activa, segundos, progreso de la raya y del abanico. Los servicios de accesibilidad no leen llaves desconocidas: nada se anuncia.
- **Alternativas**: `testTag` con el valor (se mezcla con las etiquetas de la pantalla); capturas de píxeles (frágil).
