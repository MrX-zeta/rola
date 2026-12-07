# Plan de implementación: Letras

**Carpeta**: `specs/008-letras` | **Fecha**: 2026-12-02 | **Spec**: [spec.md](spec.md)

**Entrada**: especificación de `specs/008-letras/spec.md` y restricciones del Paso B3 de la tarea 09.

## Resumen

Room pasa a v3 con la tabla `lyrics` (migración automática). Un paquete nuevo `core/lyrics` reúne lo puro (parser LRC, línea activa, limpieza de título, diferencia de duración, orden de resultados, análisis de respuestas de LRCLIB), el cliente LRCLIB (`HttpURLConnection` + `org.json`, detrás de `LyricsClient`), la carpeta de letras por SAF (`LyricsFolder`) y `LyricsRepository`, que aplica el orden de DEC-10 y guarda lo encontrado. `PreferencesRepository` suma `lrclib_enabled` y `lyrics_folder_uri`. `feature/lyrics` trae `LyricsViewModel` y las pantallas SCR-60 (capa dentro de Reproduciendo, como la Cola), SCR-61 y SCR-62 (hojas) y SCR-63. Reproduciendo hace que la carátula y el chip «Letra» abran Letras. `feature/settings` suma «Carpeta de letras», la sección LETRAS, SCR-71 y el resaltado de SCR-75. Borrar una canción borra su letra. Se declara `INTERNET`.

## Contexto técnico

**Lenguaje/versión**: Kotlin 2.4.21 (AGP 9.5.1), Java 11 de destino.

**Dependencias principales**: solo las instaladas (Compose, Material 3, Navigation, Lifecycle, Media3, Room, DataStore, Coil, Palette). Red con `HttpURLConnection` y `org.json` de la plataforma. **Ninguna nueva** ([research.md](research.md) §1).

**Almacenamiento**: Room v3 + tabla `lyrics` ([data-model.md](data-model.md)); DataStore `rola_ajustes`: `lrclib_enabled`, `lyrics_folder_uri`. Permiso persistente de SAF para la carpeta.

**Pruebas**: JUnit (JVM): parser LRC (varias etiquetas, metadatos, `[offset:]`, texto plano, líneas vacías), línea activa con desfase, limpieza de títulos, tolerancia de 2 s y diferencia, orden de resultados, análisis de respuestas inventadas de `/api/get` y `/api/search`, `LyricsRepository` (orden de fuentes, guardado, sin red, deshacer) con falsos. Instrumentadas: migración v2→v3 (`MigrationTest`); Compose: SCR-60 con y sin tiempos, SCR-61, SCR-62, SCR-63, SCR-71, filas nuevas de Ajustes, SCR-75 resaltado. Manual con red en el emulador (quickstart).

**Plataforma**: Android 11 (API 30) a 17 (API 37). Emulador Pixel 7 Pro; Redmi para `perfil` si aparece en adb.

**Tipo de proyecto**: app móvil de un solo módulo `app`.

**Metas de rendimiento**: letra local en < 1 s sin red (SC-001); seguimiento de línea a ±0.3 s (SC-002) sin recomponer toda la lista por cuadro (solo el índice activo cambia); búsqueda en internet ≤ 10 s y fuera del hilo principal.

**Restricciones**: única red LRCLIB y solo con el interruptor (INV-01); validación de respuestas (INV-10); la música nunca se corta (INV-11); tokens (INV-04); relieve solo en SCR-63 (DEC-27); movimiento DEC-28; accesibilidad INV-06; textos en español.

**Escala**: 1 tabla + migración, 2 claves de DataStore, 1 paquete `core/lyrics` (6 funciones puras, cliente, carpeta, repositorio), 1 ViewModel, 4 pantallas/hojas de letras, 1 pantalla de ajustes nueva (SCR-71), 3 filas nuevas en Ajustes, cambios en Reproduciendo, `PlayerSheetState`, `RolaNavHost`, `LibraryRepository`, `AppContainer` y el manifiesto.

## Revisión de la constitución

*Puerta: antes de la Fase 0 y otra vez después de la Fase 1.*

