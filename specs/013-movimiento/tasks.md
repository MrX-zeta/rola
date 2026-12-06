# Tareas: Movimiento

**Entrada**: [plan.md](plan.md), [spec.md](spec.md), [research.md](research.md), [quickstart.md](quickstart.md)

Las fases siguen el orden de commits de la tarea 13 (de lo más usado a lo menos), no el de prioridad de las historias. Cada fase termina con `review-animations` sobre su diff y un commit. Rutas relativas a `app/src/main/java/com/luis/rola/` salvo que se diga otra cosa; pruebas en `app/src/test/...` (JUnit) y `app/src/androidTest/...` (Compose).

## Fase 1 · Tokens y cascada (`feat(motion)`)

- [X] T001 Agregar a `RolaMotion` las constantes con nombre de DEC-28 `pulido_2026_12` y DEC-36 (cascada, Reproduciendo, reproducir/pausa, corazón, borrado, entrar a lista, repetir/aleatorio, chips, barras, reducido 100 ms) y la curva `EaseInOut`, con una línea que cita el pedido de Brian, en `core/designsystem/Motion.kt`
- [X] T002 [US6] Cambiar la cascada a escalón 40 ms, 300 ms por fila y subida 12 dp; sacar el cálculo por fila a la función pura `progresoCascada(k, ms)` en `feature/library/Cascada.kt`
- [X] T003 [P] [US6] Prueba JUnit de `progresoCascada` (inicio, fila 0 a 300 ms, fila 7 con su retraso, fuera de las 8, `CASCADA_MS` = 580) en `app/src/test/java/com/luis/rola/feature/library/CascadaTest.kt`
- [X] T004 [US6] Prueba Compose: con `LocalReduceMotion = true` la fila de la cascada ya está en su sitio y opaca en el primer cuadro, en `app/src/androidTest/java/com/luis/rola/feature/library/LibraryScreenTest.kt`

## Fase 2 · Reproducir/pausa, repetir y aleatorio (`feat(player)`)

- [X] T005 [US3] Agregar `Modifier.alPulsar(interactionSource, reduce)` (escala 0.92 con resorte al mantener, leída en `graphicsLayer`) en `core/designsystem/Motion.kt`
- [X] T006 [US3] Hacer de `PlayButton` el botón único (ícono con fundido + escala 0.8 → 1 en 180 ms, `alPulsar`) en `feature/player/NowPlayingScreen.kt` y usarlo en la mini tarjeta con 44 dp en `feature/player/MiniPlayer.kt`
- [X] T007 [P] [US3] Crear `app/src/main/res/drawable/ic_repeat_digito.xml` con solo el trazo del «1» de `ic_repeat_one`
- [X] T008 [US3] `ModeButton`: pulso 1 → 0.85 → 1 con resorte, color 200 ms, háptica ligera; repetir dibuja `ic_repeat` y el «1» en `AnimatedVisibility` (escala 0.6 → 1 + fundido 150 ms) en `feature/player/NowPlayingScreen.kt`
- [X] T009 [US3] Prueba Compose: con reducir movimiento, pulsar reproducir y tocar repetir no escala el ícono ni el botón, en `app/src/androidTest/java/com/luis/rola/feature/player/NowPlayingTest.kt`

## Fase 3 · Reproduciendo (`feat(player)`)

- [X] T010 [US2] Carátula en `Crossfade` de 350 ms por canción dentro de `SwipeableCover`, y título/artista en `AnimatedContent` de 200 ms, en `feature/player/NowPlayingScreen.kt`
- [X] T011 [US2] Colores de portada a 400 ms y sin volver al neutro entre portadas en `feature/player/CoverColors.kt`
- [X] T012 [US2] Tiempos de abrir/cerrar desde las constantes; con reducir movimiento, 100 ms, en `feature/player/PlayerSheet.kt`
- [X] T013 [US2] Prueba Compose: con reducir movimiento, cambiar de canción no desplaza ni escala la carátula, en `app/src/androidTest/java/com/luis/rola/feature/player/NowPlayingTest.kt`
- [X] T014 [US2] Medir en `perfil` abrir/cerrar Reproduciendo (`gfxinfo`) y anotar la decisión del elemento compartido para el reporte

## Fase 4 · Corazón (`feat(player)`)

- [X] T015 [US6] Marcar: 0.6 → 1.25 → 1 (≈ 450 ms) y ráfaga 600 ms; desmarcar 250 ms sin ráfaga, en `feature/player/FavoriteButton.kt`
- [X] T016 [US6] Ajustar `app/src/androidTest/java/com/luis/rola/feature/player/FavoriteButtonTest.kt` (pasa de más chico a más grande; con reducir movimiento no escala)

## Fase 5 · Barras «sonando» (`feat(player)`, `feat(library)`)

- [X] T017 [US1] Crear `EqualizerBars(color)` y `LocalPlaying` en `core/designsystem/EqualizerBars.kt` (Figma 32:691: 3 barras de 3 dp, separación 3 dp, esquina 1.5 dp; 4–16 dp; ciclos 800/950/1 100 ms `EaseInOut`; quietas a 10 dp en pausa o con reducir movimiento; dibujadas sin recomponer)
- [X] T018 [US1] Proveer `LocalPlaying` con `playerState.isPlaying` en `navigation/RolaNavHost.kt`
- [X] T019 [US1] Barras en la fila actual junto al ⋮ (a 4 dp del ícono) en `SongItem` de `feature/library/SongMenu.kt` y en `TrackItem` de `feature/library/AlbumScreen.kt`
- [X] T020 [US1] Buscar: pasar la canción actual y marcar resultados y recientes con barras `primary` sin cambiar el título, en `feature/search/SearchScreen.kt` y `navigation/RolaNavHost.kt`
- [X] T021 [US1] Cola: reemplazar el ecualizador fijo por `EqualizerBars(colors.accent)` en `feature/player/QueueScreen.kt`
- [X] T022 [US1] Prueba Compose: solo la fila actual tiene barras y con reducir movimiento no cambian de alto, en `app/src/androidTest/java/com/luis/rola/core/designsystem/EqualizerBarsTest.kt`
- [X] T023 [US1] `design-critique` de las barras (captura vs Figma 32:691 / 51:2428 / 34:1401 / 36:1590) y del estado activo de repetir y aleatorio; diferencias al reporte

