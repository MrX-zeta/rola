---

description: "Tareas de implementación de Letras"
---

# Tareas: Letras

**Entrada**: `specs/008-letras/` (plan.md, spec.md, research.md, data-model.md, contracts/interfaces.md, quickstart.md)

**Pruebas**: obligatorias por DEC-22 y por la tarea 09 (Paso B6). Cada prueba va junto a su código. En pruebas y en el repositorio **no se copian letras reales**: solo texto inventado.

**Organización**: por historia de la spec (US1 ver letra, US2 buscarla, US3 activar LRCLIB, US4 cambiar versión y desfase, US5 letras guardadas). Commits atómicos por área: `feat(database)`, `feat(data)`, `feat(lyrics)`, `feat(player)`, `feat(settings)`.

## Formato: `[ID] [P?] [Historia] Descripción`

- **[P]**: puede hacerse en paralelo (archivos distintos, sin dependencias pendientes).
- **[USn]**: historia de la spec.

## Convenciones de rutas

- Código: `app/src/main/java/com/luis/rola/` (`rola/`). Unitarias: `app/src/test/java/com/luis/rola/` (`test/`). Emulador: `app/src/androidTest/java/com/luis/rola/` (`androidTest/`).
- Textos en `app/src/main/res/values/strings.xml`, en español, con plurales. Colores, tipos, formas, espacios y movimiento solo desde `rola/core/designsystem` o `CoverColors` (INV-04).
- Antes de leer un nodo con `get_design_context`, cargar la skill `figma-design-to-code`. Antes de una animación nueva, la skill `animate`.

---

## Fase 1: Preparación

- [ ] T001 Declarar `<uses-permission android:name="android.permission.INTERNET" />` en `app/src/main/AndroidManifest.xml` (única red: LRCLIB, INV-01)
- [ ] T002 [P] Agregar los íconos de Figma como vectores de 24 dp (letra/«Letra» de 36:1465, carpeta, globo, descarga de SCR-75 40:1829, bote de SCR-71 40:1971) en `app/src/main/res/drawable/` (`ic_lyrics.xml`, `ic_folder.xml`, `ic_globe.xml`, `ic_download.xml`, `ic_delete.xml`), reutilizando los que ya existan
- [ ] T003 Comprobar si `org.json` real está en el classpath de pruebas JVM (una prueba mínima que construya `JSONObject("{\"a\":1}")`); si no, el análisis de LRCLIB se prueba en `androidTest` y se anota en el reporte (no se agrega dependencia sin aprobación)

---

## Fase 2: Base (bloquea todas las historias)

