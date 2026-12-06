package com.luis.rola.feature.player

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.performTouchInput
import com.luis.rola.core.designsystem.LocalReduceMotion
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import com.luis.rola.core.data.Song
import com.luis.rola.core.designsystem.RolaTheme
import com.luis.rola.core.media.PlayerState
import com.luis.rola.core.media.Repeat
import org.junit.Rule
import org.junit.Test

/** Colores del tema, sin portada: las pruebas no dependen de Coil ni de Palette. */
@Composable
fun coloresDePrueba() = CoverColors(
    container = MaterialTheme.colorScheme.surfaceContainer,
    accent = RolaTheme.colors.accent,
    onAccent = RolaTheme.colors.onAccent,
    content = MaterialTheme.colorScheme.onSurface,
    contentVariant = MaterialTheme.colorScheme.onSurfaceVariant,
    track = MaterialTheme.colorScheme.outline,
    play = RolaTheme.colors.accent,
    onPlay = RolaTheme.colors.onAccent,
)

class NowPlayingTest {

    @get:Rule
    val compose = createComposeRule()

    private val cancion = Song(1, "Madrugada", "Ana Vela", null, 0)

    @Test
    fun muestraTituloTiemposYModos() {
        var estado by mutableStateOf(
            PlayerState(current = cancion, positionMs = 84_000, durationMs = 222_000, shuffle = true, repeat = Repeat.ONE),
        )
        compose.setContent {
            RolaTheme {
                val posicion = remember { mutableLongStateOf(84_000) }
                NowPlayingScreen(
                    estado, coloresDePrueba(), posicion,
                    onClose = {}, onToggle = {}, onPrevious = {}, onNext = {}, onSeek = {},
                    onShuffle = {}, onRepeat = {}, onOpenQueue = {}, onOpenTimer = {},
                )
            }
        }
        compose.onNodeWithText("Madrugada").assertIsDisplayed()
        compose.onNodeWithText("Ana Vela").assertIsDisplayed()
        compose.onNodeWithText("1:24").assertIsDisplayed()
        compose.onNodeWithText("3:42").assertIsDisplayed()
        compose.onNodeWithContentDescription("Aleatorio encendido").assertIsDisplayed()
        compose.onNodeWithContentDescription("Repetir una canción").assertIsDisplayed()

        estado = estado.copy(shuffle = false, repeat = Repeat.ALL)
        compose.onNodeWithContentDescription("Aleatorio apagado").assertIsDisplayed()
        compose.onNodeWithContentDescription("Repetir toda la cola").assertIsDisplayed()

        estado = estado.copy(repeat = Repeat.OFF)
        compose.onNodeWithContentDescription("Repetir apagado").assertIsDisplayed()
    }

    @Test
    fun muestraElOrigenRealYAnadirAUnaLista() {
        var estado by mutableStateOf(PlayerState(current = cancion))
        var anadir = 0
        compose.setContent {
            RolaTheme {
                NowPlayingScreen(
                    estado, coloresDePrueba(), remember { mutableLongStateOf(0) },
                    onClose = {}, onToggle = {}, onPrevious = {}, onNext = {}, onSeek = {},
                    onShuffle = {}, onRepeat = {}, onOpenQueue = {}, onOpenTimer = {},
                    onAddToPlaylist = { anadir++ },
                )
            }
        }
        compose.onNodeWithText("Biblioteca").assertIsDisplayed()
        estado = estado.copy(source = "Viaje")
        compose.onNodeWithText("Viaje").assertIsDisplayed()
        compose.onNodeWithContentDescription("Añadir a una lista").performClick()
        assertEquals(1, anadir)
        compose.onNodeWithContentDescription("Opciones", substring = true).assertDoesNotExist()
    }

