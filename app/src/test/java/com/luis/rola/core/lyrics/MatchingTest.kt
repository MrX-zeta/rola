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
    fun `tolerancia de 2 s`() {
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

    @Test
    fun `colapsa las repetidas y conserva la primera`() {
        fun ids(vararg r: LrclibResult) = collapseRepeated(r.toList()).map { it.id }
        assertEquals(listOf(1L), ids(r(1, 206.0, true), r(2, 206.0, true), r(3, 207.0, true).copy(title = "T", artist = "A")))
        // ±1 s contra la conservada, no en cadena.
        assertEquals(listOf(1L, 3), ids(r(1, 200.0, true), r(2, 201.0, true), r(3, 202.0, true)))
        // Otro tipo, artista, título o duración: nada cambia.
        val distintas = arrayOf(
            r(1, 206.0, true), r(2, 206.0, false), r(3, 206.0, false).copy(instrumental = true, plain = null), r(4, null, true),
            r(5, 206.0, true).copy(artist = "b"), r(6, 206.0, true).copy(title = "t (en vivo)"), r(7, 214.0, true),
        )
        assertEquals(distintas.map { it.id }, ids(*distintas))
        assertEquals(listOf(1L), ids(r(1, null, true), r(2, null, true)))
    }
}
