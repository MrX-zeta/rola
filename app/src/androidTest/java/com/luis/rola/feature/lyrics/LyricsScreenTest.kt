package com.luis.rola.feature.lyrics

import androidx.compose.foundation.layout.width
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithContentDescription
import com.luis.rola.core.lyrics.Lyrics
import com.luis.rola.core.media.Repeat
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
    fun laFilaDeControlesLlamaACadaAccionYRepetirRecorreSusModos() {
        var s by mutableStateOf(estado.copy(hasNext = true))
        var toques = ""
        compose.setContent {
            RolaTheme {
                LyricsScreen(
                    s, coloresDePrueba(), posicion60, LyricsUiState.Loading(1), onClose = {}, onToggle = { toques += "p" }, onSeek = {},
                    onShuffle = { toques += "m"; s = s.copy(shuffle = !s.shuffle) }, onPrevious = { toques += "a" }, onNext = { toques += "s" },
                    onRepeat = { toques += "r"; s = s.copy(repeat = Repeat.entries[(s.repeat.ordinal + 1) % 3]) },
                )
            }
        }
        for (d in listOf("Aleatorio apagado", "Anterior", "Reproducir", "Siguiente", "Repetir apagado", "Repetir toda la cola", "Repetir una canción")) {
            compose.onNodeWithContentDescription(d).performClick()
        }
        assertEquals("mapsrrr", toques)
        compose.onNodeWithContentDescription("Aleatorio encendido").assertIsDisplayed()
        compose.onNodeWithContentDescription("Repetir apagado").assertIsDisplayed()
        s = s.copy(hasNext = false) // última de la cola, como en Reproduciendo
        compose.onNodeWithContentDescription("Siguiente").assertIsNotEnabled()
    }

    @Test
    fun losControlesEstanEnTodosLosEstadosYCabenEnLaColumnaHorizontal() {
        val instrumental = SavedLyrics(Lyrics(emptyList(), false), FUENTE_LRCLIB, 0, null)
        var ui by mutableStateOf<LyricsUiState>(LyricsUiState.Searching(1))
        compose.setContent {
            RolaTheme {
                LyricsScreen(estado, coloresDePrueba(), posicion60, ui, onClose = {}, onToggle = {}, onSeek = {}, modifier = Modifier.width(360.dp))
            }
        }
        val botones = listOf("Aleatorio apagado", "Anterior", "Reproducir", "Siguiente", "Repetir apagado")
        for (e in listOf(LyricsUiState.Searching(1), LyricsUiState.NotFound(1), LyricsUiState.Showing(1, instrumental))) {
            ui = e
            val b = botones.map { compose.onNodeWithContentDescription(it).assertIsDisplayed().fetchSemanticsNode().touchBoundsInRoot }
            val minimo = with(compose.density) { 48.dp.toPx() } - 1 // INV-06, con un pixel de redondeo
            b.forEach { assertTrue("$it", it.width >= minimo && it.height >= minimo) }
            b.zipWithNext { x, y -> assertTrue("$x $y", x.right <= y.left) } // en orden y sin encimarse
        }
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
