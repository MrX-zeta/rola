package com.luis.rola.core.lyrics

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

// Letras inventadas: nunca se copian letras reales en las pruebas.
class LrcTest {

    private fun tiempos(l: Lyrics) = l.lines.map { it.timeMs }
    private fun textos(l: Lyrics) = l.lines.map { it.text }

    @Test
    fun `reconoce los cuatro formatos de tiempo`() {
        val l = parseLrc("[01:02]a\n[01:02.5]b\n[01:02.50]c\n[01:02.500]d\n[100:00.00]e")
        assertTrue(l.synced)
        assertEquals(listOf(62_000L, 62_500, 62_500, 62_500, 6_000_000), tiempos(l))
    }

    @Test
    fun `varias etiquetas en una linea la repiten en cada tiempo y queda ordenado`() {
        val l = parseLrc("[00:10.00][00:30.00]estribillo de prueba\n[00:20.00]verso")
        assertEquals(listOf(10_000L, 20_000, 30_000), tiempos(l))
        assertEquals(listOf("estribillo de prueba", "verso", "estribillo de prueba"), textos(l))
    }

    @Test
    fun `ignora metadatos y respeta offset positivo y negativo`() {
        val base = "[ar:Nadie]\n[ti:Inventada]\n[al:Disco]\n[by:yo]\n[length:03:00]\n[00:10.00]hola"
        assertEquals(listOf(LrcLine(10_000, "hola")), parseLrc(base).lines)
        assertEquals(listOf(9_500L), tiempos(parseLrc("[offset:+500]\n$base")))
        assertEquals(listOf(10_500L), tiempos(parseLrc("[offset:-500]\n$base")))
    }

    @Test
    fun `sin etiquetas de tiempo es texto plano sin metadatos ni bordes vacios`() {
        val l = parseLrc("\n[ar:Nadie]\nprimera\n\n[Coro]\nsegunda\n\n")
        assertFalse(l.synced)
        assertEquals(listOf("primera", "", "[Coro]", "segunda"), textos(l))
        assertTrue(l.lines.all { it.timeMs == null })
    }

    @Test
    fun `lineas vacias con tiempo se conservan como pausa`() {
        assertEquals(listOf("uno", "", "dos"), textos(parseLrc("[00:01]uno\n[00:05]\n[00:09]dos")))
    }

    @Test
    fun `tiempos negativos tras el offset quedan en cero y los de mas de 6 h se descartan`() {
        assertEquals(listOf(0L, 1_000), tiempos(parseLrc("[offset:2000]\n[00:01]a\n[00:03]b\n[999:00]c")))
    }

    @Test
    fun `linea activa con y sin desfase`() {
        val l = parseLrc("[00:10]a\n[00:20]b\n[00:30]c").lines
        assertEquals(-1, activeLine(l, 9_999, 0))
        assertEquals(0, activeLine(l, 10_000, 0))
        assertEquals(1, activeLine(l, 25_000, 0))
        assertEquals(2, activeLine(l, 99_000, 0))
        assertEquals(1, activeLine(l, 19_500, 500)) // desfase +0.5 s adelanta
        assertEquals(0, activeLine(l, 20_000, -500))
        assertEquals(-1, activeLine(emptyList(), 5_000, 0))
    }
}
