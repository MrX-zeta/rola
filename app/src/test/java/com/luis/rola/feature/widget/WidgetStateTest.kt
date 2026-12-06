package com.luis.rola.feature.widget

import com.luis.rola.core.data.Song
import org.junit.Assert.assertEquals
import org.junit.Test

// Canciones inventadas.
class WidgetStateTest {

    private val a = Song(1, "Madrugada", "Ana Vela", null, 222_000)
    private val b = Song(2, "Agua de mar", "Ana Vela", null, 180_000)
    private val songs = listOf(a, b)

    @Test
    fun `lo que suena manda sobre lo guardado`() {
        assertEquals(WidgetState.Playing(a, true), widgetState(NowPlaying(1, true), savedId = 2, songs, hasPermission = true))
        assertEquals(WidgetState.Playing(a, false), widgetState(NowPlaying(1, false), savedId = null, songs, hasPermission = true))
    }

    @Test
    fun `sin servicio muestra la guardada en pausa`() {
        assertEquals(WidgetState.Playing(b, false), widgetState(null, savedId = 2, songs, hasPermission = true))
    }

    @Test
    fun `canciones borradas no se muestran`() {
        assertEquals(WidgetState.Playing(b, false), widgetState(NowPlaying(9, true), savedId = 2, songs, hasPermission = true))
        assertEquals(WidgetState.Empty, widgetState(null, savedId = 9, songs, hasPermission = true))
    }

    @Test
    fun `sin nada o sin permiso queda vacio`() {
        assertEquals(WidgetState.Empty, widgetState(null, savedId = null, songs, hasPermission = true))
        assertEquals(WidgetState.Empty, widgetState(NowPlaying(1, true), savedId = 1, songs, hasPermission = false))
    }
}
