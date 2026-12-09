package com.luis.rola.feature.library

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.coerceIn
import androidx.compose.ui.zIndex
import androidx.compose.ui.unit.dp
import kotlin.math.ceil
import com.luis.rola.R
import com.luis.rola.core.data.Song
import com.luis.rola.core.data.TitleOrder
import com.luis.rola.core.designsystem.RolaTheme

/** Secciones del abecedario en orden (DEC-05): Ñ entre N y O, «#» al final. */
val LETRAS: List<String> = ('A'..'N').map(Char::toString) + "Ñ" + ('O'..'Z').map(Char::toString) + "#"

/** Primera fila de cada sección presente en [items] (ya ordenados); por defecto, el título de la canción. */
fun <T> firstIndexBySection(items: List<T>, section: (T) -> String): Map<String, Int> {
    val m = LinkedHashMap<String, Int>()
    items.forEachIndexed { i, x -> m.putIfAbsent(section(x), i) }
    return m
}

fun firstIndexBySection(songs: List<Song>): Map<String, Int> = firstIndexBySection(songs) { TitleOrder.sectionOf(it.title) }

private val LETRAS_INVERSAS = LETRAS.reversed()

private val ALTO_LETRA = 17.dp

/**
 * Abecedario vertical (DEC-05, Figma 35:1541). Tocar o arrastrar salta a la primera canción de la letra.
 * Las letras miden 17 dp: para el lector de pantalla es un solo control con una acción por letra.
 */
@Composable
fun AlphabetBar(
    firstIndex: Map<String, Int>,
    active: String?,
    onJump: (Int) -> Unit,
    modifier: Modifier = Modifier,
    reversed: Boolean = false, // Z→A: «#» arriba, para que bajar por la barra sea bajar por la lista
) {
    val letras = if (reversed) LETRAS_INVERSAS else LETRAS
    val res = LocalResources.current
    val descripcion = stringResource(R.string.abecedario)
    BoxWithConstraints(modifier) {
    // Si no caben las 27 letras (en horizontal, DEC-38), cada una mide lo que quepa y solo se escribe una de cada [paso]; las demás son un punto.
    val alto = if (constraints.hasBoundedHeight) ((maxHeight - 8.dp) / letras.size).coerceIn(1.dp, ALTO_LETRA) else ALTO_LETRA
    val paso = ceil(ALTO_LETRA / alto).toInt()
    val salto = rememberUpdatedState { y: Float, altoPx: Float ->
        letras.getOrNull((y / altoPx).toInt())?.let(firstIndex::get)?.let(onJump)
    }
    Column(
        Modifier
            .width(32.dp) // más ancho que las letras para tocarlo; sin tapar las casillas
            .padding(vertical = 4.dp)
            .pointerInput(alto) { detectTapGestures { salto.value(it.y, alto.toPx()) } }
            .pointerInput(alto) { detectVerticalDragGestures { c, _ -> salto.value(c.position.y, alto.toPx()) } }
            .clearAndSetSemantics {
                contentDescription = descripcion
                customActions = letras.filter { it in firstIndex }.map { l ->
                    CustomAccessibilityAction(res.getString(R.string.ir_a_letra, l)) { onJump(firstIndex.getValue(l)); true }
                }
            },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        letras.forEachIndexed { i, l ->
            val activa = l == active
            val punto = i % paso != 0 && !activa
            Box(Modifier.size(width = 18.dp, height = alto).zIndex(if (punto) 0f else 1f), contentAlignment = Alignment.Center) {
                if (punto) {
                    Box(Modifier.size(3.dp).background(MaterialTheme.colorScheme.outline, CircleShape))
                    return@Box
                }
                // Alto completo aunque la casilla sea más baja: la letra sobresale sobre los puntos vecinos.
                Box(
                    Modifier
                        .requiredSize(width = 18.dp, height = ALTO_LETRA)
                        .then(if (activa) Modifier.background(RolaTheme.colors.accent, CircleShape) else Modifier),
                    contentAlignment = Alignment.Center,
                ) {
                Text(
                    l,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (activa) FontWeight.SemiBold else FontWeight.Medium),
                    color = when {
                        activa -> RolaTheme.colors.onAccent
                        l in firstIndex -> MaterialTheme.colorScheme.onSurfaceVariant
                        else -> MaterialTheme.colorScheme.outline
                    },
                )
                }
            }
        }
    }
    }
}