- [ ] T004 Crear `LyricsEntity` (tabla `lyrics`: `media_id` PK INTEGER = `Song.id`; `source` TEXT `local|lrclib`; `synced` bool; `content` TEXT «validado, ≤ 256 KB»; `offset_ms` INTEGER «−10 000…10 000, múltiplo de 500», por defecto 0; `lrclib_id` INTEGER nulo; `duration_s` REAL nulo; `saved_at` INTEGER ms de época) en `rola/core/database/Entities.kt`
- [ ] T005 Crear `LyricsDao` (`get`, `upsert`, `setOffset`, `delete`, `deleteAll`, `restore`, `all(): Flow<List<LyricsRow>>` con `bytes = LENGTH(CAST(content AS BLOB))`) en `rola/core/database/LyricsDao.kt`
- [ ] T006 Subir `RolaDatabase` a `version = 3` con `AutoMigration(from = 2, to = 3)` y `abstract fun lyrics(): LyricsDao`; compilar para generar `app/schemas/com.luis.rola.core.database.RolaDatabase/3.json` en `rola/core/database/RolaDatabase.kt`
- [ ] T007 Prueba de migración 2→3 (la tabla existe y los datos de v2 siguen) en `androidTest/core/database/MigrationTest.kt`. Commit `feat(database): tabla de letras con migración a v3`
- [ ] T008 [P] Prueba JUnit: `lrclib_enabled` por defecto `false`, `lyrics_folder_uri` por defecto nula, ida y vuelta de ambas, en `test/core/data/PreferencesRepositoryTest.kt`
- [ ] T009 Sumar `lrclibEnabled: Flow<Boolean>` / `setLrclibEnabled` (clave `lrclib_enabled`, por defecto `false`) y `lyricsFolderUri: Flow<String?>` / `setLyricsFolderUri` (clave `lyrics_folder_uri`) con el manejo de `IOException` existente en `rola/core/data/PreferencesRepository.kt`; implementar los miembros en `androidTest/feature/library/PreferenciasEnMemoria.kt` y en cualquier otro falso. Commit `feat(data): ajustes de letras`
- [ ] T010 [P] Pruebas JUnit del parser y la línea activa en `test/core/lyrics/LrcTest.kt`: varias etiquetas por línea, `[mm:ss]`/`.x`/`.xx`/`.xxx`, metadatos ignorados, `[offset:+500]` y `[offset:-500]`, sin etiquetas → texto plano, líneas vacías conservadas, desorden → ordenado, tiempos negativos → 0, > 6 h descartados; `activeLine` antes de la primera (−1), exacto en el borde, con desfase ±, lista vacía
- [ ] T011 Implementar `parseLrc(text): Lyrics` y `activeLine(lines, positionMs, offsetMs): Int` (búsqueda binaria; desfase positivo adelanta, research §5–§6; tope 5 000 líneas) en `rola/core/lyrics/Lrc.kt`
- [ ] T012 [P] Pruebas JUnit en `test/core/lyrics/MatchingTest.kt`: `cleanTitle` («(Official Video)», «[Lyrics]», «Artista - Título», «X - Y» sin artista, «feat.», «(en vivo)» se conserva); `durationDiff` (Igual ≤ 2 s, +5, −3, desconocida); `needsChange` (> 2 s); `sortByMatch` (menor |Δ| primero, sin duración al final, sincronizada antes que texto ante empate)
- [ ] T013 Implementar `cleanTitle`, `durationDiff`, `needsChange`, `sortByMatch` en `rola/core/lyrics/Matching.kt`
- [ ] T014 Implementar `LyricsFolder` (interfaz) y `SafLyricsFolder` (SAF: hijos de primer nivel del árbol, nombre base igual sin mayúsculas, `.lrc`, ≤ 256 KB, sin bytes nulos; `name()` del documento raíz o `null` si no hay acceso) en `rola/core/lyrics/LyricsFolder.kt` (research §4)
- [ ] T015 Implementar el selector de carpeta compartido (`OpenDocumentTree` con `EXTRA_INITIAL_URI` a `primary:SnapTube Audio`, `takePersistableUriPermission(READ)`, guarda `lyrics_folder_uri`) como `rememberLyricsFolderPicker(onPicked)` en `rola/feature/lyrics/FolderPicker.kt` (FR-030, FR-031)

**Punto de control**: base lista; las historias pueden empezar.

---

## Fase 3: Historia 1 · Ver la letra guardada o del teléfono (P1) 🎯 MVP

**Objetivo**: carátula o «Letra» → Letras con línea activa, desde lo guardado o el `.lrc` de la carpeta, sin red.

**Prueba independiente**: canción con `.lrc` en la carpeta elegida → Letras avanza; sin permiso de carpeta, se sigue viendo.

