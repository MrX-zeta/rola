# Reporte · Tarea 13 · Movimiento

**Estado:** esperando revisión · **Grafo leído:** 1.18.0 · **Rama:** `development`

Spec Kit completo en `specs/013-movimiento/` (`62a6a45`): specify, clarify, plan, tasks (36) y analyze. En el clarify Brian decidió dos cosas: la cascada nueva va en Biblioteca, Inicio y Buscar, y en Buscar las barras usan `primary` sin cambiar el resaltado del título.

| Commit | Grupo | Qué |
|---|---|---|
| `2ac6ee3` feat(motion) | Tokens y cascada | Todas las constantes de DEC-28 `pulido_2026_12` y DEC-36 en `RolaMotion`, con una línea que cita el pedido de Brian. Curva nueva `EaseInOut`. La cascada pasa a 40 ms entre filas, 300 ms por fila y 12 dp de subida, con la función pura `progresoCascada`. |
| `49662ba` feat(player) | Reproducir/pausa, repetir y aleatorio | Un solo `PlayButton` para la mini tarjeta y Reproduciendo: el ícono entra con fundido y crece desde 0.8; al mantener pulsado, el círculo baja a 0.92 con resorte. Repetir y aleatorio hacen un pulso, cambian de color y vibran. El «1» de repetir una entra creciendo encima de `ic_repeat`. |
| `5e79c62` feat(player) | Reproduciendo | La carátula se funde en 350 ms al cambiar de canción, el título y el artista en 200 ms, y los colores de la portada en 400 ms sin volver al neutro. Abrir y cerrar toman sus tiempos de las constantes. |
| `777ca60` feat(player) | Corazón | Al marcar: 0.6 → 1.25 → 1 (≈ 450 ms) y ráfaga de 600 ms. Al desmarcar: 250 ms, sin ráfaga. |
| `5bf30a8` feat(library) | Barras «sonando» | `EqualizerBars` y `LocalPlaying`. Las barras van en la fila actual de Biblioteca, álbum, artista, listas, Buscar (resultados y recientes) y la cola. El ecualizador fijo de la cola se quitó. |
| `5d6aa7e` feat(library) | Chips | El contenido se funde y se desplaza 16 dp hacia el lado del chip nuevo. El fondo del chip cambia en 200 ms. La cascada no se repite al cambiar de chip. |
| `cced2fd` feat(nav) | Entrar a lista, álbum y artista | Entran deslizando 24 dp desde la derecha con fundido (280 ms) y al volver salen hacia ella (200 ms). La raíz de Biblioteca no se mueve. |
| `841c5f3` feat(motion) | Borrado | `filaAnimada()`: la fila quitada sale fundiéndose, las demás suben con resorte y «Deshacer» la devuelve con un fundido. Va en la cola, listas, letras guardadas, Biblioteca · Canciones, álbum y artista. |
| `2cbeaac` fix(library) | Corrección | El encabezado de Canciones («35 canciones · Título A–Z») se dibujaba en medio de la lista, encima de las filas. El error venía de `5d6aa7e`: `AnimatedContent` apila su contenido en un `Box`. Lo encontré al revisar a mano y le agregué una prueba. |
| `2ef055e` fix(nav) | Corrección | Al volver a una pantalla hija con «reducir movimiento», el fundido ahora dura 100 ms (antes 150). Lo marcó la revisión de Ponytail. |

## Valores finales por animación
Cada valor está en `core/designsystem/Motion.kt` y se ajusta en una línea tras verlo en el Redmi.

| Animación | Normal | Con «reducir movimiento» |
|---|---|---|
| Cascada (Biblioteca, Inicio, Buscar) | 40 ms entre filas, 300 ms por fila, sube 12 dp, `EaseOut`; solo las primeras 8 filas (580 ms en total) | Filas en su sitio desde el primer cuadro |
| Reproducir/pausa · ícono | Fundido + escala 0.8 → 1 en 180 ms `EaseOut`; sale en 100 ms | Fundido de 100 ms |
| Reproducir/pausa · pulsar | Baja a 0.92 con resorte (amortiguación 0.8, rigidez 400) mientras se mantiene | Sin escala |
| Repetir y aleatorio | Pulso 1 → 0.85 (80 ms) → 1 con resorte, color en 200 ms y vibración ligera (`SegmentTick`) | Color en 100 ms, sin pulso; la vibración se mantiene |
| «1» de repetir una | Escala 0.6 → 1 + fundido en 150 ms; sale en 100 ms | Fundido de 100 ms |
| Reproduciendo · carátula | Fundido cruzado de 350 ms (también tras el gesto de deslizar) | 100 ms |
| Reproduciendo · título y artista | Entra en 200 ms, sale en 100 ms | Entra en 100 ms |
| Reproduciendo · colores de portada | 400 ms, sin pasar por el neutro | 100 ms |
| Reproduciendo · cerrar | 200 ms (abrir sigue con el resorte, ≈ 300 ms) | 100 ms |
| Corazón · marcar | 0.6 → 1.25 en 150 ms `EaseOut`, luego resorte (rebote 0.45, rigidez 800) a 1; ráfaga de 600 ms | Sin escala ni ráfaga |
| Corazón · desmarcar | 0.85 → 1 en 250 ms `EaseOut` | Sin escala |
| Barras «sonando» | 3 barras de 3 dp, de 4 a 16 dp; ciclos de 800, 950 y 1 100 ms `EaseInOut`, desfasados | Quietas a 10 dp (igual que en pausa) |
| Chips | Fundido + 16 dp hacia el chip nuevo en 250 ms `EaseOut`; la anterior sale en 100 ms; fondo del chip en 200 ms | Fundidos de 100 ms |
| Entrar a lista, álbum o artista | Fundido + 24 dp desde la derecha en 280 ms; vuelve en 200 ms; la de abajo se funde en 150 ms | Fundidos de 100 ms |
| Quitar una fila | Sale en 240 ms `EaseInOut`; las demás suben con resorte | Sin animación |
| «Deshacer» | Vuelve con fundido de 250 ms `EaseOut` | Sin animación |

