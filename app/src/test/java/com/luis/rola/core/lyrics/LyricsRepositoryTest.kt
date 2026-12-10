package com.luis.rola.core.lyrics

import com.luis.rola.core.data.PreferencesRepository
import com.luis.rola.core.data.Song
import com.luis.rola.core.data.SongSort
import com.luis.rola.core.data.ThemeMode
import com.luis.rola.core.database.LyricsDao
import com.luis.rola.core.database.LyricsEntity
import com.luis.rola.core.database.SavedLyricsRow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

// Letras y respuestas inventadas.
class LyricsRepositoryTest {

    internal class Dao : LyricsDao {
        val filas = MutableStateFlow(mapOf<Long, LyricsEntity>())
        override suspend fun get(mediaId: Long) = filas.value[mediaId]
        override suspend fun upsert(lyrics: LyricsEntity) { filas.value += lyrics.mediaId to lyrics }
        override suspend fun setOffset(mediaId: Long, offsetMs: Int) {
            filas.value[mediaId]?.let { filas.value += mediaId to it.copy(offsetMs = offsetMs) }
        }
        override suspend fun delete(mediaId: Long) { filas.value -= mediaId }
        override suspend fun deleteAll() { filas.value = emptyMap() }
        override fun saved() = filas.map { m -> m.values.map { SavedLyricsRow(it.mediaId, it.synced, it.content.length.toLong()) } }
    }

    internal class Cliente : LyricsClient {
        var exacta: LrclibOutcome = LrclibOutcome.NotFound
        var busqueda: LrclibOutcome = LrclibOutcome.NotFound
        val pedidos = mutableListOf<String>()
        override suspend fun get(title: String, artist: String, album: String?, durationS: Int): LrclibOutcome {
            pedidos += "get:$title|$artist|$durationS"
            return exacta
        }
        override suspend fun search(title: String, artist: String?): LrclibOutcome {
            pedidos += "search:$title|$artist"
            return busqueda
        }
    }

    internal class Carpeta(val archivos: Map<String, String>) : LyricsFolder {
        override suspend fun find(folderUri: String, audioFileName: String) = archivos[audioFileName.substringBeforeLast('.') + ".lrc"]
        override suspend fun name(folderUri: String) = "Letras"
    }

    internal class Prefs : PreferencesRepository {
        override val onboardingCompleted = MutableStateFlow(true)
        override suspend fun completeOnboarding() {}
        override val sortOrder = MutableStateFlow(SongSort())
        override suspend fun setSortOrder(sort: SongSort) {}
        override val theme = MutableStateFlow(ThemeMode.DARK)
        override suspend fun setTheme(mode: ThemeMode) {}
        override val lastScanAt = MutableStateFlow<Long?>(null)
        override suspend fun setLastScanAt(epochMs: Long) {}
        override val lrclibEnabled = MutableStateFlow(true)
        override suspend fun setLrclibEnabled(enabled: Boolean) { lrclibEnabled.value = enabled }
        override val lyricsFolderUri = MutableStateFlow<String?>("content://arbol")
        override suspend fun setLyricsFolderUri(uri: String) { lyricsFolderUri.value = uri }
    }

    private val cancion = Song(1, "Madrugada (Official Video)", "Ana Vela", "Disco", 222_000)
    private val otra = Song(2, "Agua de mar", "Ana Vela", null, 180_000)
    private val dao = Dao()
    private val cliente = Cliente()
    private val prefs = Prefs()
    private val canciones = MutableStateFlow(listOf(cancion, otra))

    private fun repo(archivos: Map<String, String> = emptyMap()) =
        LyricsRepository(dao, cliente, Carpeta(archivos), prefs, canciones, { if (it == 1L) "Madrugada.mp3" else null }) { 99L }

    private fun resultado(id: Long, dur: Double?, sinc: String? = "[00:01.00]la la") =
        LrclibResult(id, "Madrugada", "Ana Vela", null, dur, false, sinc, "la la")

    @Test
    fun `la guardada va primero y si no, el lrc de la carpeta se lee y se guarda`() = runBlocking {
        val r = repo(mapOf("Madrugada.lrc" to "[00:02.00]linea inventada"))
        val leida = r.local(cancion)!!
        assertEquals(FUENTE_LOCAL, leida.source)
        assertEquals(listOf(LrcLine(2_000, "linea inventada")), leida.lyrics.lines)
        assertEquals(99L, dao.filas.value[1]!!.savedAt)
        prefs.lyricsFolderUri.value = null // ya guardada: no hace falta la carpeta
        assertEquals(leida, r.local(cancion))
    }

