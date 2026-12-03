package com.luis.rola.feature.settings

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.luis.rola.core.data.Song
import com.luis.rola.core.designsystem.RolaTheme
import com.luis.rola.core.lyrics.SavedEntry
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

// Canciones y letras inventadas.
class SavedLyricsScreenTest {

    @get:Rule
    val compose = createComposeRule()

    private val agua = SavedEntry(Song(1, "Agua de mar", "Ana Vela", null, 200_000), synced = true, bytes = 4_000)
    private val camino = SavedEntry(Song(2, "Camino lento", "Marea Alta", null, 180_000), synced = false, bytes = 2_000)
    private val toques = mutableListOf<String>()

    private fun montar(entradas: List<SavedEntry>) = compose.setContent {
        RolaTheme {
            SavedLyricsScreen(
                entradas,
                onBack = { toques += "atras" },
                onRemove = { toques += "quitar ${it.song.title}" },
                onRemoveAll = { toques += "todas" },
            )
        }
    }

    @Test
    fun resumenYFilasConTipoYTamano() {
        montar(listOf(agua, camino))
        compose.onNodeWithText("2 letras").assertIsDisplayed()
        compose.onNodeWithText("6 KB en tu teléfono").assertIsDisplayed()
        compose.onNodeWithText("Ana Vela · Sincronizada · 4 KB").assertIsDisplayed()
        compose.onNodeWithText("Marea Alta · Solo texto · 2 KB").assertIsDisplayed()
        compose.onAllNodesWithTag("fila_letra").assertCountEquals(2)
    }

    @Test
    fun elBoteQuitaSoloEsaLetra() {
        montar(listOf(agua, camino))
        compose.onNodeWithContentDescription("Borrar la letra de Camino lento").performClick()
        assertEquals(listOf("quitar Camino lento"), toques)
    }

    @Test
    fun borrarTodasPideConfirmacion() {
        montar(listOf(agua, camino))
        compose.onNodeWithTag("borrar_todas").performClick()
        assertEquals(emptyList<String>(), toques)
        compose.onNodeWithText("¿Borrar todas las letras?").assertIsDisplayed()
        compose.onNodeWithTag("confirmar_borrar_todas").performClick()
        assertEquals(listOf("todas"), toques)
    }

    @Test
    fun cancelarNoBorra() {
        montar(listOf(agua))
        compose.onNodeWithTag("borrar_todas").performClick()
        compose.onNodeWithText("Cancelar").performClick()
        assertEquals(emptyList<String>(), toques)
    }

    @Test
    fun sinLetrasMuestraElEstadoVacio() {
        montar(emptyList())
        compose.onNodeWithTag("sin_letras").assertIsDisplayed()
        compose.onNodeWithTag("borrar_todas").assertDoesNotExist()
    }
}
