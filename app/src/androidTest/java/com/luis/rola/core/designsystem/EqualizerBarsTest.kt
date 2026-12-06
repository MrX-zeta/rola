package com.luis.rola.core.designsystem

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import com.luis.rola.core.data.Song
import com.luis.rola.feature.library.MenuPlace
import com.luis.rola.feature.library.SongItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class EqualizerBarsTest {

    @get:Rule
    val compose = createComposeRule()

    private val canciones = (1L..4L).map { Song(it, "Canción $it", "Ana Vela", null, 0) }

    private fun montar(actual: Long?, suena: Boolean, reduce: Boolean) = compose.setContent {
        RolaTheme {
            CompositionLocalProvider(LocalReduceMotion provides reduce, LocalPlaying provides suena) {
                Column {
                    canciones.forEach { s -> SongItem(s, s.id == actual, MenuPlace.Library, favorite = false, onAction = {}) {} }
                }
            }
        }
    }

    /** Pixeles de las barras tras [ms] milisegundos. */
    private fun dibujo(ms: Long): IntArray {
        compose.mainClock.advanceTimeBy(ms)
        val b = compose.onNodeWithTag(TAG_SONANDO, useUnmergedTree = true).captureToImage().asAndroidBitmap()
        return IntArray(b.width * b.height).also { b.getPixels(it, 0, b.width, 0, 0, b.width, b.height) }
    }

    @Test
    fun soloLaFilaActualLlevaBarras() {
        montar(actual = 2, suena = true, reduce = false)
        assertEquals(1, compose.onAllNodesWithTag(TAG_SONANDO, useUnmergedTree = true).fetchSemanticsNodes().size)
    }

    @Test
    fun sinCancionActualNoHayBarras() {
        montar(actual = 99, suena = true, reduce = false)
        assertTrue(compose.onAllNodesWithTag(TAG_SONANDO, useUnmergedTree = true).fetchSemanticsNodes().isEmpty())
    }

    // Que se muevan mientras suena se revisa a mano: las pruebas de Compose pausan las animaciones infinitas.

    @Test
    fun enPausaQuedanQuietas() {
        montar(actual = 1, suena = false, reduce = false)
        compose.mainClock.autoAdvance = false
        assertTrue(dibujo(0).contentEquals(dibujo(250)))
    }

    @Test
    fun conReducirMovimientoQuedanQuietas() {
        montar(actual = 1, suena = true, reduce = true)
        compose.mainClock.autoAdvance = false
        assertTrue(dibujo(0).contentEquals(dibujo(250)))
    }
}