## Decisiones
- **Reproduciendo no usa elemento compartido.** Ya crece desde la mini tarjeta (transformación de contenedor, `PlayerSheet`). Un elemento compartido de la carátula duplicaría ese movimiento. Solo se ajustaron los tiempos.
- **Buscar:** barras en `primary` y el título conserva el resaltado de la búsqueda (respuesta de Brian).
- **El pulso del botón de reproducir tarda ≈ 250 ms en volver** (resorte de la app). Es más largo que los 100–160 ms típicos de un botón; conviene sentirlo en el Redmi.
- **«1» de repetir una:** recurso nuevo `ic_repeat_digito.xml`, solo el trazo del «1» de `ic_repeat_one`. Se dibuja encima de `ic_repeat` para que entre animado; `ic_repeat_one` ya no se usa en Reproduciendo.
- **Pausar no recompone las pantallas:** `LocalPlaying` solo lo leen las barras, y la altura se lee al dibujar.
- **Inicio y Buscar usan la cascada nueva** porque comparten `Modifier.cascada` (respuesta de Brian).
- **En `RolaNavHost.kt` no se reindentó** el bloque que quedó dentro de `CompositionLocalProvider`, para no ensuciar el diff (un nivel de sangría de menos).
- **`review-animations` no aparece en la lista de skills** de esta sesión. Leí y apliqué su `SKILL.md` directamente (`.claude/skills/review-animations/`) sobre el diff de cada grupo.

## Pruebas
- **Unitarias (JUnit):** 154, sin fallos. Nuevas: `CascadaTest` (`progresoCascada` y `CASCADA_MS` = 580), `ChipsTest` (`direccionChip`) y `ChildTransitionTest` (con «reducir movimiento» la hija solo se funde).
- **Compose, nuevas o cambiadas:**
  - `LibraryScreenTest`: cascada y chips con y sin «reducir movimiento», y el encabezado arriba de la lista.
  - `NowPlayingTest`: el botón se hunde al pulsar, y con «reducir movimiento» no se hunde, el «1» no crece y la carátula no se mueve.
  - `FavoriteButtonTest`: pasa de más chico a más grande que el tamaño final.
  - `EqualizerBarsTest`: barras solo en la fila actual, y quietas en pausa y con «reducir movimiento».
  - `SavedLyricsScreenTest`: al quitar una letra las demás suben con animación, y al instante con «reducir movimiento».
- **Todas las de Compose en el emulador:** 147 de 147. La primera corrida completa se cayó en `RestorePlaybackTest.siSeBorroLaActualQuedaLaSiguienteDesdeElPrincipio`:
  - El error fue `ForegroundServiceDidNotStartInTimeException`: el servicio no llamó a tiempo a `startForeground`. El proceso se cerró y la corrida quedó a medias (32 pruebas).
  - Falló dos veces en la versión actual y pasó en la previa a la tarea 13 (`5d470d4`). Después pasó 4 de 4 en la versión actual.
  - La tarea 13 no tocó `core/media`. Lo tomo por intermitente, por el emulador lento y casi lleno (93 %).
  - Las otras 143 pasaron juntas en una corrida aparte (10 min).
- **Lint:** 0 errores y 7 avisos (la tarea 12 tenía 9).
- **`assembleDebug` y `assemblePerfil`:** correctos.

