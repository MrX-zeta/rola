package com.luis.rola.feature.settings

import android.os.SystemClock
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.onNodeWithTag
import kotlinx.coroutines.flow.first
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.luis.rola.BuildConfig
import com.luis.rola.core.data.ThemeMode
import com.luis.rola.core.designsystem.RolaTheme
import com.luis.rola.core.media.SleepTimerOption
import com.luis.rola.feature.library.PreferenciasEnMemoria
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class SettingsScreenTest {

    @get:Rule
    val compose = createComposeRule()

    private val prefs = PreferenciasEnMemoria()
    private val toques = mutableListOf<String>()

    private fun montar(
        lastScanAt: Long? = null,
        scanning: Boolean = false,
        timer: SleepTimerOption = SleepTimerOption.OFF,
        endsAt: Long? = null,
        resaltar: Boolean = false,
        carpeta: String? = null,
        conWidget: Boolean = false,
    ) = compose.setContent {
        val tema by prefs.theme.collectAsState()
        val lrclib by prefs.lrclibEnabled.collectAsState(false)
        RolaTheme {
            SettingsScreen(
                theme = tema,
                lastScanAt = lastScanAt,
                scanning = scanning,
                timer = timer,
                timerEndsAtMs = endsAt,
                onBack = { toques += "atras" },
                onTheme = { runBlocking { prefs.setTheme(it) } },
                onScan = { toques += "escanear" },
                onTimer = { toques += "temporizador $it" },
                onOpenDoc = { toques += it.name },
                lrclibEnabled = lrclib,
                onLrclib = { runBlocking { prefs.setLrclibEnabled(it) } },
                highlightLrclib = resaltar,
                lyricsFolder = carpeta,
                onLyricsFolder = { toques += "carpeta" },
                onClearHistory = { toques += "historial" },
                savedLyrics = 34,
                savedLyricsKb = 156,
                onSavedLyrics = { toques += "guardadas" },
                hasWidget = conWidget,
                onAddWidget = { toques += "widget" },
            )
        }
    }

    @Test
    fun soloLasFilasQueYaExisten() {
        montar()
        listOf("Temporizador de apagado", "Escanear medios", "Carpeta de letras", "Buscar letras en internet", "Letras descargadas", "Tema", "Agregar widget", "Términos y condiciones", "Aviso de privacidad", "Licencias", "Versión")
            .forEach { compose.onNodeWithText(it).assertExists() }
        listOf("Otros avisos")
            .forEach { compose.onNodeWithText(it).assertDoesNotExist() }
        compose.onNodeWithText("Rola ${BuildConfig.VERSION_NAME}").assertExists()
    }

    @Test
    fun elTemaEmpiezaOscuroYElegirClaroSeGuarda() {
        montar()
        compose.onNodeWithText("Oscuro").assertExists()
        compose.onNodeWithText("Tema").performScrollTo().performClick()
        compose.onNodeWithText("Claro").performClick()
        compose.waitForIdle()
        assertEquals(ThemeMode.LIGHT, prefs.theme.value)
        compose.onNodeWithText("Claro").assertExists() // la fila ya dice el valor nuevo
        compose.onNodeWithText("Oscuro").assertDoesNotExist()
    }

    @Test
    fun sinEscaneo() {
        montar(lastScanAt = null)
        compose.onNodeWithText("Aún no has escaneado").assertExists()
    }

    @Test
    fun ultimoEscaneoHaceDosDias() {
        montar(lastScanAt = System.currentTimeMillis() - 2 * 24 * 3_600_000L - 60_000)
        compose.onNodeWithText("Último escaneo: hace 2 días").assertExists()
    }

    @Test
    fun escaneandoNoAceptaOtroToque() {
        montar(scanning = true)
        compose.onNodeWithText("Escanear medios").performScrollTo().performClick()
        assertTrue(toques.isEmpty())
    }

    @Test
    fun escanearLlamaUnaVez() {
        montar()
        compose.onNodeWithText("Escanear medios").performScrollTo().performClick()
        assertEquals(listOf("escanear"), toques)
    }

    @Test
    fun temporizadorApagado() {
        montar(timer = SleepTimerOption.OFF)
        compose.onNodeWithText("Apagado").assertExists()
    }

    @Test
    fun temporizadorAlTerminarLaCancion() {
        montar(timer = SleepTimerOption.END_OF_SONG)
        compose.onNodeWithText("Al terminar la canción").assertExists()
        compose.onNodeWithText("Apagado").assertDoesNotExist()
    }

    @Test
    fun temporizadorConTiempoYAbreLaHoja() {
        montar(timer = SleepTimerOption.M15, endsAt = SystemClock.elapsedRealtime() + 15 * 60_000L)
        compose.onNodeWithText("Apagado").assertDoesNotExist()
        compose.onNodeWithText("Temporizador de apagado").performClick()
        compose.onNodeWithText("Iniciar temporizador").assertIsDisplayed()
        compose.onNodeWithText("Iniciar temporizador").performClick()
        assertEquals(listOf("temporizador M15"), toques)
    }

    @Test
    fun losDocumentosSeAbren() {
        montar()
        compose.onNodeWithText("Términos y condiciones").performScrollTo().performClick()
        compose.onNodeWithText("Aviso de privacidad").performScrollTo().performClick()
        compose.onNodeWithText("Licencias").performScrollTo().performClick()
        assertEquals(listOf("TERMS", "PRIVACY", "LICENSES"), toques)
    }

    @Test
    fun buscarLetrasEnInternetNaceApagadoYElInterruptorLoCambia() {
        montar()
        compose.onNodeWithText("LETRAS").assertIsDisplayed()
        compose.onNodeWithText("Usa LRCLIB. Es la única conexión de Rola.").assertIsDisplayed()
        compose.onNodeWithTag("lrclib").assertIsOff()
        compose.onNodeWithTag("lrclib").performClick()
        compose.onNodeWithTag("lrclib").assertIsOn()
        assertTrue(runBlocking { prefs.lrclibEnabled.first() })
    }

    @Test
    fun resaltadaSeDesplazaALaVistaYSigueSiendoUnInterruptor() {
        montar(resaltar = true)
        // El desplazamiento es animado: se espera a que la fila llegue en lugar de mirar en el primer cuadro.
        compose.waitUntil(5_000) { runCatching { compose.onNodeWithTag("lrclib").assertIsDisplayed() }.isSuccess }
        compose.onNodeWithTag("lrclib").assertIsOff()
    }

    @Test
    fun carpetaYLetrasDescargadas() {
        montar(carpeta = "Letras")
        compose.onNodeWithText("Letras", substring = false).assertExists()
        compose.onNodeWithText("34 letras · 156 KB").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Carpeta de letras").performClick()
        compose.onNodeWithText("Letras descargadas").performClick()
        assertEquals(listOf("carpeta", "guardadas"), toques)
    }

    @Test
    fun borrarHistorialSeVeConSuTextoYLlamaASuAccion() {
        montar()
        compose.onNodeWithText("Quita «Escuchado hace poco» y los conteos").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Borrar historial").performClick()
        assertEquals(listOf("historial"), toques)
    }

    @Test
    fun sinCarpetaLoDice() {
        montar()
        compose.onNodeWithText("Sin carpeta").assertIsDisplayed()
    }

    @Test
    fun agregarWidgetDiceSiYaEstaYAvisaAlTocar() {
        montar()
        compose.onNodeWithText("Ponlo en tu pantalla de inicio").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Agregar widget").performClick()
        assertEquals(listOf("widget"), toques)
    }

    @Test
    fun conWidgetDiceYaEstaEnTuInicio() {
        montar(conWidget = true)
        compose.onNodeWithText("Ya está en tu inicio").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Ponlo en tu pantalla de inicio").assertDoesNotExist()
    }

    @Test
    fun laHojaDePasosMuestraLosTresYSeCierra() {
        var cerrada = false
        compose.setContent { RolaTheme { WidgetStepsSheet { cerrada = true } } }
        listOf("Mantén pulsado un espacio libre de tu pantalla de inicio.", "Toca Widgets.", "Busca Rola y arrastra el widget.")
            .forEach { compose.onNodeWithText(it).assertIsDisplayed() }
        compose.onNodeWithText("Entendido").performClick()
        assertTrue(cerrada)
    }
}
