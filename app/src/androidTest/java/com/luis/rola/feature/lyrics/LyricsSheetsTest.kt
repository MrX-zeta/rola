package com.luis.rola.feature.lyrics

import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.luis.rola.core.data.Song
import com.luis.rola.core.designsystem.RolaTheme
import com.luis.rola.core.lyrics.FUENTE_LRCLIB
import com.luis.rola.core.lyrics.LrcLine
import com.luis.rola.core.lyrics.LrclibResult
import com.luis.rola.core.lyrics.Lyrics
import com.luis.rola.core.lyrics.SavedLyrics
import com.luis.rola.core.media.PlayerState
import com.luis.rola.feature.player.coloresDePrueba
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class LyricsSheetsTest {

    @get:Rule
    val compose = createComposeRule()

    private val posicion = mutableLongStateOf(0)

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
                    PlayerState(current = cancion, durationMs = 200_000), coloresDePrueba(), posicion,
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

    // Letras y versiones inventadas.
    private fun version(id: Long, dur: Double) = LrclibResult(id, "Madrugada", "Ana Vela", null, dur, false, "[00:01.00]la la", "la la")

    @Test
    fun cambiarLetraListaLasVersionesYUsaLaElegida() {
        var usada: LrclibResult? = null
        val a = version(1, 200.0)
        val b = version(2, 214.0)
        compose.setContent {
            RolaTheme { ChangeLyricsSheet(ChangeUi.Ready(listOf(a, b), currentId = 1), 200_000, { usada = it }, {}) }
        }
        compose.onNodeWithText("Cambiar letra").assertIsDisplayed()
        compose.onNodeWithText("La canción dura 3:20.", substring = true).assertIsDisplayed()
        compose.onNodeWithText("Igual").assertIsDisplayed() // solo la de 3:20
        compose.onNodeWithText("+14 s").assertDoesNotExist() // sin segundos sueltos (DEC-39)
        compose.onNodeWithText("3:34").performClick()
        compose.onNodeWithText("Usar esta letra").performClick()
        assertEquals(2L, usada?.id)
    }

    @Test
    fun cambiarLetraSinDuracionNoDiceCeroNiIgual() {
        compose.setContent { RolaTheme { ChangeLyricsSheet(ChangeUi.Ready(listOf(version(1, 2.0)), null), 0, {}, {}) } }
        compose.onNodeWithText("Elige la versión que mejor coincide.").assertIsDisplayed()
        compose.onNodeWithText("0:00", substring = true).assertDoesNotExist()
        compose.onNodeWithText("Igual").assertDoesNotExist()
    }

    @Test
    fun cambiarLetraCargaConEsqueletoYNoCambiaDeAlto() {
        var ui by mutableStateOf<ChangeUi>(ChangeUi.Loading)
        compose.setContent { RolaTheme { ChangeLyricsSheet(ui, 200_000, {}, {}) } }
        val alto = { compose.onNodeWithTag("hoja_cambiar_letra").getBoundsInRoot().let { it.bottom - it.top } }
        compose.onNodeWithTag("esqueleto_versiones").assertIsDisplayed()
        compose.onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate)).assertDoesNotExist()
        compose.onNodeWithText("Usar esta letra").assertIsDisplayed().assertIsNotEnabled()
        val cargando = alto()
        for (n in listOf(1, 12, 0)) {
            ui = ChangeUi.Ready(List(n) { version(it + 1L, 200.0 + 10 * it) }, null)
            compose.onNodeWithTag("esqueleto_versiones").assertDoesNotExist()
            compose.onNodeWithText("Usar esta letra").assertIsDisplayed()
            assertEquals("con $n versiones", cargando, alto())
        }
    }

    @Test
    fun cambiarLetraSinVersionesLoDice() {
        compose.setContent { RolaTheme { ChangeLyricsSheet(ChangeUi.Ready(emptyList(), null), 200_000, {}, {}) } }
        compose.onNodeWithText("No hay otras versiones de esta letra.").assertIsDisplayed()
    }

    @Test
    fun desfaseYCambiarSoloConTiemposYDuracionDistinta() {
        val cancion = Song(1, "Madrugada", "Ana Vela", null, 200_000)
        val letra = SavedLyrics(Lyrics(listOf(LrcLine(1_000, "uno"), LrcLine(5_000, "dos")), true), FUENTE_LRCLIB, 10_000, 215.0, 7)
        var pasos = ""
        var cambio = false
        compose.setContent {
            RolaTheme {
                LyricsScreen(
                    PlayerState(current = cancion, durationMs = 200_000), coloresDePrueba(), posicion,
                    LyricsUiState.Showing(1, letra), onClose = {}, onToggle = {}, onSeek = {},
                    onChange = { cambio = true }, onOffset = { pasos += if (it < 0) "-" else "+" }, lrclibEnabled = true,
                )
            }
        }
        compose.onNodeWithText("+10.0 s").assertIsDisplayed()
        compose.onNodeWithContentDescription("Adelantar medio segundo").assertIsNotEnabled() // tope ±10 s
        compose.onNodeWithContentDescription("Atrasar medio segundo").performClick()
        compose.onNodeWithTag("cambiar_letra").performClick()
        assertEquals("-", pasos)
        assertEquals(true, cambio)
    }

    @Test
    fun cambiarLetraAunqueLaDuracionCoincidaPeroNoConLetraDelTelefono() {
        val cancion = Song(1, "Madrugada", "Ana Vela", null, 200_000)
        val deLrclib = SavedLyrics(Lyrics(listOf(LrcLine(1_000, "uno")), true), FUENTE_LRCLIB, 0, 200.5, 7)
        var letra by mutableStateOf(deLrclib)
        compose.setContent {
            RolaTheme {
                LyricsScreen(
                    PlayerState(current = cancion, durationMs = 200_000), coloresDePrueba(), posicion,
                    LyricsUiState.Showing(1, letra), onClose = {}, onToggle = {}, onSeek = {}, lrclibEnabled = true,
                )
            }
        }
        compose.onNodeWithTag("cambiar_letra").assertIsDisplayed() // la duración ya no cuenta
        compose.onNodeWithTag("desfase").assertIsDisplayed()
        letra = deLrclib.copy(source = "local", durationS = null, lrclibId = null)
        compose.onNodeWithTag("cambiar_letra").assertDoesNotExist()
    }

    @Test
    fun cambiarLetraSoloConLrclibEncendido() {
        val cancion = Song(1, "Madrugada", "Ana Vela", null, 200_000)
        val letra = SavedLyrics(Lyrics(listOf(LrcLine(1_000, "uno")), true), FUENTE_LRCLIB, 0, 215.0, 7)
        var encendido by mutableStateOf(false)
        compose.setContent {
            RolaTheme {
                LyricsScreen(
                    PlayerState(current = cancion, durationMs = 200_000), coloresDePrueba(), posicion,
                    LyricsUiState.Showing(1, letra), onClose = {}, onToggle = {}, onSeek = {}, lrclibEnabled = encendido,
                )
            }
        }
        compose.onNodeWithTag("cambiar_letra").assertDoesNotExist() // ni atenuado (DEC-11)
        compose.onNodeWithText("uno").assertIsDisplayed() // la letra guardada sigue
        encendido = true // se enciende con la pantalla abierta
        compose.onNodeWithTag("cambiar_letra").assertIsDisplayed()
    }
}