## Revisión a mano en `perfil` (emulador; el Redmi no apareció en adb)
- **Funciona:**
  - Cascada al entrar a Biblioteca y cambio entre los cuatro chips.
  - Cambio de canción con Reproduciendo abierto y reproducir/pausa.
  - Corazón, repetir (apagado → toda la cola → una, con el «1») y aleatorio.
  - Entrar a una lista y a un álbum y volver.
  - Quitar canciones de la cola y «Deshacer», que la devuelve a su lugar.
  - Barras en Biblioteca y en la cola. Con la música sonando cambian entre capturas; en pausa quedan quietas.
  - La música no se detuvo con ninguna acción de interfaz (INV-11).
- **Con «Quitar animaciones» y la app reiniciada:**
  - Las barras quedan quietas a media altura aunque suene la música.
  - Quitar y deshacer, reproductor, corazón, repetir, listas y chips funcionan sin animación.
- **Así lo encontré:** «reducir movimiento» se lee al dibujar el tema. Si se cambia el ajuste con Rola abierta, no se aplica hasta reabrirla. En ese caso las animaciones de Compose terminan al instante y las barras quedan quietas arriba, no a media altura. Ya era así desde la tarea 01; no lo cambié.
- **`gfxinfo` no sirve para juzgar:** el emulador dibuja por software (`ro.hardware.egl=emulation`). Dio 150 ms por cuadro al abrir y cerrar Reproduciendo y al desplazar, igual que en tareas anteriores. Solo hay 35 canciones, no 2 000. Hay que medir la fluidez en el Redmi.
- **Basura de pruebas en el emulador:** quedaron audios «Prueba … 1–4» en `Music/RolaPrueba`. Los dejó la corrida que se cayó y aparecen en la biblioteca y la cola. No son del usuario; se pueden borrar desde el emulador.

## Figma (design-critique)
Las capturas se compararon a ojo con 32:691, 51:2428, 34:1401 y 36:1590 (barras) y con 36:1465 (Reproduciendo).
- **Barras:**
  - Coinciden: tres barras de 3 dp, a la izquierda del ⋮ y a la misma distancia (≈ 16 dp del centro del ⋮ al borde de la última barra).
  - El título de la fila actual va en `primary` en Biblioteca y en el acento de la portada en la cola (36:1590).
  - Biblioteca y cola coinciden con Figma.
  - No revisé el tema claro (51:2428); el emulador está en oscuro.
- **Repetir y aleatorio:**
  - Como en 36:1465, el estado activo usa el acento de la portada y el inactivo `contentVariant`. No hay fondo ni punto.
  - DEC-28 habla de «fondo/color activo»; se implementó solo el color, igual que Figma.
- **Accesibilidad:** activo e inactivo se distinguen solo por color (WCAG 1.4.1). La descripción para TalkBack sí dice el estado («Repetir una canción», «Aleatorio encendido»). Igual que en Figma; no lo cambié.

## Capturas (`ai/handoff/capturas/`)
- `t13-barras-biblioteca.png`: Biblioteca · Canciones con «Brillo · Los Faros» sonando y las barras en `primary`.
- `t13-barras-cola.png`: la cola con las barras en el acento de la portada en «Sonando ahora».
- `t13-repetir-uno.png`: Reproduciendo con repetir una (el «1»), aleatorio encendido y el corazón marcado.
- Las animaciones no se ven en imagen: Brian las juzga en el teléfono.

## Cierre
- `/ponytail:ponytail-review` sobre todo el código de la tarea (`e969234..HEAD`). Dos hallazgos, los dos corregidos (`2cbeaac` y `2ef055e`). Antes solo se había corrido sobre la fase 1. Las demás fases se revisaron con `review-animations` antes de su commit, no con Ponytail.
- `git log` revisado: sin líneas de autoría de IA. Push a `origin development`.

## Propuestas para el grafo (no editado)
- **DEC-28 `repetir_aleatorio`:** dice «fondo/color activo», pero Figma (36:1465) y la app solo cambian el color. Propuesta: «el color activo cambia en 200 ms».
- **DEC-28 `reducir_movimiento`:** anotar que la vibración de repetir y aleatorio se mantiene con «reducir movimiento» (no es movimiento en pantalla).

## Dudas y pendientes para Brian
- **En el Redmi con `perfil`, juzgar todo lo de la tabla.** En especial:
  - la cascada, el corazón y la vuelta del botón de reproducir (≈ 250 ms);
  - las barras: si los ciclos de 800/950/1 100 ms se ven naturales;
  - la fluidez con 2 000 canciones (`gfxinfo` del emulador no sirve).
- **«Reducir movimiento» con la app abierta:** ¿escuchar el cambio del ajuste en vivo? Hoy hay que reabrir Rola. Sería una tarea aparte.
- **Activo/inactivo solo por color** en repetir y aleatorio: ¿agregar un punto o un fondo? Figma no lo tiene.
- **Tema claro:** falta ver las barras en `primary` claro (51:2428).
- **`RestorePlaybackTest`** falla a veces en el emulador lleno (servicio en primer plano fuera de tiempo). Si vuelve a pasar con espacio libre, revisarlo como error propio.
