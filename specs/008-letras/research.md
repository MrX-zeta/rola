# Investigación: Letras

**Fecha**: 2026-12-02 · **Spec**: [spec.md](spec.md)

## 1. Red sin dependencias nuevas

- **Decisión**: `HttpURLConnection` (HTTPS) + `org.json` del sistema, detrás de una interfaz `LyricsClient`. Permiso `INTERNET` en el manifiesto (primera vez). Sin Retrofit, OkHttp ni Ktor.
- **Por qué**: la tarea lo prefiere (cero dependencias) y son dos llamadas GET. `org.json` viene en Android; en pruebas JVM no está disponible con valores reales, así que el **análisis** de la respuesta se prueba con un cliente falso y con el análisis aislado en una función que recibe texto (ver §6).
- **Alternativas**: OkHttp/Retrofit (dependencia nueva, prohibida sin aprobación); Ktor (más peso).

## 2. API de LRCLIB (TEC-LRCLIB)

- **Decisión**: `GET https://lrclib.net/api/get?track_name=&artist_name=&album_name=&duration=` (duración en segundos enteros); si responde 404 o algo inválido, `GET /api/search?track_name=&artist_name=` (sin `artist_name` si el artista es desconocido). Encabezado `User-Agent: Rola/<versionName>`, sin correo ni datos personales. Espera de conexión y lectura: 10 s. Respuesta mayor a 512 KB se descarta.
- **Campos usados**: `id`, `trackName`, `artistName`, `albumName`, `duration` (s, decimal), `instrumental`, `plainLyrics`, `syncedLyrics`.
- **Por qué**: es lo que fija DEC-11 y TEC-LRCLIB; `/api/get` necesita artista, por eso sin artista se va directo a `/api/search`.
- **Errores**: sin conexión, DNS o tiempo agotado → `Fallo.SinConexion` (aviso con «Reintentar»); 404, cuerpo vacío o inválido → `SinResultado` (SCR-63); 429/5xx → `SinConexion` (reintentable). Nunca se lanza al hilo principal: todo en `Dispatchers.IO` y fuera del servicio de reproducción (INV-10, INV-11).

## 3. Limpieza del título (DEC-11)

- **Decisión**: función pura `limpiarTitulo(titulo, artista)`: quita sufijos entre paréntesis o corchetes con palabras clave (official, video, audio, lyrics, letra, visualizer, hd, 4k, remaster…), «Artista - » al inicio cuando coincide con el artista (o cualquier «X - Y» si no hay artista: queda Y y X se usa como artista), `ft./feat.` del final, espacios dobles. No toca paréntesis sin palabra clave («(en vivo)» se conserva).
- **Alternativas**: limpiar todo paréntesis (pierde «(en vivo)», que es otra versión).

## 4. Archivo `.lrc` en la carpeta elegida

- **Decisión**: Storage Access Framework sin librerías: `ActivityResultContracts.OpenDocumentTree` con `EXTRA_INITIAL_URI` a `primary:SnapTube Audio` (si no existe, el sistema abre su raíz); `takePersistableUriPermission(READ)`; se guarda la URI en `lyrics_folder_uri`. Para buscar: `DocumentsContract.buildChildDocumentsUriUsingTree` + consulta de `DISPLAY_NAME` y `DOCUMENT_ID`, solo el primer nivel de la carpeta. Nombre del audio: `DISPLAY_NAME` del MediaStore pedido por id al buscar (no se agrega a `Song`). Coincide el nombre base sin importar mayúsculas y extensión `.lrc`/`.LRC`. Archivo mayor a 256 KB o con bytes nulos se descarta.
- **Nombre en Ajustes**: `DISPLAY_NAME` del documento raíz del árbol. Si la consulta falla (permiso revocado, carpeta borrada) → «sin carpeta».
- **Por qué**: DEC-10 pide selector y permiso persistente; `androidx.documentfile` no está instalado y no hace falta.
- **Alternativas**: buscar en subcarpetas (más lento y no pedido; queda anotado como posible mejora); `READ_EXTERNAL_STORAGE` (no existe para `.lrc` en API 33+).

