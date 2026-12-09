package com.luis.rola.navigation

import androidx.compose.runtime.saveable.SaverScope
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ParaListaSaverTest {

    private val scope = SaverScope { true }

    @Test
    fun `ida y vuelta conserva canciones, detalle y grupo`() {
        val p = ParaLista(listOf(3L, 1L, 2L), "Marea · 3 canciones", grupo = true)
        val guardado = with(ParaLista.Saver) { scope.save(p) }!!
        assertEquals(p, ParaLista.Saver.restore(guardado))
    }

    @Test
    fun `sin hoja no se guarda nada`() = assertNull(with(ParaLista.Saver) { scope.save(null) })
}
