# Reporte · Tarea 09 · Letras

**Estado:** esperando revisión · **Spec:** `specs/008-letras/` · **Grafo leído:** 1.13.0

## Parte A · Arreglos (Ponytail full)
1. **Símbolo de Rola en claro:** `8cafe90 fix(home): símbolo de Rola legible en claro`. La «r» ya se pinta con `onSurface` y el punto con el color de marca (dos capas). Captura `t09-simbolo-claro.png`.
2. **`PlaybackStoreTest`:** era el entorno, no el código. En Windows, DataStore falla al renombrar `preferences_pb.tmp` sobre un archivo que ya existe. `3fd1307 test(media): DataStore de pruebas que reemplaza el archivo en Windows` arregla `PlaybackStoreTest` y `PreferencesRepositoryTest`. Unitarias ahora: **131 pruebas, 0 fallos**.

## Parte B · Letras
### Pasos B1–B5 (Ponytail off)
Spec Kit completo (`specify`, `clarify`, `plan`, `tasks`, `analyze`). Commit `d2ba936 docs(spec): 008 letras`. Aclaraciones: las propuestas de la tarea, más tres respuestas de Brian: sin botón ⋮ ni ícono central en Letras; quitar una letra solo con el bote y «Deshacer»; Ponytail a full para implementar.

### Paso B6 (Ponytail full)
| Commit | Qué |
|---|---|
| `b2213f6` feat(database) | Tabla `lyrics` con migración automática v2→v3 y prueba de migración. |
| `933fefb` feat(data) | `lrclib_enabled` y `lyrics_folder_uri` en `rola_ajustes`. |
| `c4b4a6c` feat(lyrics) | Parser LRC, línea activa con desfase, limpieza de título, cliente LRCLIB tras una interfaz (`HttpURLConnection` + `org.json`, sin dependencias nuevas), carpeta SAF y repositorio. |
| `635aafa` feat(lyrics) | SCR-60: ver la letra guardada o del teléfono; seguimiento y pausa de 4 s al desplazar. |
| `0a750b0` feat(lyrics) | SCR-61 y SCR-63: buscar en el teléfono o en LRCLIB. |
| `af4c0a8` feat(settings) | Sección LETRAS: interruptor de LRCLIB y resaltado SCR-75. |
| `1f9a7be` feat(lyrics) | SCR-62 «Cambiar letra» y desfase ±0.5 s (tope ±10 s). |
| `cb5ada7` feat(settings) | «Carpeta de letras» y SCR-71 «Letras descargadas». |
| `5c9dd73` fix(lyrics) | Lint, «0 KB» en cero y aviso de privacidad con la versión. |
| (último) fix(lyrics) | Borrar la letra de la canción que suena desde SCR-71 ya no deja la letra vieja en pantalla (hallazgo de ponytail-review). |

## Comprobaciones reales
- `.\gradlew :app:assembleDebug :app:lintDebug :app:testDebugUnitTest`: **BUILD SUCCESSFUL**. Unitarias: **131, 0 fallos**. Lint: **0 errores, 7 avisos, 1 nota**.
- `:app:assemblePerfil`: **BUILD SUCCESSFUL** (con el último arreglo).
- Compose e instrumentadas (`connectedAndroidTest`) en el emulador: pasaron **todas** en la última corrida completa, que fue antes del último arreglo de una línea (`LyricsViewModel.reset()`). No la repetí: el emulador se congeló varias veces y la prueba desinstala la app. Pendiente de repetir.
- Pruebas de interpretación de LRCLIB con respuestas **inventadas** (`LrclibParseTest`, instrumentada: `org.json` no funciona en JVM). No hay letras reales en pruebas ni en el repositorio.
- **Prueba manual en el emulador:**
  - Carpeta de letras = `/sdcard/Music` con `.lrc` inventados: la letra se encuentra, se guarda y se ve sincronizada (oscuro y claro). Con las letras guardadas, Ajustes dice «3 letras · 1 KB» y SCR-71 las lista.
  - LRCLIB con red: canción inventada → «Buscando la letra…» → «No encontramos la letra» (SCR-63). El cliente sí llegó al servidor y respondió «no hay».
  - Sin red (wifi y datos apagados): desde SCR-63 sale «Sin conexión. No pudimos buscar la letra.» con «Reintentar» (`t09-sin-conexion.png`).
  - **No probado:** una letra real de LRCLIB (las canciones del emulador tienen datos inventados y no devuelven resultados), así que tampoco pude abrir SCR-62 en vivo, y «reducir movimiento» no se probó a mano.

## Capturas (`ai/handoff/capturas/`)
`t09-simbolo-claro`, `t09-letras`, `t09-letras-claro`, `t09-opciones-letra`, `t09-opciones-letra-claro`, `t09-sin-letra`, `t09-sin-letra-claro`, `t09-sin-conexion`, `t09-letras-descargadas`, `t09-ajustes-letras`, `t09-ajustes-resaltado`.
**Falta `t09-cambiar-letra.png`** (SCR-62): no se pudo abrir en vivo (ver arriba). Está cubierta por `LyricsSheetsTest`. En oscuro, `t09-letras-descargadas` y `t09-ajustes-letras`; en claro no capturé SCR-71 ni Ajustes.

