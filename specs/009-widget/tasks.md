# Tareas: Widget

**Entrada**: documentos de `specs/009-widget/` ([plan.md](plan.md), [spec.md](spec.md), [research.md](research.md), [data-model.md](data-model.md), [contracts/interfaces.md](contracts/interfaces.md), [quickstart.md](quickstart.md)).

**Pruebas**: pedidas por la tarea 10 (Paso B6). JUnit para la lógica de estado del widget y de la fila; Compose para la fila de Ajustes y la hoja de pasos; el widget, a mano.

**Formato**: `- [ ] T### [P] [US#] descripción con ruta`. `[P]` = se puede hacer en paralelo (otro archivo, sin depender de una tarea pendiente).

Rutas cortas: `java/` = `app/src/main/java/com/luis/rola/`, `test/` = `app/src/test/java/com/luis/rola/`, `androidTest/` = `app/src/androidTest/java/com/luis/rola/`, `res/` = `app/src/main/res/`.

## Fase 1 · Preparación

- [X] T001 Agregar `glance = "1.2.0"` y `androidx-glance-appwidget = { group = "androidx.glance", name = "glance-appwidget", version.ref = "glance" }` en `gradle/libs.versions.toml`, e `implementation(libs.androidx.glance.appwidget)` en `app/build.gradle.kts`; comprobar que compila con `.\gradlew :app:assembleDebug`.
- [X] T002 [P] Crear `res/drawable/ic_widgets.xml` con el trazado de Figma `icon/widgets` (40:1783, 22×22, relleno blanco para teñir) y `res/drawable/ic_rola_marca.xml` con la «Marca» del widget (41:1925, 18×18: trazo de la «r» y el disco), con colores teñibles desde el tema.
- [X] T003 [P] Agregar a `res/values/strings.xml`: `agregar_widget` «Agregar widget», `agregar_widget_texto` «Ponlo en tu pantalla de inicio», `widget_ya_esta` «Ya está en tu inicio», `widget_confirma` «Confirma en tu inicio», `widget_ver_pasos` «Ver pasos», título y tres pasos de la hoja («Mantén pulsado un espacio libre de tu pantalla de inicio.», «Toca Widgets.», «Busca Rola y arrastra el widget.»), `entendido` si no existe, `widget_elige` «Elige una canción», `widget_toca_abrir` «Toca para abrir Rola», `widget_descripcion` (descripción del selector de widgets) y las descripciones «Anterior», «Reproducir», «Pausar», «Siguiente» (reusar las que ya existan).

## Fase 2 · Base (bloquea las historias)

- [X] T004 Crear `java/feature/widget/WidgetState.kt` con `data class NowPlaying(val mediaId: Long, val isPlaying: Boolean)`, `sealed interface WidgetState { data class Song(song, playing); data object Empty }` y `widgetState(now, savedId, songs, hasPermission)` con las reglas 1–4 de [data-model.md](data-model.md) («sin permiso → Empty», «nowPlaying que existe → Song(playing)», «guardada que existe → Song(playing = false)», «si no → Empty»).
- [X] T005 [P] `test/feature/widget/WidgetStateTest.kt`: los cuatro casos de T004 y la canción que ya no existe en el MediaStore.
- [X] T006 `java/AppContainer.kt`: `val nowPlaying = MutableStateFlow<NowPlaying?>(null)`. `java/core/media/PlaybackService.kt`: publicar `NowPlaying(id, isPlaying)` en `onEvents` (transición, `isPlaying`, cola vacía → `null`) y `null` en `onDestroy`.

**Punto de control**: compila; `WidgetStateTest` pasa.

## Fase 3 · Historia 1: ver y controlar lo que suena (P1) 🎯 MVP

**Objetivo**: tarjeta SCR-80 con carátula, título, artista y los tres botones que mandan órdenes a la sesión.

**Prueba independiente**: con el widget puesto y música sonando, usar los tres botones con la app abierta y cerrada; la tarjeta cambia con cada acción.