- [ ] T016 [P] [US1] Prueba JUnit de `LyricsRepository.local` con falsos de DAO, carpeta y nombre de archivo en `test/core/lyrics/LyricsRepositoryTest.kt`: guardada primero; si no, `.lrc` y se guarda con `source = local`; sin carpeta o sin acceso → `null`; archivo ilegible → `null`
- [ ] T017 [US1] Implementar `LyricsRepository` (constructor con `LyricsDao`, `LyricsClient`, `LyricsFolder`, `PreferencesRepository`, `songFileName: suspend (Long) -> String?`) con `local(song)` y `setOffset` en `rola/core/lyrics/LyricsRepository.kt`; `songFileName` consulta `DISPLAY_NAME` del MediaStore por id
- [ ] T018 [US1] Crear `lyrics` en `rola/AppContainer.kt` (con `HttpLrclibClient` de T026 o un marcador hasta US2)
- [ ] T019 [US1] Crear `LyricsViewModel` (estado por canción actual: `Cargando`, `Opciones`, `Mostrando`, `SinLetra`, `Instrumental`; «se intentó» en memoria; recarga al cambiar de canción; todo en `Dispatchers.IO`) en `rola/feature/lyrics/LyricsViewModel.kt` (data-model «Estado de Letras»)
- [ ] T020 [US1] Leer SCR-60 (38:1574 / 51:4780) con `figma-design-to-code` e implementar `LyricsScreen` modo letra: encabezado con cerrar, título y artista (sin ⋮, hueco de 48 dp, FR-016); `LazyColumn` con línea activa en `colores.accent` y el resto atenuado; seguimiento ≤ 300 ms que se pausa al arrastrar y vuelve a los 4 s; tocar línea no hace nada; texto plano sin resaltado; chips fuente y tipo; barra de avance y reproducir/pausa; colores de `CoverColors` en `rola/feature/lyrics/LyricsScreen.kt` (FR-010 a FR-015). Cargar `animate` para el cambio de línea
- [ ] T021 [US1] Sumar `lyricsOpen` a `PlayerSheetState` (guardado como `queueOpen`) en `rola/feature/player/PlayerSheet.kt`; en `rola/feature/player/NowPlayingScreen.kt`, la carátula y el chip «Letra» (36:1465) llaman `onOpenLyrics` (descripción accesible «Ver letra»); la fila inferior no cambia (FR-001)
- [ ] T022 [US1] En `PlayerOverlay` de `rola/navigation/RolaNavHost.kt`, mostrar `LyricsScreen` con la misma `AnimatedVisibility` y `BackHandler` que la Cola (FR-072)
- [ ] T023 [P] [US1] Pruebas Compose de SCR-60 con tiempos (resalta la línea según posición) y sin tiempos (texto, sin desfase) en `androidTest/feature/lyrics/LyricsScreenTest.kt`. Commit `feat(lyrics): ver letra guardada o del teléfono`

**Punto de control**: US1 funciona sola con una letra guardada o una carpeta elegida.

---

## Fase 4: Historia 2 · Buscar una letra que no tengo (P1)

**Objetivo**: SCR-61 y SCR-63 llevan a la carpeta o a LRCLIB (encendido).

**Prueba independiente**: canción sin letra → hoja → «En el teléfono» → carpeta → letra; con LRCLIB encendido → «En internet» → letra; modo avión → aviso con «Reintentar».

- [ ] T024 [P] [US2] Pruebas JUnit de `parseGet`/`parseSearch` con JSON **inventado** (objeto completo, `syncedLyrics` nulo, instrumental, campos faltantes, tipos erróneos, texto > 256 KB, `syncedLyrics` sin tiempos válidos → texto plano, lista vacía) en `test/core/lyrics/LrclibParseTest.kt` (o en `androidTest` según T003)
- [ ] T025 [US2] Implementar `LrclibResult`, `LrclibOutcome`, `LyricsClient`, `parseGet`, `parseSearch` en `rola/core/lyrics/Lrclib.kt` (contracts §1–§2)
- [ ] T026 [US2] Implementar `HttpLrclibClient` (`HttpURLConnection`, HTTPS, `User-Agent: Rola/${BuildConfig.VERSION_NAME}`, 10 s de conexión y lectura, cuerpo ≤ 512 KB, 404 → `NotFound`, `IOException`/429/5xx → `Offline`) en `rola/core/lyrics/Lrclib.kt` (research §2)
- [ ] T027 [P] [US2] Pruebas JUnit de `LyricsRepository.online` con cliente falso en `test/core/lyrics/LyricsRepositoryTest.kt`: título limpio enviado; sin artista va directo a búsqueda; `get` encontrado → guarda `source = lrclib`, `lrclib_id`, `duration_s`; `get` no encontrado → `search` y guarda el mejor por `sortByMatch`; nada → `SinResultado`; `Offline` → `SinConexion`; con `lrclib_enabled = false` no llama al cliente
- [ ] T028 [US2] Implementar `online(song)` en `rola/core/lyrics/LyricsRepository.kt` y en `LyricsViewModel` los estados `Buscando` y el evento `SinConexion` (una búsqueda a la vez; el resultado se guarda para la canción que lo pidió)
- [ ] T029 [US2] Leer SCR-61 (38:1690 / 51:4894) e implementar la hoja «Buscar letra» con «En el teléfono» (texto con rutas sugeridas) y «En internet» (etiqueta «Apagado» si aplica) en `rola/feature/lyrics/LyricsOptionsSheet.kt`
- [ ] T030 [US2] Leer SCR-63 (38:1634 / 51:4840) e implementar «Sin letra» con relieve (`Relief.kt`, único lugar con relieve, DEC-27), «Elegir carpeta» y «Buscar en internet» en `rola/feature/lyrics/LyricsScreen.kt`; indicador de progreso al buscar; mensaje de instrumental
- [ ] T031 [US2] Conectar en `rola/navigation/RolaNavHost.kt`: hoja SCR-61 sobre Reproduciendo cuando el estado es `Opciones`; selector de carpeta (T015) que al elegir busca enseguida (FR-033); aviso `SinConexion` con «Reintentar»
- [ ] T032 [P] [US2] Pruebas Compose de SCR-61 (dos opciones, «Apagado») y SCR-63 (dos botones) en `androidTest/feature/lyrics/LyricsSheetsTest.kt`. Commit `feat(lyrics): buscar letra en el teléfono o en LRCLIB`

