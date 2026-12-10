package com.luis.rola.feature.lyrics

import com.luis.rola.core.data.Song
import com.luis.rola.core.database.LyricsEntity
import com.luis.rola.core.lyrics.LrclibOutcome
import com.luis.rola.core.lyrics.LrclibResult
import com.luis.rola.core.lyrics.LyricsClient
import com.luis.rola.core.lyrics.LyricsRepository
import com.luis.rola.core.lyrics.LyricsRepositoryTest
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

// Canciones y letras inventadas.
@OptIn(ExperimentalCoroutinesApi::class)
class LyricsViewModelTest {

    private val cancion = Song(1, "Madrugada", "Ana Vela", null, 222_000)
    private val dao = LyricsRepositoryTest.Dao()
    private val cliente = LyricsRepositoryTest.Cliente()
    private val prefs = LyricsRepositoryTest.Prefs().apply { lyricsFolderUri.value = null }
    private lateinit var vm: LyricsViewModel

    @Before
    fun preparar() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        val repo = LyricsRepository(dao, cliente, LyricsRepositoryTest.Carpeta(emptyMap()), prefs, MutableStateFlow(listOf(cancion)), { null }) { 1L }
        vm = LyricsViewModel(repo, prefs)
    }

    @After
    fun limpiar() = Dispatchers.resetMain()

    private suspend fun resuelto() = vm.state.first { it !is LyricsUiState.Loading && it !is LyricsUiState.Searching }

    private fun resultado() = LrclibResult(5, "Madrugada", "Ana Vela", null, 222.0, false, "[00:01.00]la la", "la la")

    @Test
    fun `sin nada guardado abre las opciones y con letra la muestra`() = runTest {
        vm.load(cancion)
        assertTrue(resuelto() is LyricsUiState.Options)
        dao.upsert(LyricsEntity(1, "local", true, "[00:01.00]hola", savedAt = 1))
        vm.reset()
        vm.load(cancion)
        assertTrue(resuelto() is LyricsUiState.Showing)
    }

    @Test
    fun `sin conexion desde las opciones queda en Sin letra con el aviso y no se marca como intentada`() = runTest {
        cliente.exacta = LrclibOutcome.Offline
        vm.load(cancion)
        resuelto()
        vm.searchOnline(cancion)
        assertEquals(LyricsUiState.NotFound(1), resuelto())
        assertEquals(LyricsEvent.Offline, vm.events.first())
        vm.reset()
        vm.load(cancion)
        assertTrue(resuelto() is LyricsUiState.Options)
    }

    @Test
    fun `sin resultado se recuerda y con resultado se guarda y avisa`() = runTest {
        vm.load(cancion)
        resuelto()
        vm.searchOnline(cancion)
        assertEquals(LyricsUiState.NotFound(1), resuelto())
        vm.reset()
        vm.load(cancion)
        assertEquals(LyricsUiState.NotFound(1), resuelto())

        cliente.exacta = LrclibOutcome.Found(listOf(resultado()))
        vm.searchOnline(cancion)
        assertTrue(resuelto() is LyricsUiState.Showing)
        assertEquals(LyricsEvent.Saved, vm.events.first())
    }

    @Test
    fun `con LRCLIB apagado no busca y pide encenderlo`() = runTest {
        prefs.lrclibEnabled.value = false
        vm.load(cancion)
        resuelto()
        vm.searchOnline(cancion)
        assertEquals(LyricsEvent.LrclibOff, vm.events.first())
        assertTrue(vm.state.value is LyricsUiState.Options)
        assertTrue(cliente.pedidos.isEmpty())
    }

    @Test
    fun `con Letras abierta y LRCLIB apagado queda en Sin letra y al abrirla de nuevo ofrece las opciones`() = runTest {
        prefs.lrclibEnabled.value = false
        vm.load(cancion, abierta = true)
        assertEquals(LyricsUiState.NotFound(1), resuelto())
        vm.load(cancion, abierta = true) // girar no la cambia
        assertEquals(LyricsUiState.NotFound(1), vm.state.value)
        assertTrue(cliente.pedidos.isEmpty())
        vm.load(cancion)
        assertTrue(resuelto() is LyricsUiState.Options)
    }

    @Test
    fun `con Letras abierta y LRCLIB encendido busca sola y sin conexion queda en Sin letra`() = runTest {
        val estados = mutableListOf<LyricsUiState>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.state.toList(estados) }
        cliente.exacta = LrclibOutcome.Offline
        vm.load(cancion, abierta = true)
        assertEquals(LyricsUiState.NotFound(1), vm.state.first { it is LyricsUiState.NotFound })
        assertTrue(LyricsUiState.Searching(1) in estados)
        assertEquals(LyricsEvent.Offline, vm.events.first())

        cliente.exacta = LrclibOutcome.Found(listOf(resultado()))
        vm.reset()
        vm.load(cancion, abierta = true)
        assertTrue(resuelto() is LyricsUiState.Showing)
    }

    @Test
    fun `saltando rapido solo se busca la primera y la ultima`() = runTest {
        val puerta = CompletableDeferred<Unit>()
        val titulos = mutableListOf<String>()
        val lento = object : LyricsClient by cliente {
            override suspend fun get(title: String, artist: String, album: String?, durationS: Int): LrclibOutcome {
                titulos += title
                puerta.await()
                return LrclibOutcome.Found(listOf(resultado()))
            }
        }
        val repo = LyricsRepository(dao, lento, LyricsRepositoryTest.Carpeta(emptyMap()), prefs, MutableStateFlow(emptyList()), { null }) { 1L }
        vm = LyricsViewModel(repo, prefs)
        listOf("Uno", "Dos", "Tres").forEachIndexed { i, t ->
            val id = i + 1L
            vm.load(cancion.copy(id = id, title = t), abierta = true)
            vm.state.first { it == LyricsUiState.Searching(id) }
        }
        puerta.complete(Unit)
        assertEquals(3L, vm.state.first { it is LyricsUiState.Showing }.mediaId)
        assertEquals(listOf("Uno", "Tres"), titulos)
        assertEquals(setOf(1L, 3L), dao.filas.value.keys) // la primera se guarda aunque ya no suene
    }

    @Test
    fun `cambiar letra llega sin repetidas y marca la fila de la letra en uso`() = runTest {
        val enUso = resultado().copy(id = 9, durationS = 260.0)
        dao.upsert(LyricsEntity(1, "lrclib", true, "[00:01.00]hola", lrclibId = 9, durationS = 260.0, savedAt = 1))
        cliente.busqueda = LrclibOutcome.Found(listOf(resultado(), resultado().copy(id = 6), enUso.copy(id = 8), enUso))
        vm.load(cancion)
        resuelto()
        vm.openChange(cancion)
        val hoja = vm.change.first { it is ChangeUi.Ready } as ChangeUi.Ready
        assertEquals(listOf(5L, 8), hoja.results.map { it.id })
        assertEquals(8L, hoja.currentId)
    }

    @Test
    fun `el desfase tiene tope de 10 s`() = runTest {
        dao.upsert(LyricsEntity(1, "local", true, "[00:01.00]hola", savedAt = 1))
        vm.load(cancion)
        resuelto()
        repeat(25) { vm.adjustOffset(LyricsViewModel.DESFASE_PASO_MS) }
        assertEquals(10_000, (vm.state.value as LyricsUiState.Showing).lyrics.offsetMs)
        assertEquals(10_000, dao.filas.value[1]!!.offsetMs)
    }
}