- [X] T007 [US1] Crear `java/feature/widget/WidgetControl.kt`: `ActionCallback` con parámetro `orden ∈ {PREVIOUS, TOGGLE, NEXT}`; conecta `MediaController` a `PlaybackService` (`SessionToken` como `PlayerConnection`), espera `sessionExtras[PlaybackService.EXTRA_LISTO]` (escuchando `onExtrasChanged`, con tope de ~5 s), aplica la orden según [contracts/interfaces.md](contracts/interfaces.md) (TOGGLE: `pause()` si suena; si no, `prepare()` si está en `STATE_IDLE` y `play()`) y libera el controlador. Sin permiso de música no manda nada.
- [X] T008 [US1] Crear `java/feature/widget/RolaWidget.kt`: `RolaWidget : GlanceAppWidget` y `RolaWidgetReceiver : GlanceAppWidgetReceiver`. `provideGlance` lee `container.nowPlaying`, `container.playback.load()` (id en `progress.index`), `container.songs.first()` (solo con permiso, `musicPermission`), `preferences.theme`, arma `widgetState()` y carga la carátula con Coil (`ImageRequest` de la `Song`, tamaño 104 dp en px, `RoundedCornersTransformation` 20 dp, `allowHardware(false)`), con respaldo `ic_music_note` sobre `surface`.
- [X] T009 [US1] En `RolaWidget.kt`, la tarjeta según Figma 41:1906 / 51:5652: fondo `surfaceContainer`, esquinas 28 dp, relleno 14/16 dp, separación 16 dp; carátula 104 dp; título 16 sp seminegrita `onSurface` y artista 13 sp `onSurfaceVariant`, una línea con «…» (artista desconocido con el texto de la app); botones anterior/siguiente en cajas de 48 dp (Figma: 44, INV-06) con íconos 24 dp `onSurface`, principal 52 dp círculo `RolaColors.accent` con ícono `onAccent`; separación 4 dp; marca 18 dp arriba a la derecha. Colores con `ColorProvider` desde `RolaDarkColors`/`RolaLightColors` según el tema (SISTEMA → `day`/`night`). Descripciones «Anterior», «Reproducir»/«Pausar», «Siguiente»; la zona de carátula y título describe «título, artista» y abre `MainActivity` (`actionStartActivity`).
- [X] T010 [US1] `res/xml/rola_widget_info.xml` (`targetCellWidth` 4, `targetCellHeight` 2, `minWidth` 250dp, `minHeight` 110dp, `minResizeWidth` 180dp, `resizeMode` horizontal, `updatePeriodMillis` 0, `description` y `initialLayout` de Glance) y el `<receiver>` exportado con `APPWIDGET_UPDATE` en `app/src/main/AndroidManifest.xml`.
- [X] T011 [US1] `java/RolaApp.kt`: en `onCreate`, observar `combine(container.nowPlaying, container.preferences.theme).distinctUntilChanged()` en `container.scope` y llamar a `RolaWidget().updateAll(this)`.

**Punto de control**: el widget se agrega a mano en el emulador, muestra lo que suena y los botones responden, también con la app quitada de recientes.

## Fase 4 · Historia 2: retomar lo último que escuché (P1)

**Prueba independiente**: pausar, cerrar Rola y reiniciar el emulador; el widget muestra la última canción y «Reproducir» la reanuda en el minuto guardado.

- [X] T012 [US2] Verificar a mano el estado 2 con lo de T006–T011 (el servicio restaura en pausa al conectarse el controlador); si `TOGGLE` llega antes de terminar la restauración, ajustar la espera de T007 en `java/feature/widget/WidgetControl.kt`. Anotar en el reporte si Android impidió el primer plano.

## Fase 5 · Historia 3: widget sin nada (P2)

**Prueba independiente**: con los datos de la app borrados, el widget dice «Elige una canción» y abre Rola.

- [X] T013 [US3] En `java/feature/widget/RolaWidget.kt`, `WidgetState.Empty`: símbolo de Rola (`ic_rola_marca` grande) sobre `surface` en el lugar de la carátula, «Elige una canción» y «Toca para abrir Rola», sin botones; toda la tarjeta abre `MainActivity`.

