package com.luis.rola.core.media

import com.luis.rola.core.data.Song
import org.junit.Assert.assertEquals
import org.junit.Test

class MediaItemSongTest {

    @Test
    fun laCancionVuelveDelReproductorConSuDuracion() {
        val cancion = Song(7, "Madrugada", "Ana Vela", "Disco", 206_000)
        assertEquals(cancion, cancion.toMediaItem().toSong())
        val sinDuracion = cancion.copy(durationMs = 0)
        assertEquals(sinDuracion, sinDuracion.toMediaItem().toSong())
    }
}
