package com.luis.rola.feature.lyrics

import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.luis.rola.core.data.Song
import com.luis.rola.core.designsystem.RolaTheme
import com.luis.rola.core.media.PlayerState
import com.luis.rola.feature.player.coloresDePrueba
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class LyricsSheetsTest {

    @get:Rule
    val compose = createComposeRule()

    @Test
    fun hojaConLasDosOpcionesYApagadoSiLrclibNoEstaEncendido() {
        var toques = ""
        compose.setContent {
            RolaTheme {
                LyricsOptionsSheet(lrclibEnabled = false, onPhone = { toques += "t" }, onInternet = { toques += "i" }, onDismiss = {})
            }
        }
        compose.onNodeWithText("Buscar letra").assertIsDisplayed()
        compose.onNodeWithText("En el teléfono").assertIsDisplayed()
        compose.onNodeWithText("Apagado").assertIsDisplayed()
        compose.onNodeWithText("En internet").performClick()
        compose.onNodeWithText("En el teléfono").performClick()
        assertEquals("it", toques)
    }

    @Test
    fun sinApagadoCuandoLrclibEstaEncendido() {
        compose.setContent { RolaTheme { LyricsOptionsSheet(true, {}, {}, {}) } }
        compose.onNodeWithText("Apagado").assertDoesNotExist()
    }

    @Test
    fun sinLetraTieneLosDosBotones() {
        var toques = ""
        val cancion = Song(1, "Madrugada", "Ana Vela", null, 200_000)
        compose.setContent {
            RolaTheme {
                LyricsScreen(
                    PlayerState(current = cancion, durationMs = 200_000), coloresDePrueba(), mutableLongStateOf(0),
                    LyricsUiState.NotFound(1), onClose = {}, onToggle = {}, onSeek = {},
                    onPickFolder = { toques += "c" }, onSearchOnline = { toques += "i" },
                )
            }
        }
        compose.onNodeWithText("No encontramos la letra").assertIsDisplayed()
        compose.onNodeWithText("Elegir carpeta").performClick()
        compose.onNodeWithText("Buscar en internet").performClick()
        assertEquals("ci", toques)
    }
}
