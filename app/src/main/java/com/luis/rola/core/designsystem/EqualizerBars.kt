package com.luis.rola.core.designsystem

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.StartOffsetType
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp

/**
 * `true` mientras la música suena. Lo provee la raíz; solo lo leen las barras, así que pausar recompone
 * nada más que la fila actual. No es estático por eso mismo.
 */
val LocalPlaying = compositionLocalOf { false }

private val BARRA = 3.dp
private val ALTO_MIN = 4.dp
private val ALTO_MAX = 16.dp
private val ALTO_QUIETA = 10.dp // media altura

/**
 * Indicador «sonando» (DEC-36, Figma 32:691): tres barras de 3 dp que suben y bajan con ciclos desfasados
 * mientras suena; en pausa o con reducir movimiento quedan quietas a media altura. Se dibujan sin recomponer
 * la fila. Sin semántica: la fila ya dice su título.
 */
@Composable
fun EqualizerBars(color: Color, modifier: Modifier = Modifier) {
    val anima = LocalPlaying.current && !LocalReduceMotion.current
    val alturas: List<State<Float>>? = if (anima) {
        val t = rememberInfiniteTransition(label = "barras")
        // Sube y baja en un ciclo completo (media duración por sentido); cada barra arranca en otra fase.
        RolaMotion.BARRAS_CICLO.mapIndexed { i, ms ->
            val ida = tween<Float>(ms / 2, easing = RolaMotion.EaseInOut)
            t.animateFloat(0f, 1f, infiniteRepeatable(ida, RepeatMode.Reverse, StartOffset(ms * i / 3, StartOffsetType.FastForward)), label = "barra")
        }
    } else {
        null
    }
    Box(
        modifier
            .size(BARRA * 5, ALTO_MAX) // 3 barras y 2 huecos de 3 dp
            .testTag(TAG_SONANDO)
            .drawBehind {
                val ancho = BARRA.toPx()
                repeat(3) { i ->
                    val alto = alturas?.let { lerp(ALTO_MIN.toPx(), ALTO_MAX.toPx(), it[i].value) } ?: ALTO_QUIETA.toPx()
                    drawRoundRect(
                        color,
                        topLeft = Offset(i * 2 * ancho, size.height - alto),
                        size = Size(ancho, alto),
                        cornerRadius = CornerRadius(ancho / 2),
                    )
                }
            },
    )
}

const val TAG_SONANDO = "sonando"
