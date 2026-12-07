package com.luis.rola.feature.onboarding

import com.luis.rola.core.designsystem.RolaMotion
import org.junit.Assert.assertEquals
import org.junit.Test

class OnboardingAnimacionTest {

    @Test
    fun laLineaAvanzaYTrasLaUltimaVuelveALaDelDiseno() {
        assertEquals(2, siguienteLinea(1, 8))
        assertEquals(7, siguienteLinea(6, 8))
        assertEquals(LINEA_DISENO, siguienteLinea(7, 8))
    }

    @Test
    fun elCronometroMuestraMinutosYSegundosConDosCifras() {
        assertEquals("1:24", textoCrono(84))
        assertEquals("1:59", textoCrono(119))
        assertEquals("2:00", textoCrono(120))
        assertEquals("0:05", textoCrono(5))
    }

    @Test
    fun laOpacidadSigueAFigma() {
        assertEquals(1f, opacidadLinea(0))
        assertEquals(1f, opacidadLinea(1))
        assertEquals(RolaMotion.LETRA_ANTERIOR, opacidadLinea(-1))
        assertEquals(RolaMotion.LETRA_LEJANA, opacidadLinea(-2))
        assertEquals(RolaMotion.LETRA_LEJANA, opacidadLinea(2))
        assertEquals(RolaMotion.LETRA_LEJANA, opacidadLinea(3))
    }

    @Test
    fun elAbanicoVaDeApiladoAFigma() {
        assertEquals(PoseAbanico(0f, 1f, RolaMotion.ABANICO_FRENTE_DESDE), poseAbanico(0f))
        assertEquals(PoseAbanico(RolaMotion.ABANICO_GIRO, 0f, 1f), poseAbanico(1f))
        val rebote = poseAbanico(1.1f) // el resorte se pasa un poco: gira y se abre de más
        assertEquals(RolaMotion.ABANICO_GIRO * 1.1f, rebote.giro, 1e-4f)
        assertEquals(-0.1f, rebote.haciaElCentro, 1e-4f)
    }
}
