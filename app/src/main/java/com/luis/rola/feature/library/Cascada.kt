package com.luis.rola.feature.library

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.luis.rola.core.designsystem.LocalReduceMotion
import com.luis.rola.core.designsystem.RolaMotion
import com.luis.rola.core.designsystem.rememberEntradaMostrada

// Despliegue al entrar (DEC-28 pulido_2026_12.cascada): 7 escalones × 40 ms + 300 ms por fila = 580 ms en total.
internal const val CASCADA_MS = (RolaMotion.CASCADA_FILAS - 1) * RolaMotion.CASCADA_ESCALON + RolaMotion.CASCADA_FILA

/** Avance (0..1, ya con la curva) de la fila [k] contada desde la primera visible, a los [ms] de la cascada. */
internal fun progresoCascada(k: Int, ms: Float): Float {
    if (k !in 0 until RolaMotion.CASCADA_FILAS) return 1f
    val t = (ms - k * RolaMotion.CASCADA_ESCALON) / RolaMotion.CASCADA_FILA
    return RolaMotion.EaseOut.transform(t.coerceIn(0f, 1f))
}

/**
 * Reloj de la cascada: corre una vez cuando [listo] pasa a `true` y vuelve a su inicio si deja de estarlo.
 * Con «reducir movimiento», o si ya se desplegó antes de girar (DEC-38), ya está al final.
 */
@Composable
fun rememberRelojCascada(listo: Boolean): Animatable<Float, AnimationVector1D> {
    val reduce = LocalReduceMotion.current
    val fin = CASCADA_MS.toFloat()
    // shortcut: si se gira estando en otra pestaña, al volver a Inicio no hay cascada; distinguirlo pide guardar cuándo se guardó.
    val entrada = rememberEntradaMostrada()
    val reloj = remember { Animatable(if (reduce || entrada.alGirar) fin else 0f) }
    LaunchedEffect(listo, reduce) {
        when {
            reduce -> reloj.snapTo(fin)
            listo && entrada.alGirar -> {
                reloj.snapTo(fin)
                entrada.marcar()
            }
            listo -> {
                entrada.marcar()
                withFrameNanos {} // DEC-28 arranque_en_primer_cuadro
                reloj.animateTo(fin, tween(CASCADA_MS, easing = LinearEasing))
            }
            else -> {
                reloj.snapTo(0f)
                entrada.olvidar()
            }
        }
    }
    return reloj
}

/**
 * Fila o celda [indice] de la cascada: fundido + subida, a partir de la primera visible ([primera]).
 * [reloj] y [primera] solo se leen al dibujar: la cascada no recompone. Fuera de las 8, entran normales.
 */
fun Modifier.cascada(indice: Int, primera: () -> Int, reloj: Animatable<Float, AnimationVector1D>): Modifier = graphicsLayer {
    val p = progresoCascada(indice - primera(), reloj.value)
    alpha = p
    translationY = (1f - p) * RolaMotion.CASCADA_SUBIDA_DP.dp.toPx()
    // Sin capa fuera de pantalla por fila (8 por cuadro al entrar, medido en T02e).
    compositingStrategy = CompositingStrategy.ModulateAlpha
}
