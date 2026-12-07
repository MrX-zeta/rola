package com.luis.rola.core.lyrics

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MatchingTest {

    @Test
    fun `limpia sufijos de video y letra pero conserva en vivo`() {
        assertEquals("Camino lento" to "Marea Alta", cleanTitle("Camino lento (Official Video)", "Marea Alta"))
        assertEquals("Camino lento" to "Marea Alta", cleanTitle("Camino lento [Lyrics]", "Marea Alta"))
        assertEquals("Camino lento (en vivo)" to "Marea Alta", cleanTitle("Camino lento (en vivo)", "Marea Alta"))
    }

    @Test
    fun `quita el artista del inicio y lo toma si no habia`() {
        assertEquals("Eco" to "las nubes", cleanTitle("Las Nubes - Eco", "las nubes"))
        assertEquals("Eco" to "Las Nubes", cleanTitle("Las Nubes - Eco (Audio)", null))
        assertEquals("Uno - Dos" to "Otro", cleanTitle("Uno - Dos", "Otro"))
    }

    @Test
    fun `quita invitados del final`() {
        assertEquals("Verano 98" to "Club Sol", cleanTitle("Verano 98 feat. Ana Vela", "Club Sol"))
        assertEquals("Verano 98" to "Club Sol", cleanTitle("Verano 98 ft Ana Vela", "Club Sol"))
    }

    @Test
    fun `diferencia de duracion y tolerancia de 2 s`() {
        assertEquals(5, durationDiff(222_000, 227.0))
        assertEquals(-3, durationDiff(222_000, 219.0))
        assertEquals(null, durationDiff(222_000, null))
        assertFalse(needsChange(222_000, 224.0))
        assertTrue(needsChange(222_000, 224.5))
        assertFalse(needsChange(222_000, null))
    }

    private fun r(id: Long, dur: Double?, sinc: Boolean) =
        LrclibResult(id, "t", "a", null, dur, false, if (sinc) "[00:01]x" else null, "x")

    @Test
    fun `ordena por parecido, sin duracion al final y sincronizada antes ante empate`() {
        val orden = sortByMatch(listOf(r(1, null, true), r(2, 250.0, true), r(3, 223.0, false), r(4, 223.0, true)), 222_000)
        assertEquals(listOf(4L, 3, 2, 1), orden.map { it.id })
    }
}
