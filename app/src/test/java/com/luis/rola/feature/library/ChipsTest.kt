package com.luis.rola.feature.library

import org.junit.Assert.assertEquals
import org.junit.Test

class ChipsTest {

    @Test
    fun elContenidoLlegaDesdeElLadoDelChipNuevo() {
        assertEquals(1, direccionChip(LibraryTab.Listas, LibraryTab.Canciones)) // a la derecha
        assertEquals(-1, direccionChip(LibraryTab.Canciones, LibraryTab.Albumes)) // a la izquierda
        assertEquals(1, direccionChip(LibraryTab.Albumes, LibraryTab.Artistas)) // vecino
        assertEquals(0, direccionChip(LibraryTab.Artistas, LibraryTab.Artistas))
    }
}
