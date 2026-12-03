# Modelo de datos: Letras

## Room · tabla `lyrics` (TBL-LYRICS) · v2 → v3

| Columna | Tipo | Regla |
|---|---|---|
| `media_id` | INTEGER, PK | `Song.id` (MediaStore `_ID`). Una letra por canción. |
| `source` | TEXT | `local` o `lrclib` (no se usa `tags`: PEND-04). |
| `synced` | INTEGER (bool) | Verdadero si el contenido tiene etiquetas de tiempo. |
| `content` | TEXT | Contenido LRC o texto plano tal cual llegó (validado, ≤ 256 KB). |
| `offset_ms` | INTEGER | Desfase del usuario, −10 000…10 000, múltiplo de 500. Por defecto 0. |
| `lrclib_id` | INTEGER, nulo | Id de LRCLIB si vino de ahí. |
| `duration_s` | REAL, nulo | Duración de la letra según LRCLIB (para «Cambiar letra»). |
| `saved_at` | INTEGER | Milisegundos de época al guardar. |

- Migración: `AutoMigration(from = 2, to = 3)` (solo agrega tabla). Esquema exportado `app/schemas/.../3.json`. Prueba en `MigrationTest`.
- Instrumental de LRCLIB: se guarda con `synced = false` y `content = ""`; se muestra el mensaje de instrumental (FR caso límite).

### `LyricsDao`

- `get(mediaId): LyricsEntity?`
- `upsert(entity)`
- `setOffset(mediaId, offsetMs)`
- `delete(mediaId)` · `deleteAll()` · `restore(entity)` (para «Deshacer»)
- `all(): Flow<List<LyricsRow>>` con `media_id`, `source`, `synced`, `bytes` (`LENGTH(CAST(content AS BLOB))`)

## DataStore `rola_ajustes` (KV-DATASTORE)

| Clave | Tipo | Por defecto |
|---|---|---|
| `lrclib_enabled` | Boolean | `false` |
| `lyrics_folder_uri` | String | ninguna |

Lectura tolerante como las demás (archivo ilegible → por defecto; guardar falla → se aplica en pantalla).

## En memoria

- **`LrcLine(timeMs: Long?, text: String)`** · `Lyrics(lines: List<LrcLine>, synced: Boolean)` — resultado del parser.
- **`LrclibResult(id, title, artist, album, durationS: Double?, instrumental, synced: String?, plain: String?)`** — validado; temporal.
- **Estado de Letras** (`LyricsUiState`):
  - `Cargando` → buscando guardada/carpeta (sin red).
  - `Opciones` (SCR-61) → nada encontrado y sin intento previo.
  - `Buscando` (internet, con progreso).
  - `Mostrando(lyrics, fuente, offsetMs, puedeCambiar)` (SCR-60).
  - `SinLetra` (SCR-63) → se intentó y no hubo.
  - `Instrumental`.
  - Evento único `SinConexion` → aviso con «Reintentar».
- **«Se intentó» por canción**: en memoria del proceso (conjunto de `media_id`); al reabrir la app se vuelve a ofrecer SCR-61. *Supuesto*: el grafo no pide recordarlo entre reinicios.

### Transiciones

```
abrir ─▶ Cargando ─┬─ guardada / .lrc ─▶ Mostrando
                   ├─ no hay, sin intento ─▶ Opciones
                   └─ no hay, con intento ─▶ SinLetra
Opciones/SinLetra ─ teléfono ─▶ selector ─▶ Cargando (carpeta) ─▶ Mostrando | SinLetra
Opciones/SinLetra ─ internet (encendido) ─▶ Buscando ─┬─ resultado ─▶ Mostrando
                                                     ├─ sin resultado ─▶ SinLetra
                                                     └─ sin conexión ─▶ estado previo + aviso «Reintentar»
Opciones/SinLetra ─ internet (apagado) ─▶ Ajustes resaltado ─ volver encendido ─▶ Buscando (una vez)
Mostrando ─ Cambiar letra ─▶ hoja SCR-62 ─ Usar esta ─▶ Mostrando (reemplazada)
cambio de canción ─▶ Cargando
```
