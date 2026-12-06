package com.luis.rola.feature.library

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CascadaTest {

    @Test
    fun duraQuinientosOchentaEnTotal() {
        assertEquals(580, CASCADA_MS) // 7 × 40 + 300 (DEC-28 pulido_2026_12)
    }

    @Test
    fun laPrimeraFilaTardaTrescientos() {
        assertEquals(0f, progresoCascada(0, 0f), 0f)
        assertTrue(progresoCascada(0, 150f) in 0.5f..0.99f) // EaseOut: pasada la mitad a medio camino
        assertEquals(1f, progresoCascada(0, 300f), 0f)
    }

    @Test
    fun cadaFilaEsperaSuEscalon() {
        assertEquals(0f, progresoCascada(7, 280f), 0f) // la octava empieza a los 7 × 40 ms
        assertTrue(progresoCascada(7, 300f) > 0f)
        assertEquals(1f, progresoCascada(7, 580f), 0f)
    }

    @Test
    fun fueraDeLasOchoYaEstan() {
        assertEquals(1f, progresoCascada(8, 0f), 0f)
        assertEquals(1f, progresoCascada(-1, 0f), 0f)
    }
}