## 5. Formato LRC

- **Decisión**: parser puro: etiquetas `[mm:ss]`, `[mm:ss.x]`, `[mm:ss.xx]`, `[mm:ss.xxx]` (minutos de 1 a 3 cifras), varias al inicio de una línea; metadatos `[xx:texto]` ignorados; `[offset:±ms]` resta el valor a todos los tiempos (positivo = la letra aparece antes, convención LRC). Líneas con tiempo y texto vacío se conservan como pausa. Se ordena por tiempo. Sin ninguna etiqueta de tiempo → texto plano (líneas tal cual, sin las de metadatos). Tope 5 000 líneas.
- **Validación INV-10**: tiempos negativos tras el offset se llevan a 0; tiempos > 6 h se descartan.

## 6. Línea activa y desfase

- **Decisión**: `lineaActiva(lineas, posicionMs, desfaseMs)` = índice de la última línea con `tiempo ≤ posición + desfase` (búsqueda binaria), `-1` antes de la primera. Desfase **positivo adelanta** la letra (misma convención que `[offset:]`). Pasos de 500 ms, tope ±10 000 ms; se guarda en `lyrics.offset_ms`.
- **Posición**: `rememberPosition(state)` (ya existe para la barra) en vez de consultar al controlador.
- **Seguimiento**: `LazyColumn` con `animateScrollToItem` (≤ 300 ms vía `animateScrollBy` con `tween`) o `scrollToItem` con reducir movimiento. Si `isScrollInProgress` por arrastre del usuario, se pausa y vuelve tras 4 s sin tocar.

## 7. Dónde vive Letras en la navegación

- **Decisión**: capa dentro de `PlayerOverlay`, igual que la Cola (`sheet.lyricsOpen`), con la misma transición (subir + fundido ≤ 300 ms; fundido con reducir movimiento). SCR-61 y SCR-62 son `ModalBottomSheet` con el estilo de las hojas existentes (como `SleepTimerSheet`).
- **Ir a Ajustes con LRCLIB apagado**: se cierra la capa de Reproduciendo, se navega a `ajustes?resaltar=lrclib` y se anota `busquedaPendiente = mediaId` en el `LyricsViewModel` (vive en el `NavHost`). Al volver, si `lrclib_enabled` es verdadero y la canción actual es la pendiente, se reabre Reproduciendo con Letras y se busca una vez; la marca se borra en cualquier caso.
- **Alternativas**: ruta de navegación propia para Letras (rompe la capa que crece desde la tarjeta y su color).

## 8. Borrar canción → borrar letra (DEC-08)

- **Decisión**: `LibraryRepository.forgetSong` suma `lyricsDao.delete(mediaId)`; es el único camino tras un borrado confirmado.
- **Letras de canciones que ya no están** (borradas fuera de Rola): no aparecen en SCR-71 (se cruza con la biblioteca) ni cuentan en el total; se dejan en la tabla (como Favoritas, FR-031 de 004).

## 9. Tamaño mostrado

- **Decisión**: bytes UTF-8 del contenido (`LENGTH(CAST(content AS BLOB))`), en KB redondeados hacia arriba («1 KB» mínimo). Total = suma de lo mostrado.

## 10. Color de Letras

- **Decisión**: `rememberCoverColors(song)` (Palette, ya instalada) como Reproduciendo; línea activa con `colores.accent`, demás con `colores.content` a menor opacidad; contraste verificado con `Contrast.kt`.

## 11. Movimiento (DEC-28, skill `animate` en B6)

- Entrada/salida de Letras: misma `AnimatedVisibility` que la Cola.
- Cambio de línea: color con `animateColorAsState` (150 ms) y desplazamiento ≤ 300 ms; con reducir movimiento, sin animar.
- SCR-75: borde de acento con opacidad que pulsa (infinita, 2 ciclos de ~800 ms y queda fijo) — con reducir movimiento, fijo desde el inicio.
- Hojas: la animación de `ModalBottomSheet` de siempre.
