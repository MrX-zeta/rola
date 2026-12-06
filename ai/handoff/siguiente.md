# Tarea 13 · Movimiento

**Estado:** esperando revisión
**Escrita:** 2026-12-06 · sesión de diseño
**Rama:** `development`. En worktree: actualízalo con `origin/development` antes de empezar y al final sube tu rama a `origin development`.
**Grafo:** 1.18.0 · **Spec Kit:** una sola spec `specs/013-movimiento/`.
**Ponytail:** off del `/speckit-specify` al `/speckit-analyze`; full el resto. Detente y pide a Brian que lo cambie en cada vuelta.
**Dispositivo:** emulador; si el Redmi aparece en adb, instálale `perfil` al final. **Las animaciones se juzgan en `perfil`, nunca en `debug`** (DEC-28 `fluidez`).
**Skills:** `figma-design-to-code` antes de leer las barras en Figma; `animate` para construir cada animación (sus ejemplos son web: aplica sus decisiones —si animar, curva, duración, interrupción, salida— con las APIs de Compose); `review-animations` sobre el diff de cada grupo; `design-critique` (plugin «design») para las barras de «sonando» y el estado activo de repetir y aleatorio, comparando tu captura con Figma y anotando las diferencias en el reporte. No uses `improve-animations`.

## Respuestas a la tarea 12
- **Aprobada** sin cambios. «Cambiar letra» queda en Letras (SCR-60); DEC-11, DEC-33, DEC-34 y DEC-35 ya llevan lo implementado (grafo 1.18.0).
- Brian aún no corre Maestro ni probó el cierre deslizando en el Redmi; no es parte de esta tarea.

## Paso 0 · Comprobación
- `git log --oneline -3` incluye `docs: sesión de diseño tarea 13`. Si no, detente.

---
## Lectura obligatoria
- Grafo: **DEC-28** (en especial `detalles.pulido_2026_12`: ahí está cada animación con sus valores), **DEC-36** (barras), DEC-29 (corazón), DEC-04 (gestos de Reproduciendo), DEC-24, DEC-09, INV-06 (reducir movimiento), INV-11.
- Código existente: `core/designsystem/Motion.kt` (`RolaMotion`, `LocalReduceMotion`), `feature/library/Cascada.kt`, `feature/player/` (`PlayerSheet`, `NowPlayingScreen`, `FavoriteButton`, `MiniPlayer`, `QueueScreen`, `CoverColors`), `navigation/RolaNavHost.kt`. Reutiliza tokens, curvas y el reloj de la cascada; no inventes otros.
- Figma: barras de «sonando» en la fila actual de Biblioteca (oscuro 32:691, claro 51:2428), de lista (34:1401 / 51:3969) y en la cola (36:1590). Usa `figma-design-to-code`.
- Contexto de Brian: la cascada «sale muy rápido y brusco»; el cambio de canción en Reproduciendo es brusco y sin animación; el corazón dura muy poco; faltan animaciones al borrar, al entrar a una lista, al tocar repetir y aleatorio, y al cambiar de chip en Biblioteca; las barras de la cola no se mueven y no hay barras en Biblioteca.

---
## Pasos 1 a 5 · Spec (Ponytail off)
`/speckit-specify` con este texto:
> Quiero que los movimientos de Rola se sientan suaves y claros, sin ser lentos: 1) la cascada de canciones al entrar a Biblioteca es más pausada; 2) en Reproduciendo, al cambiar de canción la carátula, el título, el artista y los colores se funden, y la pantalla sube y baja con suavidad desde la mini tarjeta; 3) el ícono de reproducir/pausa se transforma y el botón responde al toque; 4) el corazón de favoritos dura lo suficiente para apreciarse; 5) al borrar una fila (cola, lista, letras descargadas, canción) sale con animación y las demás suben, y «Deshacer» la devuelve con animación; 6) al entrar a una lista, álbum o artista la pantalla entra deslizando; 7) los botones repetir y aleatorio responden al toque y cambian de estado con animación; 8) al cambiar entre Listas, Álbumes, Artistas y Canciones el contenido se funde con un pequeño desplazamiento; 9) la canción que suena lleva tres barras que se mueven, en la cola y en Biblioteca, listas, álbum, artista, Favoritas y Buscar. Con «reducir movimiento» todo es instantáneo o un fundido muy corto.

