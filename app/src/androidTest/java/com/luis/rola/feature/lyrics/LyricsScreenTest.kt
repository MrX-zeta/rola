package com.luis.rola.feature.lyrics

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.luis.rola.core.data.Song
import com.luis.rola.core.designsystem.RolaTheme
import com.luis.rola.core.lyrics.FUENTE_LOCAL
import com.luis.rola.core.lyrics.FUENTE_LRCLIB
import com.luis.rola.core.lyrics.SavedLyrics
import com.luis.rola.core.lyrics.parseLrc
import com.luis.rola.core.media.PlayerState
import com.luis.rola.feature.player.coloresDePrueba
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.unit.dp
import com.luis.rola.feature.player.cerrarDeslizando
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

// Letras inventadas.
class LyricsScreenTest {

    @get:Rule
    val compose = createComposeRule()

    private val posicion60 = mutableLongStateOf(60_000)
    private val cancion = Song(1, "Madrugada", "Ana Vela", null, 200_000)
    private val estado = PlayerState(current = cancion, durationMs = 200_000)

    @Test
    fun resaltaLaLineaSegunLaPosicionYTocarlaNoMueveLaCancion() {
        val posicion = mutableLongStateOf(1_500)
        var buscada: Long? = null
        val letra = SavedLyrics(parseLrc("[00:01.00]primera inventada\n[00:03.00]segunda inventada\n[00:05.00]tercera inventada"), FUENTE_LRCLIB, 0, null)
        compose.setContent {
            RolaTheme {
                LyricsScreen(estado, coloresDePrueba(), posicion, LyricsUiState.Showing(1, letra), onClose = {}, onToggle = {}, onSeek = { buscada = it })
            }
        }
        compose.onNodeWithTag("lineaActiva").assertTextEquals("primera inventada")
        posicion.longValue = 3_200
        compose.onNodeWithTag("lineaActiva").assertTextEquals("segunda inventada")
        compose.onNodeWithText("tercera inventada").performClick()
        assertEquals(null, buscada)
        compose.onNodeWithText("LRCLIB").assertIsDisplayed()
        compose.onNodeWithText("Sincronizada").assertIsDisplayed()
    }

    @Test
    fun sinTiemposEsTextoSinResaltar() {
        val letra = SavedLyrics(parseLrc("verso sin tiempo\notro verso"), FUENTE_LOCAL, 0, null)
        compose.setContent {
            RolaTheme {
                LyricsScreen(estado, coloresDePrueba(), posicion60, LyricsUiState.Showing(1, letra), onClose = {}, onToggle = {}, onSeek = {})
            }
        }
        compose.onNodeWithText("verso sin tiempo").assertIsDisplayed()
        compose.onAllNodesWithTag("lineaActiva").assertCountEquals(0)
        compose.onNodeWithText("Teléfono").assertIsDisplayed()
        compose.onNodeWithText("Solo texto").assertIsDisplayed()
    }

    @Test
    fun buscandoMuestraElEsqueletoYLeyendoNada() {
        var ui by mutableStateOf<LyricsUiState>(LyricsUiState.Searching(1))
        compose.setContent {
            RolaTheme { LyricsScreen(estado, coloresDePrueba(), posicion60, ui, onClose = {}, onToggle = {}, onSeek = {}) }
        }
        compose.onNodeWithTag("esqueleto_letra").assertIsDisplayed().assertContentDescriptionEquals("Buscando la letra")
        compose.onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate)).assertDoesNotExist()
        ui = LyricsUiState.Loading(1) // lectura rápida de la base: sin parpadeo
        compose.onNodeWithTag("esqueleto_letra").assertDoesNotExist()
    }

    @Test
    fun seCierraDeslizandoSoloConLaLetraArriba() {
        var cerrada = false
        val letra = SavedLyrics(parseLrc((1..80).joinToString("\n") { "verso $it" }), FUENTE_LOCAL, 0, null)
        compose.setContent {
            RolaTheme {
                LyricsScreen(
                    estado, coloresDePrueba(), posicion60, LyricsUiState.Showing(1, letra), onClose = {}, onToggle = {}, onSeek = {},
                    modifier = Modifier.cerrarDeslizando { cerrada = true },
                )
            }
        }
        val deslizar = { y: Float, dy: Float -> compose.onRoot().performTouchInput { swipe(Offset(centerX, y.dp.toPx()), Offset(centerX, (y + dy).dp.toPx()), 300) } }
        deslizar(400f, -300f) // baja la letra
        compose.waitForIdle()
        deslizar(200f, 250f) // el scroll de la letra no cierra (DEC-35)
        compose.waitForIdle()
        assertFalse(cerrada)
        deslizar(60f, 200f) // desde la barra superior, siempre
        compose.waitForIdle()
        assertTrue(cerrada)
    }
}
