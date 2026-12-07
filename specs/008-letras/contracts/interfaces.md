# Contratos: Letras

## 1. LRCLIB (salida a red, única permitida · INV-01)

Solo con `lrclib_enabled = true` y por acción del usuario.

| Llamada | Parámetros enviados | Respuestas |
|---|---|---|
| `GET https://lrclib.net/api/get` | `track_name` (limpio), `artist_name`, `album_name` (si se conoce), `duration` (s enteros) | 200 objeto · 404 sin resultado |
| `GET https://lrclib.net/api/search` | `track_name` (limpio), `artist_name` (si se conoce) | 200 lista (puede ser vacía) |

- Encabezado: `User-Agent: Rola/<versionName>`. Nada más (sin correo, sin ids del teléfono).
- Espera: 10 s de conexión y 10 s de lectura. Cuerpo > 512 KB → inválido.
- Validación de cada resultado: `id` numérico; textos ≤ 256 KB; `syncedLyrics` debe tener al menos una etiqueta de tiempo válida o se trata como `plainLyrics`; `duration` > 0 o nula.

## 2. Interfaces internas

```kotlin
// core/lyrics
interface LyricsClient {
    suspend fun get(title: String, artist: String, album: String?, durationS: Int): LrclibOutcome
    suspend fun search(title: String, artist: String?): LrclibOutcome
}
sealed interface LrclibOutcome {
    data class Found(val results: List<LrclibResult>) : LrclibOutcome
    data object NotFound : LrclibOutcome
    data object Offline : LrclibOutcome
}

interface LyricsFolder {           // SAF; falso en pruebas
    suspend fun find(audioDisplayName: String, folderUri: String): String? // contenido o null
    suspend fun name(folderUri: String): String?                            // null = sin acceso
}

class LyricsRepository(dao, client, folder, preferences, songFileName: suspend (Long) -> String?) {
    suspend fun local(song: Song): Saved?                 // guardada o .lrc (y lo guarda)
    suspend fun online(song: Song): OnlineOutcome          // get → search, guarda la mejor
    suspend fun alternatives(song: Song): List<Alternative>// /api/search ordenada por |Δduración|
    suspend fun choose(song: Song, result: LrclibResult)
    suspend fun setOffset(mediaId: Long, offsetMs: Int)
    fun saved(): Flow<List<SavedRow>>                      // SCR-71
    suspend fun remove(mediaId: Long): suspend () -> Unit  // devuelve «Deshacer»
    suspend fun removeAll()
}
```

## 3. Funciones puras (JUnit)

- `parseLrc(text): Lyrics`
- `activeLine(lines, positionMs, offsetMs): Int`
- `cleanTitle(title, artist): Pair<String, String?>`
- `durationDiff(songMs, lyricsS): Diff` → `Igual` (|Δ| ≤ 2 s), `Mas(n)`, `Menos(n)`, `Desconocida`
- `needsChange(songMs, lyricsS): Boolean` (> 2 s)
- `sortByMatch(results, songMs): List<LrclibResult>`
- `parseGet(json): LrclibResult?` · `parseSearch(json): List<LrclibResult>` — con respuestas **inventadas** en las pruebas.

## 4. Navegación

- `PlayerSheetState.lyricsOpen` (como `queueOpen`).
- Ruta `ajustes?resaltar={lrclib}`: Ajustes con la fila LRCLIB resaltada (SCR-75) y desplazada a la vista.
- Ruta `ajustes/letras`: Letras descargadas (SCR-71), hija de Ajustes.
