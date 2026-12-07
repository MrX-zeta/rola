package com.luis.rola.core.lyrics

import com.luis.rola.core.data.PreferencesRepository
import com.luis.rola.core.data.Song
import com.luis.rola.core.database.LyricsDao
import com.luis.rola.core.database.LyricsEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

const val FUENTE_LOCAL = "local"
const val FUENTE_LRCLIB = "lrclib"
const val DESFASE_MAX_MS = 10_000

/** Letra lista para mostrar. Sin líneas = instrumental (LRCLIB). [durationS]: la de LRCLIB, para «Cambiar letra». */
data class SavedLyrics(val lyrics: Lyrics, val source: String, val offsetMs: Int, val durationS: Double?, val lrclibId: Long? = null) {
    val instrumental get() = lyrics.lines.isEmpty()
}

sealed interface OnlineOutcome {
    data class Found(val lyrics: SavedLyrics) : OnlineOutcome
    data object NotFound : OnlineOutcome
    data object Offline : OnlineOutcome
    data object Disabled : OnlineOutcome
}

/** Fila de «Letras descargadas» (SCR-71). */
data class SavedEntry(val song: Song, val synced: Boolean, val bytes: Long)

/** Letras por canción en el orden de DEC-10: guardada, `.lrc` de la carpeta, LRCLIB. Lo hallado se guarda. */
class LyricsRepository(
    private val dao: LyricsDao,
    private val client: LyricsClient,
    private val folder: LyricsFolder,
    private val preferences: PreferencesRepository,
    private val songs: Flow<List<Song>>,
    private val fileName: suspend (Long) -> String?,
    private val clock: () -> Long = System::currentTimeMillis,
) {
    /** Sin red: la guardada o el `.lrc` de la carpeta elegida. */
    suspend fun local(song: Song): SavedLyrics? = dao.get(song.id)?.toSaved() ?: withContext(Dispatchers.IO) {
        val carpeta = preferences.lyricsFolderUri.first() ?: return@withContext null
        val nombre = fileName(song.id) ?: return@withContext null
        val texto = folder.find(carpeta, nombre) ?: return@withContext null
        val letra = parseLrc(texto)
        if (letra.lines.isEmpty()) return@withContext null
        LyricsEntity(song.id, FUENTE_LOCAL, letra.synced, texto, savedAt = clock()).also { dao.upsert(it) }.toSaved()
    }

    /** LRCLIB (DEC-11): exacta con duración y, si no, la búsqueda general; se guarda la más parecida. */
    suspend fun online(song: Song): OnlineOutcome {
        if (!preferences.lrclibEnabled.first()) return OnlineOutcome.Disabled
        val (titulo, artista) = cleanTitle(song.title, song.artist)
        val exacta = if (artista == null) LrclibOutcome.NotFound else client.get(titulo, artista, song.album, (song.durationMs / 1000).toInt())
        val r = when (exacta) {
            is LrclibOutcome.Found -> exacta.results.first()
            LrclibOutcome.Offline -> return OnlineOutcome.Offline
            LrclibOutcome.NotFound -> when (val busqueda = client.search(titulo, artista)) {
                is LrclibOutcome.Found -> sortByMatch(busqueda.results, song.durationMs).first()
                LrclibOutcome.Offline -> return OnlineOutcome.Offline
                LrclibOutcome.NotFound -> return OnlineOutcome.NotFound
            }
        }
        return OnlineOutcome.Found(choose(song, r))
    }

    /** Versiones para «Cambiar letra» (SCR-62), de la más parecida a la menos. */
    suspend fun alternatives(song: Song): LrclibOutcome {
        if (!preferences.lrclibEnabled.first()) return LrclibOutcome.Offline // INV-01: apagado no sale nada a la red
        val (titulo, artista) = cleanTitle(song.title, song.artist)
        return when (val r = client.search(titulo, artista)) {
            is LrclibOutcome.Found -> LrclibOutcome.Found(sortByMatch(r.results, song.durationMs))
            else -> r
        }
    }

    /** Guarda [result] como la letra de [song] (desfase en cero). */
    suspend fun choose(song: Song, result: LrclibResult): SavedLyrics {
        val texto = result.synced ?: result.plain.orEmpty()
        val fila = LyricsEntity(song.id, FUENTE_LRCLIB, result.synced != null, texto, 0, result.id, result.durationS, clock())
        dao.upsert(fila)
        return fila.toSaved()
    }

    /** Desfase del usuario con tope ±10 s (DEC-10). */
    suspend fun setOffset(mediaId: Long, offsetMs: Int) = dao.setOffset(mediaId, offsetMs.coerceIn(-DESFASE_MAX_MS, DESFASE_MAX_MS))

    /** Letras de canciones que siguen en el teléfono, A–Z por título. */
    fun saved(): Flow<List<SavedEntry>> = combine(dao.saved(), songs) { filas, lista ->
        val porId = lista.associateBy { it.id }
        filas.mapNotNull { f -> porId[f.mediaId]?.let { SavedEntry(it, f.synced, f.bytes) } }.sortedBy { it.song.title.lowercase() }
    }

    /** Quita la letra y devuelve cómo deshacerlo. */
    suspend fun remove(mediaId: Long): suspend () -> Unit {
        val antes = dao.get(mediaId) ?: return {}
        dao.delete(mediaId)
        return { dao.upsert(antes) }
    }

    suspend fun removeAll() = dao.deleteAll()

    /** Nombre de la carpeta elegida; `null` si no hay o ya no hay acceso. */
    suspend fun folderName(folderUri: String): String? = withContext(Dispatchers.IO) { folder.name(folderUri) }
}

private fun LyricsEntity.toSaved() = SavedLyrics(
    if (content.isEmpty()) Lyrics(emptyList(), false) else parseLrc(content),
    source,
    offsetMs,
    durationS,
    lrclibId,
)
