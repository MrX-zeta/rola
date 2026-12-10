package com.luis.rola.navigation

import android.Manifest
import android.content.ContentUris
import android.os.Build
import android.os.SystemClock
import android.provider.MediaStore.Audio.Media
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import com.luis.rola.MainActivity
import com.luis.rola.RolaApp
import com.luis.rola.core.data.Song
import com.luis.rola.core.lyrics.LrclibResult
import com.luis.rola.core.media.PlayerState
import com.luis.rola.core.media.insertarWav
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/** Girar recrea la actividad (DEC-38): lo que el usuario tenía abierto sigue ahí y la música no se reinicia. */
class RotacionTest {

    @get:Rule
    val compose = createEmptyComposeRule()

    private val instr = InstrumentationRegistry.getInstrumentation()
    private val app = instr.targetContext.applicationContext as RolaApp
    private val container = app.container
    private var ids = emptyList<Long>()
    private val marca = SystemClock.elapsedRealtime() // títulos únicos: el MediaStore no les agrega « (1)»

    private fun titulo(n: Int) = "Giro $marca $n"

    private fun pestana(texto: String) =
        compose.onNode(hasText(texto) and SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab))

    private fun espera(que: String, condicion: () -> Boolean) {
        val fin = SystemClock.elapsedRealtime() + 10_000
        while (!condicion()) {
            assertTrue("Se esperaba: $que", SystemClock.elapsedRealtime() < fin)
            SystemClock.sleep(50)
        }
    }

    private fun aparece(matcher: SemanticsMatcher) =
        compose.waitUntil(10_000) { compose.onAllNodes(matcher, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() }

    /** La app real, ya dibujada (el splash espera a DataStore). */
    private fun conApp(bloque: (ActivityScenario<MainActivity>) -> Unit) =
        ActivityScenario.launch(MainActivity::class.java).use { aparece(hasTestTag("mini")); bloque(it) }

    /** Dónde va la canción ahora: lo publicado más lo que avanzó desde entonces. */
    private fun ahora(s: PlayerState) = s.positionMs + if (s.isPlaying) SystemClock.elapsedRealtime() - s.positionAtMs else 0

    @Before
    fun preparar() = runBlocking {
        val permiso = if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_AUDIO else Manifest.permission.READ_EXTERNAL_STORAGE
        instr.uiAutomation.grantRuntimePermission(app.packageName, permiso)
        container.preferences.completeOnboarding()
        ids = List(3) { app.contentResolver.insertarWav(titulo(it + 1), segundos = 60) }
        val canciones = withTimeout(10_000) { container.songs.first { l -> l.map(Song::id).containsAll(ids) } }.associateBy { it.id }
        instr.runOnMainSync { container.player.play(ids.map(canciones::getValue), 0, "Giro") }
        espera("que suene") { container.player.state.value.isPlaying }
        // En pausa: sonando, las barras animadas nunca dejan a Compose en reposo y las pruebas de interfaz no avanzan.
        instr.runOnMainSync { container.player.togglePlayPause() }
        espera("la pausa") { !container.player.state.value.isPlaying }
    }

    @After
    fun limpiar() {
        val p = container.player
        ids.forEach { instr.runOnMainSync { p.removeSong(it) } }
        espera("la cola vacía") { p.state.value.current == null }
        ids.forEach { app.contentResolver.delete(ContentUris.withAppendedId(Media.EXTERNAL_CONTENT_URI, it), null, null) }
    }

    @Test
    fun laMusicaSigueSinReiniciarse() {
        // Sin Compose de por medio: sonando, la interfaz nunca queda en reposo; basta con el reproductor.
        ActivityScenario.launch(MainActivity::class.java).use { actividad ->
            instr.runOnMainSync { container.player.togglePlayPause() }
            espera("que suene") { container.player.state.value.isPlaying }
            SystemClock.sleep(1_500)
            val antes = ahora(container.player.state.value)
            val cancion = container.player.state.value.current?.id
            actividad.recreate()
            SystemClock.sleep(1_500)
            val despues = container.player.state.value
            assertEquals(cancion, despues.current?.id)
            assertTrue("sigue sonando", despues.isPlaying)
            // Reiniciada volvería cerca de 0; siguió si va al menos un segundo más adelante.
            assertTrue("la posición siguió: $antes → ${ahora(despues)}", ahora(despues) >= antes + 1_000)
            instr.runOnMainSync { container.player.togglePlayPause() }
        }
    }

    @Test
    fun laPestanaDeUnaHijaDeBibliotecaSigueYTocarlaVuelveALaRaiz() {
        conApp { actividad ->
            pestana("Biblioteca").performClick()
            compose.onNodeWithText("Listas").performClick()
            compose.onNodeWithTag("fila_favoritas").performClick()
            compose.onNodeWithContentDescription("Volver").assertIsDisplayed()
            actividad.recreate()
            compose.onNodeWithContentDescription("Volver").assertIsDisplayed()
            pestana("Biblioteca").assertIsSelected()
            pestana("Biblioteca").performClick() // la activa vuelve a su raíz
            compose.onNodeWithText("Canciones").assertIsDisplayed()
            compose.onNodeWithContentDescription("Volver").assertDoesNotExist()
        }
    }

    @Test
    fun elTextoDeBuscarElMenuYLaHojaDeListasSiguen() {
        conApp { actividad ->
            pestana("Buscar").performClick()
            compose.onNode(hasSetTextAction()).performTextInput("Giro $marca 2")
            aparece(hasText(titulo(2)))
            actividad.recreate()
            compose.onNode(hasSetTextAction() and hasText("Giro $marca 2")).assertIsDisplayed()
            aparece(hasText(titulo(2)))

            compose.onAllNodes(hasContentDescription("Opciones de ${titulo(2)}")).onFirst().performClick()
            compose.onNodeWithText("Añadir a una lista").assertIsDisplayed()
            actividad.recreate()
            compose.onNodeWithText("Añadir a una lista").assertIsDisplayed() // el ⋮ sigue abierto
            compose.onNodeWithText("Añadir a una lista").performClick()
            aparece(hasText("Nueva lista"))
            actividad.recreate()
            aparece(hasText("Nueva lista")) // la hoja sigue, con la misma canción
            compose.onNodeWithText("${titulo(2)} ·", substring = true).assertExists()
        }
    }

    /** DEC-39: la hoja «Buscar letra» solo sale al abrir Letras desde Reproduciendo. */
    @Test
    fun cambiarAUnaCancionSinLetraConLetrasAbiertaNoLaCierra() {
        val antes = runBlocking { container.preferences.lrclibEnabled.first() }
        val cancion = container.player.state.value.current!!
        runBlocking {
            container.preferences.setLrclibEnabled(false) // sin red en la prueba
            container.lyrics.choose(cancion, LrclibResult(1, cancion.title, "", null, 60.0, false, "[00:00.00]la la", null))
        }
        try {
            conApp { actividad ->
                compose.onNodeWithTag("mini").performClick()
                compose.onNodeWithText("Letra").performClick()
                aparece(hasText("la la"))
                compose.onNode(hasContentDescription("Siguiente") and hasAnyAncestor(hasTestTag("letras"))).performClick()
                aparece(hasTestTag("sin_letra"))
                compose.onNodeWithTag("letras").assertIsDisplayed()
                compose.onNodeWithTag("hoja_buscar_letra").assertDoesNotExist()
                actividad.recreate()
                aparece(hasTestTag("sin_letra"))
                compose.onNodeWithTag("hoja_buscar_letra").assertDoesNotExist()

                compose.onNodeWithContentDescription("Cerrar letra").performClick()
                compose.onNodeWithTag("letras").assertDoesNotExist()
                compose.onNodeWithText("Letra").performClick()
                aparece(hasTestTag("hoja_buscar_letra"))
                compose.onNodeWithTag("letras").assertDoesNotExist()
            }
        } finally {
            runBlocking {
                container.lyrics.remove(cancion.id)
                container.preferences.setLrclibEnabled(antes)
            }
        }
    }

    @Test
    fun laColaYLaHojaDeLetraSiguen() {
        conApp { actividad ->
            compose.onNodeWithTag("mini").performClick()
            compose.onNodeWithContentDescription("Cola").performClick()
            aparece(hasTestTag("cola"))
            actividad.recreate()
            aparece(hasTestTag("cola"))
            compose.onNodeWithTag("cola").assertIsDisplayed()
        }
        conApp { actividad ->
            compose.onNodeWithTag("mini").performClick()
            compose.onNodeWithText("Letra").performClick()
            aparece(hasTestTag("hoja_buscar_letra")) // sin letra guardada sale la hoja «Buscar letra» (SCR-61)
            actividad.recreate()
            aparece(hasTestTag("hoja_buscar_letra"))
        }
    }
}
