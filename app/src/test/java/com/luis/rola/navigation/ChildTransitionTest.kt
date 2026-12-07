package com.luis.rola.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import com.luis.rola.core.designsystem.RolaMotion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class ChildTransitionTest {

    @Test
    fun conReducirMovimientoSoloHayFundidoCorto() {
        assertEquals(fadeIn(tween(RolaMotion.REDUCIDA)), entradaHija(reduce = true, px = 63))
        assertEquals(fadeOut(tween(RolaMotion.REDUCIDA)), salidaHija(reduce = true, px = 63))
    }

    @Test
    fun sinReducirMovimientoTambienDesliza() {
        assertNotEquals(fadeIn(tween(RolaMotion.HIJA_ENTRA, easing = RolaMotion.EaseOut)), entradaHija(reduce = false, px = 63))
        assertNotEquals(fadeOut(tween(RolaMotion.HIJA_SALE, easing = RolaMotion.EaseOut)), salidaHija(reduce = false, px = 63))
    }
}