    @Test
    fun `sin carpeta, sin archivo o archivo vacio no hay letra local`() = runBlocking {
        prefs.lyricsFolderUri.value = null
        assertNull(repo(mapOf("Madrugada.lrc" to "[00:01]x")).local(cancion))
        prefs.lyricsFolderUri.value = "content://arbol"
        assertNull(repo().local(cancion))
        assertNull(repo(mapOf("Madrugada.lrc" to "\n\n")).local(cancion))
        assertNull(repo().local(otra)) // sin nombre de archivo
    }

    @Test
    fun `apagado no llama a la red`() = runBlocking {
        prefs.lrclibEnabled.value = false
        assertEquals(OnlineOutcome.Disabled, repo().online(cancion))
        assertEquals(LrclibOutcome.Offline, repo().alternatives(cancion)) // «Cambiar letra» de una letra ya guardada
        assertTrue(cliente.pedidos.isEmpty())
    }

    @Test
    fun `envia el titulo limpio y guarda la exacta`() = runBlocking {
        cliente.exacta = LrclibOutcome.Found(listOf(resultado(5, 223.0)))
        val r = repo().online(cancion) as OnlineOutcome.Found
        assertEquals(listOf("get:Madrugada|Ana Vela|222"), cliente.pedidos)
        assertEquals(FUENTE_LRCLIB, r.lyrics.source)
        val fila = dao.filas.value[1]!!
        assertEquals(5L, fila.lrclibId)
        assertEquals(223.0, fila.durationS!!, 0.0)
        assertTrue(fila.synced)
    }

    @Test
    fun `sin exacta busca y guarda la mas parecida`() = runBlocking {
        cliente.busqueda = LrclibOutcome.Found(listOf(resultado(1, 260.0), resultado(2, 221.0, sinc = null)))
        repo().online(cancion)
        assertEquals(listOf("get:Madrugada|Ana Vela|222", "search:Madrugada|Ana Vela"), cliente.pedidos)
        assertEquals(2L, dao.filas.value[1]!!.lrclibId)
        assertEquals(false, dao.filas.value[1]!!.synced)
    }

    @Test
    fun `sin artista va directo a la busqueda`() = runBlocking {
        repo().online(cancion.copy(title = "Madrugada", artist = null))
        assertEquals(listOf("search:Madrugada|null"), cliente.pedidos)
    }

    @Test
    fun `sin resultado y sin conexion`() = runBlocking {
        assertEquals(OnlineOutcome.NotFound, repo().online(cancion))
        cliente.exacta = LrclibOutcome.Offline
        assertEquals(OnlineOutcome.Offline, repo().online(cancion))
        cliente.exacta = LrclibOutcome.NotFound
        cliente.busqueda = LrclibOutcome.Offline
        assertEquals(OnlineOutcome.Offline, repo().online(cancion))
        assertTrue(dao.filas.value.isEmpty())
    }

    @Test
    fun `instrumental se guarda sin lineas`() = runBlocking {
        cliente.exacta = LrclibOutcome.Found(listOf(resultado(3, 222.0, sinc = null).copy(plain = null, instrumental = true)))
        assertTrue((repo().online(cancion) as OnlineOutcome.Found).lyrics.instrumental)
    }

    @Test
    fun `alternativas ordenadas, elegir reemplaza y el desfase tiene tope`() = runBlocking {
        cliente.busqueda = LrclibOutcome.Found(listOf(resultado(1, 260.0), resultado(2, 222.0)))
        val r = repo()
        assertEquals(listOf(2L, 1), (r.alternatives(cancion) as LrclibOutcome.Found).results.map { it.id })
        r.choose(cancion, resultado(1, 260.0))
        r.setOffset(1, 12_500)
        assertEquals(10_000, dao.filas.value[1]!!.offsetMs)
        r.setOffset(1, -500)
        assertEquals(-500, r.local(cancion)!!.offsetMs)
        r.choose(cancion, resultado(2, 222.0))
        assertEquals(0, dao.filas.value[1]!!.offsetMs)
    }

    @Test
    fun `guardadas A-Z sin canciones borradas, quitar se deshace y borrar todas`() = runBlocking {
        val r = repo()
        r.choose(cancion, resultado(1, 222.0))
        r.choose(otra, resultado(2, 180.0))
        dao.upsert(LyricsEntity(77, FUENTE_LOCAL, false, "x", savedAt = 1)) // canción que ya no existe
        assertEquals(listOf("Agua de mar", "Madrugada (Official Video)"), r.saved().first().map { it.song.title })
        val deshacer = r.remove(1)
        assertEquals(listOf(2L), r.saved().first().map { it.song.id })
        deshacer()
        assertEquals(2, r.saved().first().size)
        r.removeAll()
        assertTrue(r.saved().first().isEmpty())
    }
}
