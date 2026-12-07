package com.luis.rola.core.media

import org.junit.Assert.assertEquals
import org.junit.Test

class DurationTest {
    @Test
    fun `formatea minutos y horas`() {
        assertEquals("0:00", formatDuration(0))
        assertEquals("0:00", formatDuration(-1))
        assertEquals("1:05", formatDuration(65_000))
        assertEquals("1:01:05", formatDuration(3_665_000))
    }

    @Test
    fun `totales en horas y minutos`() {
        assertEquals("1 min", formatTotal(0))
        assertEquals("1 min", formatTotal(59_000))
        assertEquals("1 min", formatTotal(60_000))
        assertEquals("32 min", formatTotal(32 * 60_000L))
        assertEquals("1 h", formatTotal((59 * 60 + 40) * 1_000L)) // 59:40 redondea a 60 min
        assertEquals("1 h", formatTotal(3_600_000))
        assertEquals("2 h", formatTotal(120 * 60_000L))
        assertEquals("19 h 34 min", formatTotal(1_174 * 60_000L))
    }

    @Test
    fun `se suma en segundos y se redondea una vez`() {
        val canciones = listOf(44_500L, 44_500L) // 1:29 en total; redondeadas por separado darían 2 min
        assertEquals("1 min", formatTotal(canciones.sum()))
    }
}