`/speckit-clarify`: usa los valores de `pulido_2026_12` de DEC-28 como propuesta y no preguntes lo que ya dice el grafo. Pregunta a Brian solo lo que de verdad cambie el resultado. Propuestas:
- **Todos los valores van en un solo lugar** (`Motion.kt`, constantes con nombre, un comentario con el pedido de Brian) para poder ajustar tiempos en una línea después de verlos en el Redmi. Sin números mágicos en las pantallas.
- **Cascada:** reemplaza `ESCALON_MS`/`FILA_MS` por 40 ms de escalón y 300 ms por fila, subida de 12 dp, `EaseOut`, máximo 8 filas. El «tope de 300 ms» de DEC-28 es **por elemento**; documéntalo. Sigue sin repetirse al cambiar de chip y sin cascada con reducir movimiento.
- **Reproduciendo:** el cambio de canción con `Crossfade`/`AnimatedContent` sobre la carátula (350 ms) y el texto (200 ms); los colores de `CoverColors` con `animateColorAsState` (400 ms). Abrir y cerrar sigue al dedo, es interrumpible y respeta DEC-04; si hoy ya sube desde la mini tarjeta, ajusta tiempos (300 ms entrada, 200 ms salida) y no la rehagas. **Decide con medición** si un elemento compartido cuesta lo razonable; si no, deslizamiento vertical + fundido.
- **Reproducir/pausa:** fundido + escala 0.8→1 en 180 ms (`AnimatedContent` o `Crossfade` del ícono) en la mini tarjeta y en Reproduciendo; al pulsar, escala 0.92 con resorte y vuelve al soltar.
- **Corazón:** al marcar, escala 0.6→1.25→1 con resorte (`dampingRatio` ≈ 0.45), ≈ 450 ms, más la ráfaga existente alargada a ≈ 600 ms; al desmarcar, 250 ms sin ráfaga. Es la excepción documentada a los 300 ms. Mantén la vibración ligera y el cambio simple con reducir movimiento.
- **Borrado:** `Modifier.animateItem()` con salida de fundido + colapso de altura de 240 ms (curva de entrada y salida) y reubicación de las demás con resorte; «Deshacer» devuelve la fila con entrada de 250 ms. Aplica a quitar de la cola, quitar de una lista, letras descargadas (SCR-71) y canción borrada del teléfono. Revisa que el arrastre para reordenar la cola (DEC-24) no se rompa.
- **Entrar a una lista/álbum/artista:** transiciones del `NavHost` solo para pantallas hijas: entran 24 dp desde la derecha con fundido en 280 ms; salen en 200 ms; al volver, al revés. Con reducir movimiento, fundido de 100 ms. La raíz de Biblioteca **no se anima ni se saca de la composición** (DEC-28 `biblioteca_fuera_del_navhost`); el fundido entre pestañas que ya existe no cambia.
- **Repetir y aleatorio:** pulso de escala 1→0.85→1 con resorte al tocar y cambio de color/fondo en 200 ms; repetir (OFF→ALL→ONE): el «1» entra con escala 0.6→1 y fundido de 150 ms; vibración ligera.
- **Chips de Biblioteca:** `AnimatedContent` con fundido cruzado + desplazamiento horizontal de 16 dp hacia el lado del chip nuevo (según el orden Listas, Álbumes, Artistas, Canciones), 250 ms; el fondo lima del chip cambia en 200 ms; sin cascada. La barra de abecedario y el scroll de cada pestaña conservan su posición.
- **Barras (DEC-36):** un componente `EqualizerBars` (3 barras de 3 dp, 4 a 16 dp de alto, ciclo de 800 a 1 100 ms desfasado por barra con `rememberInfiniteTransition`, `EaseInOut`) con color del título de la fila; **solo la fila actual lo lleva** y solo anima mientras suena; en pausa quedan quietas a media altura; con reducir movimiento, quietas. Se coloca a la izquierda del ⋮ con 4 dp de separación (el título se acorta antes). Reemplaza el ecualizador estático actual de la cola.

