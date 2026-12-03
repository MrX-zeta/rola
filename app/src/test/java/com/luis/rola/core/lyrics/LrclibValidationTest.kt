package com.luis.rola.core.lyrics

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

// Respuestas inventadas (INV-10).
class LrclibValidationTest {

    private val base = LrclibResult(7, "Inventada", "Nadie", null, 200.0, false, "[00:01.00]la la", "la la")

    @Test
    fun `una respuesta normal queda igual`() = assertEquals(base, base.validated())

    @Test
    fun `sincronizada sin tiempos pasa a texto plano`() {
        assertEquals(base.copy(synced = null, plain = "solo texto"), base.copy(synced = "solo texto", plain = null).validated())
    }

    @Test
    fun `demasiado grande o vacia se descarta y sin letra no es resultado`() {
        val enorme = "x".repeat(MAX_LETRA_BYTES + 1)
        assertNull(base.copy(synced = enorme, plain = " ").validated())
        assertEquals(base.copy(synced = null), base.copy(synced = enorme).validated())
    }

    @Test
    fun `instrumental sin letra es valido y duracion cero es desconocida`() {
        val inst = base.copy(instrumental = true, synced = null, plain = null, durationS = 0.0)
        assertEquals(inst.copy(durationS = null), inst.validated())
    }
}