    @Test
    fun laPortadaYElChipAbrenLaLetra() {
        var abiertas = 0
        compose.setContent {
            RolaTheme {
                NowPlayingScreen(
                    PlayerState(current = Song(1, "Madrugada", "Ana Vela", null, 222_000)), coloresDePrueba(), remember { mutableLongStateOf(0) },
                    onClose = {}, onToggle = {}, onPrevious = {}, onNext = {}, onSeek = {},
                    onShuffle = {}, onRepeat = {}, onOpenQueue = {}, onOpenTimer = {},
                    onOpenLyrics = { abiertas++ },
                )
            }
        }
        compose.onNodeWithText("Letra").performClick()
        val verLetra = SemanticsMatcher("toque «Ver letra»") { it.config.getOrNull(SemanticsActions.OnClick)?.label == "Ver letra" }
        compose.onNode(verLetra and !hasText("Letra")).performClick() // la portada
        assertEquals(2, abiertas)
    }

    private fun montar(reduce: Boolean, estado: () -> PlayerState) = compose.setContent {
        RolaTheme {
            CompositionLocalProvider(LocalReduceMotion provides reduce) {
                NowPlayingScreen(
                    estado(), coloresDePrueba(), remember { mutableLongStateOf(0) },
                    onClose = {}, onToggle = {}, onPrevious = {}, onNext = {}, onSeek = {},
                    onShuffle = {}, onRepeat = {}, onOpenQueue = {}, onOpenTimer = {},
                )
            }
        }
    }

    private fun ancho(tag: String) = compose.onNodeWithTag(tag, useUnmergedTree = true).getBoundsInRoot().let { (it.right - it.left).value }

    /** Anchos del ícono de reproducir (dentro del círculo que se hunde) durante los primeros cuadros con el dedo apoyado. */
    private fun anchosAlPulsar(reduce: Boolean): Pair<Float, List<Float>> {
        montar(reduce) { PlayerState(current = cancion) }
        val reposo = ancho("reproducir_icono")
        compose.onNodeWithContentDescription("Reproducir").performTouchInput { down(center) }
        return reposo to (1..10).map { compose.mainClock.advanceTimeBy(50); ancho("reproducir_icono") }
    }

    @Test
    fun reproducirSeHundeAlPulsar() {
        val (reposo, anchos) = anchosAlPulsar(reduce = false)
        assertTrue("reposo $reposo, luego $anchos", anchos.last() < reposo)
    }

    @Test
    fun conReducirMovimientoReproducirNoSeHunde() {
        val (reposo, anchos) = anchosAlPulsar(reduce = true)
        assertTrue("reposo $reposo, luego $anchos", anchos.all { it == reposo })
    }

    @Test
    fun conReducirMovimientoElUnoDeRepetirNoCrece() {
        var estado by mutableStateOf(PlayerState(current = cancion, repeat = Repeat.ALL))
        montar(reduce = true) { estado }
        compose.onNodeWithTag("repetir_uno", useUnmergedTree = true).assertDoesNotExist()
        compose.mainClock.autoAdvance = false
        estado = estado.copy(repeat = Repeat.ONE)
        val anchos = (1..6).map { compose.mainClock.advanceTimeBy(16); ancho("repetir_uno") }
        assertTrue("$anchos", anchos.all { it == anchos.last() })
    }

    @Test
    fun conReducirMovimientoLaCaratulaNoSeMueveAlCambiarDeCancion() {
        var estado by mutableStateOf(PlayerState(current = cancion))
        montar(reduce = true) { estado }
        val caratulas = { compose.onAllNodesWithTag("caratula", useUnmergedTree = true).fetchSemanticsNodes().map { it.boundsInRoot } }
        val antes = caratulas().single()
        compose.mainClock.autoAdvance = false
        estado = estado.copy(current = Song(2, "Neón", "Ana Vela", null, 0))
        repeat(8) {
            compose.mainClock.advanceTimeBy(16)
            caratulas().forEach { assertEquals(antes, it) } // fundido corto: ni desplazamiento ni escala
        }
    }
}
