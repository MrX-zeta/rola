# Investigación: Movimiento

Los valores vienen de DEC-28 `pulido_2026_12` y DEC-36; aquí solo se decide **cómo**.

## 1. Tokens
- **Decisión**: constantes con nombre dentro de `RolaMotion`, agrupadas por animación, con una línea que cita el pedido de Brian. Curva nueva `EaseInOut` (la de borrado y barras). Las pantallas solo usan nombres.
- **Por qué**: FR-001 / SC-003: cambiar un tiempo es una línea.
- **Alternativa**: un objeto por pantalla. Descartada: reparte los valores.

## 2. Cascada
- **Decisión**: mismo reloj (`rememberRelojCascada`, `Modifier.cascada`) con escalón 40, fila 300, subida 12 dp; el cálculo por fila pasa a una función pura `progresoCascada(k, ms)` probada con JUnit. Vale para Biblioteca, Inicio y Buscar (Brian). En Biblioteca se guarda «ya desplegada» como booleano: cambiar de chip no la repite.
- **Alternativa**: un reloj por fila. Descartada: 8 animaciones donde basta una.

## 3. Reproducir/pausa
- **Decisión**: un solo `PlayButton(isPlaying, c, onToggle, size)` para mini tarjeta (44 dp) y Reproduciendo (80 dp). Ícono con `AnimatedContent`: entra fundido + escala 0.8 → 1 en 180 ms, sale con fundido corto. Al pulsar, `Modifier.alPulsar(interactionSource)`: escala 0.92 con resorte, leída en `graphicsLayer`.
- **Por qué**: hoy hay dos copias casi iguales; el resorte retoma desde donde va si se suelta a medias.

## 4. Repetir y aleatorio
- **Decisión**: pulso 1 → 0.85 → 1 con `Animatable` (bajada corta + resorte de vuelta) al tocar; color con `animateColorAsState` 200 ms; háptica `SegmentTick`. Repetir dibuja siempre `ic_repeat` y encima `ic_repeat_digito` dentro de `AnimatedVisibility` (escala 0.6 → 1 + fundido 150 ms). Con reducir movimiento: color sin pulso; el «1» aparece con fundido ≤ 100 ms.
- **Alternativa**: `AnimatedContent` entre `ic_repeat` y `ic_repeat_one`. Descartada: escalaría también las flechas, no solo el «1».

## 5. Reproduciendo
- **Decisión**: la carátula en `Crossfade(song)` de 350 ms dentro de la caja que se arrastra (el gesto sigue igual); título y artista en `AnimatedContent` por id de canción, 200 ms; `rememberCoverColors` anima 400 ms y ya no vuelve al color neutro antes de cada portada (solo si la nueva no trae portada).
- **Abrir/cerrar**: `PlayerSheet` ya es una transformación de contenedor desde la tarjeta (tarea 02) que sigue al dedo; no se agrega un elemento compartido. Se ajusta: cerrar 200 ms `EaseOut` (ya está), abrir con resorte ≈ 300 ms (ya está), reducir movimiento a 100 ms. Se mide en `perfil` con `gfxinfo`; el resultado va al reporte.
- **Alternativa**: `SharedTransitionLayout`. Descartada: duplicaría lo que el recorte animado ya hace y obliga a mover la capa al `NavHost`.

## 6. Corazón
- **Decisión**: al marcar, `snapTo(0.6)`, subida a 1.25 en ~150 ms `EaseOut`, resorte `dampingRatio 0.45` a 1 (≈ 300 ms): ≈ 450 ms. Ráfaga 600 ms. Al desmarcar, 0.85 → 1 en 250 ms, sin ráfaga ni háptica nueva. Reducir movimiento: solo relleno (y la háptica de hoy).

## 7. Barras
- **Decisión**: `EqualizerBars(color)` en `core/designsystem`: 15 × 16 dp, tres barras de 3 dp con 3 dp de separación y esquina 1.5 dp (Figma 32:691), dibujadas en `drawBehind`. Si suena y no hay reducir movimiento, `rememberInfiniteTransition` con ciclos 800 / 950 / 1 100 ms y `EaseInOut`, altura 4 ↔ 16 dp; los valores se leen solo al dibujar, la fila no recompone. En pausa o con reducir movimiento: 10 dp quietas.
- **Si suena**: `LocalPlaying` (compositionLocalOf, no static) que provee `RolaNavHost`; solo lo lee el componente, así que solo la fila actual recompone al pausar.
- **Lugar**: a la izquierda del ⋮, desplazado 8 dp hacia el margen interno del botón para quedar a 4 dp del ícono (Figma). Cola: reemplaza el ecualizador fijo con el acento de la portada. Buscar: color `primary` sin cambiar el título (Brian).
- **Sin semántica**: la fila ya dice el título; no se agrega ruido al lector.

## 8. Chips
- **Decisión**: `AnimatedContent(pestana)`: entra `fadeIn` + `slideInHorizontally` 16 dp desde el lado del chip nuevo, sale fundido + 16 dp al otro lado, 250 ms `EaseOut`. Dirección con una función pura `direccionChip(de, a)` = signo del orden en `LibraryTab`. Fondo y texto del chip con `animateColorAsState` 200 ms. Los estados de las listas ya viven fuera, así que cada pestaña conserva su posición. Reducir movimiento: fundido 100 ms.
- **Nota**: el desplazamiento de `slideIn` se aplica al colocar (no remide); se acepta.

## 9. Entrar a lista, álbum y artista
- **Decisión**: `enterTransition`/`popExitTransition` propios en los tres `composable` (lista y Favoritas comparten ruta): entra 24 dp desde la derecha + fundido, 280 ms `EaseOut`; al volver sale 24 dp a la derecha + fundido, 200 ms. Con reducir movimiento, fundido 100 ms. La raíz de Biblioteca sigue fuera del `NavHost` y no cambia.

## 10. Borrado
- **Decisión**: `LazyItemScope.filaAnimada()` en `Motion.kt`: `animateItem(fadeInSpec = tween(250), placementSpec = resorte, fadeOutSpec = tween(240, EaseInOut))`; con reducir movimiento, ninguno. Se usa en cola (ya usa `animateItem` dentro de `ReorderableItem`), lista/Favoritas, letras descargadas, Biblioteca · Canciones, álbum y artista. La fila sale fundiéndose mientras las demás suben con resorte; «Deshacer» la devuelve con fundido de entrada.
- **Riesgo**: el arrastre de la cola usa la colocación animada; se prueba a mano y con `QueueScreenTest`.
- **Alternativa**: `AnimatedVisibility` con `shrinkVertically` por fila. Descartada: necesita guardar filas «saliendo» fuera de la lista real; `animateItem` ya lo hace.