---

## Fase 5: Historia 3 · Activar la búsqueda en internet (P1)

**Objetivo**: con LRCLIB apagado, «En internet» lleva a Ajustes resaltado; al volver encendido se busca una vez.

**Prueba independiente**: apagado → «En internet» → fila resaltada → encender → atrás → letra.

- [ ] T033 [US3] Leer SCR-75 (40:1829 / 51:5284) e implementar en `rola/feature/settings/SettingsScreen.kt` la sección LETRAS con «Buscar letras en internet» (interruptor, texto «Usa LRCLIB. Es la única conexión de Rola.») y el parámetro `highlightLrclib`: borde de acento que pulsa y queda fijo (fijo desde el inicio con reducir movimiento), desplazado a la vista. Cargar `animate`
- [ ] T034 [US3] En `rola/navigation/RolaNavHost.kt`: ruta `ajustes?resaltar={resaltar}`; con LRCLIB apagado, cerrar Reproduciendo, anotar la búsqueda pendiente en `LyricsViewModel` y navegar; al volver, si `lrclib_enabled` y la canción sigue siendo la pendiente, reabrir Reproduciendo con Letras y buscar una vez; borrar la marca siempre (FR-047, FR-048, research §7)
- [ ] T035 [P] [US3] Pruebas Compose: interruptor apagado por defecto y cambia el ajuste; SCR-75 muestra el borde en `androidTest/feature/settings/SettingsScreenTest.kt`. Commit `feat(settings): búsqueda de letras en internet`

---

## Fase 6: Historia 4 · Elegir la versión y ajustar el desfase (P2)

**Objetivo**: «Cambiar letra» con diferencia > 2 s y desfase ±0.5 s guardado.

**Prueba independiente**: letra con Δ > 2 s → elegir otra; +0.5 dos veces → «DESFASE +1.0 s» y se conserva tras reabrir.

- [ ] T036 [P] [US4] Pruebas JUnit: `alternatives` ordenadas; `choose` reemplaza y conserva `offset_ms` en 0; `setOffset` con tope ±10 000 en `test/core/lyrics/LyricsRepositoryTest.kt`
- [ ] T037 [US4] Implementar `alternatives`, `choose` y el tope de `setOffset` en `rola/core/lyrics/LyricsRepository.kt`; en `LyricsViewModel`, `puedeCambiar = source == lrclib && needsChange` y acciones de desfase
- [ ] T038 [US4] Implementar en `LyricsScreen` la tarjeta de desfase (−0.5 / «DESFASE +0.5 s» / +0.5, solo con tiempos, botones deshabilitados en el tope, descripciones «Atrasar/Adelantar medio segundo») y el botón «Cambiar letra» (38:1574) en `rola/feature/lyrics/LyricsScreen.kt`
- [ ] T039 [US4] Leer SCR-62 (38:1771 / 51:5014) e implementar la hoja «Cambiar letra» (duración de la canción, radio por versión con tipo, duración y diferencia en Geist Mono, «Usar esta letra»; carga con progreso; sin red → aviso) en `rola/feature/lyrics/ChangeLyricsSheet.kt`
- [ ] T040 [P] [US4] Pruebas Compose de SCR-62 (marca la actual, «Igual»/«+5 s»/«–», elegir y usar) y del desfase en `androidTest/feature/lyrics/LyricsSheetsTest.kt`. Commit `feat(lyrics): cambiar letra y desfase`

---