## Fase 6 · Historia 4: agregar desde Ajustes (P2)

**Prueba independiente**: sin widget, la fila lo pide y avisa; con widget, dice «Ya está en tu inicio» con palomita; sin soporte, abre la hoja de pasos.

- [X] T014 [P] [US4] Crear `java/feature/settings/AddWidget.kt` con `enum class AddWidgetAction { ALREADY, STEPS, PIN }`, `addWidgetAction(hasWidget, pinSupported)` según la tabla de [data-model.md](data-model.md), funciones `Context.hasRolaWidget()` (`getAppWidgetIds` no vacío) y `Context.requestRolaWidget(): Boolean` (`isRequestPinAppWidgetSupported` + `requestPinAppWidget`), y `WidgetStepsSheet(onDismiss)` (`ModalBottomSheet` con el estilo de `ThemeSheet`, título, tres pasos numerados y «Entendido»).
- [X] T015 [P] [US4] `test/feature/settings/AddWidgetActionTest.kt`: los tres casos.
- [X] T016 [US4] `java/feature/settings/SettingsScreen.kt`: parámetros `hasWidget: Boolean = false` y `onAddWidget: () -> Unit = {}`; en APARIENCIA, debajo de «Tema» con `Divisor()`, la fila `Fila(R.drawable.ic_widgets, R.string.agregar_widget, …)` con subtítulo «Ponlo en tu pantalla de inicio» o «Ya está en tu inicio» y, con widget, `ic_check` en lugar de la flecha (sumar a `Fila` un ícono final opcional). Quitar del KDoc la nota «sin Agregar widget hasta la tarea 10».
- [X] T017 [US4] `java/navigation/RolaNavHost.kt` (ruta de Ajustes): `hasWidget` recalculado en cada `ON_RESUME` (`LifecycleResumeEffect`); `onAddWidget` según `addWidgetAction`: ALREADY → aviso «Ya está en tu inicio»; STEPS → abrir `WidgetStepsSheet`; PIN → `requestRolaWidget()` y aviso «Confirma en tu inicio» con «Ver pasos» que abre la hoja (si devuelve `false`, la hoja directo).
- [X] T018 [P] [US4] `androidTest/feature/settings/SettingsScreenTest.kt`: la fila dice «Ponlo en tu pantalla de inicio» sin widget y «Ya está en tu inicio» con widget, y tocarla llama a `onAddWidget`; prueba de `WidgetStepsSheet` (título, tres pasos, «Entendido» cierra).

## Fase 7 · Cierre

- [X] T019 `.\gradlew :app:assembleDebug :app:assemblePerfil :app:testDebugUnitTest :app:lintDebug` y `:app:connectedDebugAndroidTest` completas.
- [X] T020 Prueba manual de [quickstart.md](quickstart.md) en el emulador y en el Redmi (si instala): agregar desde Ajustes, tres estados, tres botones con la app cerrada, cambio de tema, quitar y volver a agregar; anotar el launcher. Capturas `t10-widget.png`, `t10-widget-claro.png`, `t10-widget-sin-nada.png`, `t10-ajustes-widget.png`, `t10-pasos-widget.png` en `ai/handoff/capturas/`.
- [X] T021 `design-critique` de SCR-80 (oscuro y claro) y de la fila de Ajustes contra Figma; diferencias al reporte.

## Dependencias

- Fase 1 → Fase 2 → Historias. US1 (T007–T011) es la base de US2 y US3, que solo agregan verificación (T012) y una rama de la tarjeta (T013).
- US4 (T014–T018) solo depende de T001–T003 y del receptor de T008/T010 (`ComponentName`); puede ir en paralelo a US1 una vez exista el receptor.
- T019–T021 al final.

## Paralelo

- T002 y T003 juntas; T005 con T006; T014, T015 y T018 en archivos distintos.

## Estrategia

