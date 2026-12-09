package com.luis.rola.core.designsystem

import androidx.compose.runtime.mutableIntStateOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EntradaMostradaTest {

    @Test
    fun `nunca mostrada se anima`() = assertFalse(EntradaMostrada(mutableIntStateOf(0), 7).alGirar)

    @Test
    fun `mostrada en la misma actividad se repite al volver`() = assertFalse(EntradaMostrada(mutableIntStateOf(7), 7).alGirar)

    @Test
    fun `mostrada en otra actividad viene de un giro y al marcar se guarda la nueva`() {
        val guardada = mutableIntStateOf(3)
        val e = EntradaMostrada(guardada, 7)
        assertTrue(e.alGirar)
        e.marcar()
        assertFalse(e.alGirar) // la próxima vez que vuelva a ser visible, se anima
        assertEquals(7, guardada.intValue)
    }
}