## Fase 6 · Chips de Biblioteca (`feat(library)`)

- [X] T024 [US5] Función pura `direccionChip(de, a)` y `AnimatedContent` del contenido (fundido + 16 dp, 250 ms; reducir movimiento: fundido 100 ms); la cascada se guarda como «ya desplegada» y no se repite al cambiar de chip, en `feature/library/LibraryScreen.kt`
- [X] T025 [US5] Fondo y texto del chip con transición de 200 ms en `feature/library/LibraryScreen.kt`
- [X] T026 [P] [US5] Prueba JUnit de `direccionChip` en `app/src/test/java/com/luis/rola/feature/library/ChipsTest.kt`
- [X] T027 [US5] Prueba Compose: con reducir movimiento cambiar de chip no desplaza el contenido, en `app/src/androidTest/java/com/luis/rola/feature/library/LibraryScreenTest.kt`

## Fase 7 · Entrar a lista, álbum y artista (`feat(nav)`)

- [X] T028 [US5] Transiciones de entrada y de vuelta (24 dp + fundido, 280/200 ms; reducir movimiento 100 ms) en los `composable` de lista, álbum y artista de `navigation/RolaNavHost.kt`; la raíz de Biblioteca y el fundido entre pestañas no cambian
- [X] T029 [US5] Prueba: con reducir movimiento la pantalla hija solo se funde (las transiciones se comparan como valores), en `app/src/test/java/com/luis/rola/navigation/ChildTransitionTest.kt`

## Fase 8 · Borrado (`feat(motion)`)

- [X] T030 [US4] `LazyItemScope.filaAnimada()` (salida 240 ms `EaseInOut`, colocación con resorte, entrada 250 ms; nada con reducir movimiento) en `core/designsystem/Motion.kt`
- [X] T031 [US4] Usarla en la cola (`animateItemModifier`) de `feature/player/QueueScreen.kt`, en `feature/playlists/PlaylistScreen.kt`, `feature/settings/SavedLyricsScreen.kt`, Biblioteca · Canciones en `feature/library/LibraryScreen.kt`, `feature/library/AlbumScreen.kt` y `feature/library/ArtistScreen.kt`
- [X] T032 [US4] Prueba Compose: al quitar una letra descargada las demás suben con animación y, con reducir movimiento, al instante, en `app/src/androidTest/java/com/luis/rola/feature/settings/SavedLyricsScreenTest.kt`; `QueueScreenTest` sigue verde

## Fase final · Comprobaciones

- [X] T033 `.\gradlew :app:assembleDebug :app:assemblePerfil :app:testDebugUnitTest :app:lintDebug` y todas las pruebas de Compose
- [X] T034 Pruebas a mano de [quickstart.md](quickstart.md) en `perfil`, con y sin «Quitar animaciones»; `gfxinfo` con 2 000 canciones
- [X] T035 Capturas `ai/handoff/capturas/t13-barras-biblioteca.png`, `t13-barras-cola.png`, `t13-repetir-uno.png`
- [X] T036 `/ponytail:ponytail-review`, `git log` sin autoría de IA, push a `origin development`, reporte con la tabla de valores finales y estado «esperando revisión»

## Dependencias
- T001 antes que todo. Cada fase depende solo de T001 (y la 8 de T030); el orden es el de la tarea por los commits.
- T019–T021 dependen de T017–T018. T024 cambia el mismo archivo que T031 (Biblioteca): la fase 6 va antes.
- Paralelas: T003, T007, T026 (archivos propios).

## Estrategia
MVP = fases 1 y 5 (cascada y barras: lo que más se ve). Se entrega todo en un solo envío al terminar la fase 8, con un commit por fase.

## Phase 9: Convergence

- [ ] T037 Al confirmar el deslizamiento de la carátula en `feature/player/NowPlayingScreen.kt` (`SwipeableCover`), que la saliente no se vuelva a dibujar: queda oculta fuera de su sitio hasta que llega la canción nueva, el `Crossfade` no la mezcla con la nueva y esta entra con el fundido de 350 ms (100 ms con reducir movimiento); si no llega (anterior reinicia la misma), vuelve igual. Sin umbral, regresa con el resorte, per US2/AC1, FR-003 y DEC-28 `pulido_2026_12.deslizar_carátula` (contradicts)
- [ ] T038 Lo mismo en la mini tarjeta (`Tarjeta` de `feature/player/MiniPlayer.kt`), per FR-014 (DEC-04) y DEC-28 `pulido_2026_12.deslizar_carátula` (contradicts)
- [ ] T039 Con reducir movimiento, el fundido de la mini tarjeta tras el gesto dura 100 ms (hoy 150), per FR-012 (partial)
- [ ] T040 Prueba Compose en `app/src/androidTest/java/com/luis/rola/feature/player/NowPlayingTest.kt`: tras confirmar el deslizamiento, en ningún cuadro la carátula saliente se dibuja cerca del centro, a la izquierda y a la derecha y con reducir movimiento, per SC-006 y FR-013 (missing)
