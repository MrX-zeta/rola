package com.luis.rola.core.database

import com.luis.rola.core.data.SearchRecents
import com.luis.rola.core.data.Song
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test

/** Recientes de Buscar (DEC-33, TBL-SEARCH-RECENTS). */
class SearchRecentDaoTest {

    private val db = memoryDb()
    private var reloj = 0L
    private val canciones = MutableStateFlow((1L..12L).map { Song(it, "Canción $it", "Ana Vela", null, 60_000) })
    private val recientes = SearchRecents(db.searchRecents(), canciones) { ++reloj }

    @After
    fun cerrar() = db.close()

    private suspend fun ids() = recientes.songs.first().map { it.id }

    @Test
    fun maximoOchoLaMasRecienteArribaYLaRepetidaSube() = runBlocking {
        (1L..10L).forEach { recientes.record(it) }
        assertEquals((10L downTo 3L).toList(), ids())
        recientes.record(5)
        assertEquals(listOf(5L, 10L, 9L, 8L, 7L, 6L, 4L, 3L), ids()) // sin repetir
    }

    @Test
    fun deshacerDevuelveUnaYTodasEnSuLugar() = runBlocking {
        (1L..3L).forEach { recientes.record(it) }
        val deshacerUna = recientes.remove(2)!!
        assertEquals(listOf(3L, 1L), ids())
        deshacerUna()
        assertEquals(listOf(3L, 2L, 1L), ids())
        val deshacerTodas = recientes.clear()!!
        assertEquals(emptyList<Long>(), ids())
        deshacerTodas()
        assertEquals(listOf(3L, 2L, 1L), ids())
    }

    @Test
    fun deshacerNoPasaElTopeNiBajaUnaReproducidaDespues() = runBlocking {
        (1L..8L).forEach { recientes.record(it) }
        val deshacer = recientes.clear()!!
        recientes.record(1) // vuelve a sonar antes de deshacer
        recientes.record(11)
        deshacer()
        assertEquals(listOf(11L, 1L, 8L, 7L, 6L, 5L, 4L, 3L), ids())
    }

    @Test
    fun unaBorradaDelTelefonoSale() = runBlocking {
        (1L..3L).forEach { recientes.record(it) }
        canciones.value = canciones.value.filter { it.id != 3L } // borrada fuera de la app: no se ve
        assertEquals(listOf(2L, 1L), ids())
        db.playlists().forgetSong(2) // borrada por la app (DEC-08): sale su fila
        canciones.value = canciones.value.filter { it.id != 2L }
        assertEquals(listOf(1L), ids())
        canciones.value = canciones.value + Song(2, "Canción 2", "Ana Vela", null, 60_000) // aunque vuelva, ya no estaba
        assertEquals(listOf(1L), ids())
    }
}
