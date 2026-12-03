package com.luis.rola.feature.lyrics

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
import org.junit.Assert.assertEquals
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
}