MVP = Fases 1–3 (el widget que muestra y controla). Luego US2 (verificación), US3 (estado vacío) y US4 (Ajustes). Commits atómicos por fase: dependencia, base, widget, estado vacío, fila de Ajustes.

## Phase 8: Convergence

- [X] T022 Limitar el widget a dos tamaños, completo 4×2 y mediano 4×1 (alto redimensionable, ancho fijo de 4 celdas) en `res/xml/rola_widget_info.xml` per FR-002 / grafo 1.14.1 (contradicts)
- [X] T023 Calcular el diseño con el tamaño real (`SizeMode.Exact`) en `java/feature/widget/RolaWidget.kt`: completo con carátula de 122 dp que se achica al bajar el ancho (86 dp a 280 dp), mediano con carátula de 60/52 dp, título y artista con «…», tres botones de 48 dp siempre enteros y sin logo; contenido centrado en vertical per FR-001, FR-050 / Figma 112:3470 y 112:3549 (missing)
- [X] T024 Pintar el botón reproducir/pausa con el color de la carátula como el mini reproductor (`coverColors`), lima sin carátula, ícono con contraste per FR-003 / PEND-08 ampliado (contradicts)
- [X] T025 Actualizar en `spec.md` FR-001, FR-002, FR-003 y las aclaraciones con lo del grafo 1.14.1 per FR-001–FR-003 (partial)
- [X] T026 [P] `test/feature/widget/`: pruebas del cálculo de tamaños (360 y 280 dp, 4×2 y 4×1) per FR-050 (missing)
- [X] T027 Probar a mano a 360 y 280 dp de ancho, en 4×2 y 4×1, oscuro y claro; capturas y reporte per T020 (missing)

## Phase 9: Convergence

- [X] T028 Limitar el alto a dos filas con `maxResizeHeight` (el ancho ya no se redimensiona: `resizeMode="vertical"`) en `res/xml/rola_widget_info.xml` per FR-002 (missing)
- [X] T029 Comprobar a mano que no crece a 3 filas ni se encoge a 3 columnas, y anotarlo en el reporte per FR-002 (missing)

## Phase 10: Convergence

- [X] T030 Dejar el widget en una fila: `targetCellHeight` 1, `minHeight` 40 dp y `resizeMode="none"` en `res/xml/rola_widget_info.xml` per FR-002 (contradicts)
- [X] T031 Comprobar a mano que se agrega en 4×1 y no se estira; reporte per FR-002 (missing)

## Phase 11: Convergence

- [X] T032 Volver a redimensionar en vertical de una a dos filas (`resizeMode="vertical"`, `minResizeHeight` 40 dp, `maxResizeHeight` 180 dp, 4×2 por defecto) en `res/xml/rola_widget_info.xml` per FR-002 (contradicts)
- [X] T033 Comprobar a mano que baja a 1 fila y no pasa de 2; reporte per FR-002 (missing)

## Phase 12: Convergence

- [X] T034 Agregar el widget en 4×1 por defecto (`minHeight` 40 dp, `targetCellHeight` 1), manteniendo el ajuste vertical a 4×2, en `res/xml/rola_widget_info.xml` per FR-002 (contradicts)

## Phase 13: Convergence

- [X] T035 Pedir el tope de alto con `maxResizeHeight` y `resizeMode="horizontal|vertical"` (ancho mínimo de 4 columnas con `minResizeWidth`) en `res/xml/rola_widget_info.xml` per FR-002 (partial)
- [X] T036 Si el alto real pasa de 2 filas, dibujar la tarjeta con el alto de 2 filas, alineada arriba, y el resto transparente y sin clic en `java/feature/widget/RolaWidget.kt` y `WidgetState.kt` (`altoTarjeta`) per FR-002 (missing)
- [X] T037 [P] Prueba JUnit de `altoTarjeta` (1 fila, 2 filas, 3 filas) per FR-002 (missing)
- [ ] T038 Probar en el Redmi estirando hacia abajo y en el emulador; reporte per FR-002 (missing)