## design-critique (capturas del emulador contra Figma: SCR-60 claro 51:4780 y SCR-71 claro 51:5439 vistos de nuevo; SCR-61, 62 y 63 y las filas de Ajustes, contra lo leído al implementarlas)
- **Bien:** SCR-71 coincide con Figma (resumen con «Borrar todas», filas con portada de 48 dp, «Artista · Sincronizada · N KB», bote a la derecha); SCR-63 con relieve solo ahí (DEC-27); SCR-61 con las dos opciones; contraste correcto en claro y oscuro (la línea activa, `onSurface` y el acento verifican ≥ 4.5:1 con `Contrast.kt`).
- **Diferencias (para decidir):**
  1. **Desfase:** Figma dibuja dos píldoras con texto «−0.5» y «+0.5»; la app usa botones de ícono (− y +) de 48 dp (INV-06). Mismo comportamiento.
  2. **Líneas de la letra:** en Figma todas las líneas son oscuras y solo la activa cambia de color y tamaño; la app además atenúa las líneas según su distancia a la activa.
  3. **Barra de progreso en claro:** en Figma el tramo restante es negro; en la app, gris claro.
  4. **Fila de chips:** Figma pone «Cambiar letra» en la misma fila que «LRCLIB · Sincronizada»; la app lo pone como botón de texto aparte y solo cuando la duración difiere más de 2 s. El chip de origen dice «Teléfono» o «LRCLIB» según de dónde salió.
  5. **⋮ en la cabecera:** Figma lo dibuja; la app no (decisión de Brian: sin acción definida).
  6. **Fondo:** Figma tiñe el fondo con el color de la portada; con canciones sin portada (las del emulador) la app queda neutra; con portada usa `CoverColors`.
- **Texto mío (no está en Figma):** el subtítulo de «En internet» («Con LRCLIB, letras de la comunidad.») y «Busca un archivo .lrc en SnapTube Audio, Music o Download.» Confirmar redacción.

## Ponytail
Revisión antes de cada commit hasta US4. Para US5 y el pulido no la corrí antes del commit; la corrí ahora sobre `cb5ada7` y `5c9dd73`:
- **Corregido:** al borrar en SCR-71 la letra de la canción que suena, Letras seguía mostrándola (el estado vive en el `ViewModel` de actividad y `load` ignoraba la misma canción). Ahora SCR-71 llama a `LyricsViewModel.reset()`.
- **Sin corregir (inofensivo):** `LibraryRepository.forgetSong` borra la fila de la playlist y la letra en dos pasos, sin transacción; si se interrumpe entre ambos queda una letra huérfana que SCR-71 no muestra (solo lista canciones que existen). Sin prueba propia.

## Dudas y propuestas
1. **REQUIERE REVISIÓN HUMANA · red:** primera vez que la app usa `INTERNET` (`AndroidManifest.xml`). Solo con el interruptor encendido; solo salen título, artista, álbum y duración, con `User-Agent: Rola/<versión>`. Probar en el Redmi con una canción real conocida y con LRCLIB encendido, y abrir «Cambiar letra».
2. **Aviso «Sin conexión» detrás de la hoja:** al buscar en internet desde SCR-61 (hoja «Buscar letra») sin red, la hoja vuelve a salir y no vi el aviso: el `ModalBottomSheet` tapa el área del `SnackbarHost`. Desde SCR-63 sí se ve. Propuesta: que la hoja se cierre mientras busca (como al elegir carpeta) o poner el aviso dentro de la hoja. No lo cambié: es una decisión de diseño. Sin confirmar con el ojo; faltó una captura.
3. **Pruebas que faltan:** el `LyricsViewModel` y el flujo de navegación no tienen pruebas automáticas. Para el `ViewModel` hace falta `kotlinx-coroutines-test` (dependencia nueva: **espero aprobación**). `forgetSong` no tiene prueba propia.
4. **Grafo (propuestas, no lo edité):** (a) `privacidad_2_texto` ahora dice la versión del `User-Agent`: anotar en DEC-23 y TEC-LRCLIB; (b) SCR-61 se muestra directo como hoja sin pasar por la pantalla de Letras (la pantalla no se asoma mientras se resuelve); (c) SCR-71 quita una letra con el bote y «Deshacer», sin deslizar; (d) «Cambiar letra» solo si la letra viene de LRCLIB y la duración difiere más de 2 s.
5. **Figma:** actualizar el desfase (ícono o texto) y la barra de progreso en claro según la decisión de las diferencias 1–3.
6. Emulador inestable (ANR del sistema por falta de disco y lentitud); lo reinicié en frío. El Redmi no está en adb (solo `emulator-5554`): no instalé `perfil`.
7. Pendiente del dueño (de la tarea 08): probar `perfil` en el Redmi.

## Git
Rama `development`. Commits atómicos, en español, sin autoría de IA (revisado con `git log`). Sin PR, sin tocar `main`.