## Fase 7: Historia 5 · Gestionar las letras guardadas (P2)

**Objetivo**: Ajustes con «Carpeta de letras», «Letras descargadas» (SCR-71) con bote, «Deshacer» y «Borrar todas»; borrar canción borra su letra.

**Prueba independiente**: quitar una y deshacer; borrar todas con diálogo; estado vacío.

- [ ] T041 [P] [US5] Pruebas JUnit: `saved()` cruza con la biblioteca, ordena A–Z por título y omite canciones que ya no existen; `remove` devuelve un deshacer que la restaura igual; `removeAll` en `test/core/lyrics/LyricsRepositoryTest.kt`
- [ ] T042 [US5] Implementar `saved`, `remove`, `removeAll` en `rola/core/lyrics/LyricsRepository.kt`; `LibraryRepository.forgetSong` borra la letra (DEC-08) en `rola/core/data/LibraryRepository.kt`
- [ ] T043 [US5] En `rola/feature/settings/SettingsScreen.kt`: «Carpeta de letras» en BIBLIOTECA (Figma 40:1829) con el nombre de la carpeta o «Sin carpeta» y el selector (T015); «Letras descargadas» en LETRAS con «N letras · X KB»
- [ ] T044 [US5] Leer SCR-71 (40:1971 / 51:5439) e implementar `SavedLyricsScreen` (resumen «N letras · X KB en tu teléfono» con «Borrar todas», filas con portada, título, «artista · tipo · KB» y bote con descripción; diálogo de confirmación; estado vacío) en `rola/feature/settings/SavedLyricsScreen.kt`
- [ ] T045 [US5] Ruta `ajustes/letras` y avisos («Quitaste la letra de X» con «Deshacer», «Borraste N letras») en `rola/navigation/RolaNavHost.kt`
- [ ] T046 [P] [US5] Pruebas Compose de SCR-71 (orden, bote y deshacer, diálogo, vacío) en `androidTest/feature/settings/SavedLyricsScreenTest.kt` y de las filas nuevas en `androidTest/feature/settings/SettingsScreenTest.kt`. Commit `feat(settings): carpeta y letras descargadas`

---

## Fase 8: Pulido y transversales

- [ ] T047 Revisar el aviso de privacidad y los términos (DEC-23) contra lo que se envía a LRCLIB; si algún texto quedó falso, corregirlo en `strings.xml` y anotarlo (FR-076)
- [ ] T048 Revisar accesibilidad (INV-06) en Letras, hojas y SCR-71: 48 dp, descripciones, contraste en claro y oscuro con `Contrast.kt`, letra grande
- [ ] T049 Prueba manual del quickstart en el emulador (carpeta con `.lrc` inventado, LRCLIB con red, sin red, reducir movimiento) y capturas `t09-letras.png`, `t09-letras-claro.png`, `t09-opciones-letra.png`, `t09-cambiar-letra.png`, `t09-sin-letra.png`, `t09-letras-descargadas.png`, `t09-ajustes-letras.png`, `t09-ajustes-resaltado.png` en `ai/handoff/capturas/`
- [ ] T050 `design-critique` de SCR-60, 61, 62, 63, 71 y filas de Ajustes, oscuro y claro, contra Figma; diferencias al reporte
- [ ] T051 `.\gradlew :app:assembleDebug :app:assemblePerfil :app:testDebugUnitTest :app:lintDebug` y todas las de Compose; `/ponytail:ponytail-review` antes de cada commit

---

## Dependencias y orden

- Fase 1 → Fase 2 → historias.
- US1 (MVP) primero. US2 depende de US1 (pantalla y VM). US3 depende de US2 (búsqueda). US4 depende de US2 (resultados de LRCLIB). US5 depende solo de la Fase 2 y puede ir en paralelo a US2–US4.
- Pruebas [P] de cada historia antes de su implementación.

## Paralelo

- Fase 2: T008, T010, T012 a la vez; T014 y T015 en paralelo a T011/T013.
- US5 (T041–T046) en paralelo con US3/US4 (archivos distintos salvo `RolaNavHost.kt` y `SettingsScreen.kt`, que se tocan por turnos).

## Estrategia

1. MVP: Fases 1–3 (ver letra local) y validar.
2. US2 + US3: internet completo (P1).
3. US4 y US5 (P2).
4. Pulido, capturas, reporte.