| Artículo | Cómo se cumple | Estado |
|---|---|---|
| I. El grafo manda (INV-08, INV-09) | DEC-10/11/12 tal cual; PEND-04 fuera (sin `tags`); ⋮, ícono central y forma de quitar respondidos por Brian. «Carpeta de letras» va en BIBLIOTECA como dibuja Figma 40:1829. | ✅ |
| II. Sin conexión (INV-01, INV-10) | LRCLIB apagado por defecto; solo con el interruptor y por un toque; envía título, artista, álbum y duración; respuestas validadas; sin red la app sigue. | ✅ |
| III. Datos y secretos (INV-02, INV-03) | No se borra ningún archivo del usuario (solo filas propias); sin llaves (LRCLIB no las pide). | ✅ |
| IV. Tokens (INV-04, DEC-27) | Colores de `CoverColors` y del tema; relieve (`elevado`/`acento` de `Relief.kt`) solo en SCR-63. | ✅ |
| V. Retroalimentación (INV-05) | Progreso al buscar, aviso al fallar con «Reintentar», aviso al guardar/quitar/borrar, diálogo en «Borrar todas», estado vacío en SCR-71. | ✅ |
| VI. Accesibilidad (INV-06) | Botones ≥ 48 dp con descripción (±0.5 dice «Atrasar/Adelantar medio segundo», bote dice «Borrar letra de X»); radio con estado en SCR-62; la letra se lee como lista; contraste revisado. | ✅ |
| VII. La música no se interrumpe (INV-11) | Red y archivos en `Dispatchers.IO` desde el ViewModel; nada pasa por el servicio. | ✅ |
| VIII. Arquitectura (DEC-20) | `core/lyrics`, `core/database`, `core/data`, `feature/lyrics`, `feature/settings`, `navigation`; VM con `StateFlow`. | ✅ |
| IX. Pruebas (DEC-22) | Las de «Pruebas». | ✅ |
| X. Código mínimo | Sin dependencias; reusa `PlayerOverlay`/`AnimatedVisibility` de la Cola, `rememberPosition`, `rememberCoverColors`, `SleepTimerSheet` como modelo de hoja, `SettingsRow`, avisos con «Deshacer» del `NavHost`. | ✅ |
| XI. Español | Textos y plurales en `strings.xml`; commits en español. | ✅ |

**Revisión después del diseño**: sin cambios.

## Estructura del proyecto

### Documentación (esta función)

```text
specs/008-letras/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── contracts/interfaces.md
├── checklists/requirements.md
└── tasks.md            # /speckit-tasks
```

### Código fuente (repositorio)

```text
app/src/main/AndroidManifest.xml            # + INTERNET
app/schemas/com.luis.rola.core.database.RolaDatabase/3.json  # generado
app/src/main/res/drawable/                  # íconos nuevos de Figma (letra, carpeta, globo, descarga, bote)
app/src/main/res/values/strings.xml         # textos de letras, ajustes y plurales
app/src/main/java/com/luis/rola/
├── AppContainer.kt                 # + LyricsRepository
├── core/database/
│   ├── Entities.kt                 # + LyricsEntity
│   ├── LyricsDao.kt                # NUEVO
│   └── RolaDatabase.kt             # v3, AutoMigration(2, 3)
├── core/data/
│   ├── PreferencesRepository.kt    # + lrclibEnabled, lyricsFolderUri
│   └── LibraryRepository.kt        # forgetSong borra la letra (DEC-08)
├── core/lyrics/                    # NUEVO paquete
│   ├── Lrc.kt                      # parseLrc, activeLine
│   ├── Matching.kt                 # cleanTitle, durationDiff, needsChange, sortByMatch
│   ├── Lrclib.kt                   # LyricsClient, LrclibResult, parseGet/parseSearch, HttpLrclibClient
│   ├── LyricsFolder.kt             # SAF
│   └── LyricsRepository.kt
├── feature/lyrics/                 # NUEVO paquete
│   ├── LyricsViewModel.kt
│   ├── LyricsScreen.kt             # SCR-60 y SCR-63
│   ├── LyricsOptionsSheet.kt       # SCR-61
│   └── ChangeLyricsSheet.kt        # SCR-62
├── feature/player/
│   ├── NowPlayingScreen.kt         # carátula y chip «Letra» abren Letras
│   └── PlayerSheet.kt              # + lyricsOpen
├── feature/settings/
│   ├── SettingsScreen.kt           # Carpeta de letras, LETRAS, resaltado SCR-75
│   └── SavedLyricsScreen.kt        # NUEVO: SCR-71
└── navigation/RolaNavHost.kt       # capa de Letras, rutas ajustes?resaltar y ajustes/letras, búsqueda pendiente

app/src/test/java/com/luis/rola/core/lyrics/
├── LrcTest.kt, MatchingTest.kt, LrclibParseTest.kt, LyricsRepositoryTest.kt
app/src/test/java/com/luis/rola/core/data/PreferencesRepositoryTest.kt   # + claves nuevas

app/src/androidTest/java/com/luis/rola/
├── core/database/MigrationTest.kt          # + 2→3
├── feature/lyrics/LyricsScreenTest.kt, LyricsSheetsTest.kt
├── feature/settings/SettingsScreenTest.kt, SavedLyricsScreenTest.kt
└── feature/library/PreferenciasEnMemoria.kt # + claves nuevas
```

**Decisión de estructura**: módulo `app` y paquetes de DEC-20 (`core.lyrics` y `feature.lyrics` ya previstos).

## Seguimiento de complejidad

Sin violaciones de la constitución.

## Notas para el reporte

- `org.json` en pruebas JVM: el análisis de respuestas se prueba de verdad solo si `org.json` real está en el classpath de pruebas; si no lo está (Android stub), se agrega `testImplementation("org.json:json")` **solo con aprobación de Brian**, o se prueba en `androidTest`. Se decide en B6 y se anota.
- TBL-LYRICS lista `tags` como fuente: no se usa (PEND-04); propuesta al grafo, ninguna.
- «Carpeta de letras»: la tarea la ubica en LETRAS; Figma 40:1829 la pone en BIBLIOTECA. Manda Figma en lo visual (INV-08); se anota.