`/speckit-plan`, `/speckit-tasks`, `/speckit-analyze`. Commit `docs(spec): 013 movimiento`. Detente y pide a Brian que pase Ponytail a **full**.

---
## Paso 6 · `/speckit-implement` (Ponytail full)
Un commit por grupo, en este orden (de lo más usado a lo menos), cada uno con `review-animations` antes de hacer commit:
1. **Tokens y cascada** (`feat(motion)`): constantes nuevas en `Motion.kt`; cascada más pausada.
2. **Reproducir/pausa y botones repetir/aleatorio** (`feat(player)`).
3. **Reproduciendo** (`feat(player)`): cambio de canción, colores, abrir/cerrar.
4. **Corazón** (`feat(player)`).
5. **Barras de «sonando»** (`feat(player)`, `feat(library)`): componente, cola y todas las listas de DEC-36.
6. **Chips de Biblioteca** (`feat(library)`).
7. **Entrar a lista, álbum y artista** (`feat(nav)`).
8. **Borrado** (`feat(motion)`): cola, listas, letras descargadas, canción borrada.

Reglas para todas:
- **Qué se anima:** `transform` y `opacity` (`graphicsLayer`); nunca propiedades de layout por cuadro salvo el colapso de altura del borrado, que debe usar `animateItem`/`AnimatedVisibility` y no medir cada cuadro a mano.
- **Interrumpibles:** si el usuario toca otra vez a medias, sigue desde donde va (resortes), sin saltos.
- **Reducir movimiento (INV-06):** una prueba por grupo que verifique que con `LocalReduceMotion = true` no hay desplazamiento ni escala (instantáneo o fundido ≤ 100 ms).
- **Fluidez:** nada de recomposiciones por cuadro (lee los valores animados en `graphicsLayer {}`/`drawBehind {}` y no en el cuerpo del composable); las barras no recomponen la fila. Compruébalo en `perfil` con la biblioteca de 2 000 canciones del emulador y anota si notas saltos.
- **No rompas** el arrastre de la cola, los gestos de DEC-04, el cierre deslizando de DEC-35 ni que la música siga sonando al abrir y cerrar capas (INV-11).
- **Pruebas:** JUnit de las funciones puras (por ejemplo cuántas filas entran en cascada y su retraso por índice, el desplazamiento según el orden de los chips); Compose de que las barras solo existen en la fila actual y de reducir movimiento. Las animaciones en sí se prueban a mano.
- Registra en el reporte, por animación, el valor final (duración y curva) y cualquier decisión que hayas tomado midiendo.

---
## Paso final · Comprobaciones y reporte
- `./gradlew :app:assembleDebug :app:assemblePerfil :app:testDebugUnitTest :app:lintDebug` y todas las pruebas de Compose tras el último cambio (si el emulador se cae por falta de espacio, dilo y córrelas por partes).
- A mano en `perfil` (Redmi si aparece en adb; si no, emulador): cascada, cambio de canción con la pantalla Reproduciendo abierta, reproducir/pausa, corazón, quitar una canción de la cola con «Deshacer», entrar a una lista y volver, repetir y aleatorio, cambiar entre los cuatro chips, barras en la cola y en Biblioteca (con la música sonando y en pausa), y todo con «Quitar animaciones» activado.
- Capturas en `ai/handoff/capturas/`: `t13-barras-biblioteca.png`, `t13-barras-cola.png`, `t13-repetir-uno.png`. (Las animaciones no se capturan en imagen: Brian las juzga en su teléfono.)
- `/ponytail:ponytail-review`, `git log` sin autoría de IA, push a `origin development`. Reporte con la tabla de valores finales por animación, decisiones, lo que no se pudo probar y estado «esperando revisión».
