package com.luis.rola.feature.player

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Velocity
import com.luis.rola.core.designsystem.LocalReduceMotion
import com.luis.rola.core.designsystem.RolaMotion
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.sign

/** Fracción del recorrido que confirma un gesto (DEC-04, revisión del Redmi 2026-11-14). */
const val SWIPE_FRACCION = 0.25f

/** Tope de esa distancia, en dp: en una tarjeta ancha basta un deslizamiento corto, empiece donde empiece. */
const val SWIPE_DISTANCIA_DP = 96f

/** Velocidad que confirma un gesto aunque sea corto, en dp/s. */
const val SWIPE_VELOCIDAD_DP = 400f

/**
 * ¿El gesto se confirma al soltar? Sí si el dedo recorrió, desde donde empezó, el menor entre [SWIPE_FRACCION] de
 * [travel] y [SWIPE_DISTANCIA_DP], o se lanzó a [SWIPE_VELOCIDAD_DP] en su dirección; un lanzamiento en contra lo
 * cancela aunque haya pasado la distancia. [offset] y [velocity] en px y px/s, con el mismo signo si van al mismo lado.
 */
fun swipeCommits(offset: Float, velocity: Float, travel: Float, density: Float): Boolean {
    if (offset == 0f) return false
    val aFavor = velocity * sign(offset)
    val minima = SWIPE_VELOCIDAD_DP * density
    val distancia = min(SWIPE_FRACCION * travel, SWIPE_DISTANCIA_DP * density)
    return aFavor > -minima && (abs(offset) >= distancia || aFavor >= minima)
}

/**
 * Tras confirmar un deslizamiento que cambia de canción (DEC-28 `deslizar_carátula`): la que sale deja de dibujarse
 * ([entrada] a 0, [offset] donde quedó) hasta que [actual] cambia; entonces vuelve a su sitio y la nueva entra con un
 * fundido de [fundidoMs]. Si no cambia (anterior reinicia la misma), vuelve igual tras medio segundo.
 */
suspend fun entrarTrasDeslizar(cambiar: () -> Unit, actual: () -> Long, offset: Animatable<Float, *>, entrada: Animatable<Float, *>, fundidoMs: Int) {
    val antes = actual()
    entrada.snapTo(0f)
    cambiar()
    withTimeoutOrNull(500) { snapshotFlow(actual).first { it != antes } }
    offset.snapTo(0f)
    entrada.animateTo(1f, tween(fundidoMs))
}

/**
 * Cerrar una capa deslizando hacia abajo (DEC-35), con el umbral de [swipeCommits]. Desde la barra, el asa o lo que no
 * se desplaza, siempre; desde una lista, solo si no se movió en ese gesto (ya estaba arriba). Lo que arrastra un hijo
 * (el asa de la cola) gana. Al soltar se cierra o regresa: nunca queda a medias. Con reducir movimiento no se desplaza.
 */
@Composable
fun Modifier.cerrarDeslizando(onClose: () -> Unit): Modifier {
    val reduce = LocalReduceMotion.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current.density
    val cerrar by rememberUpdatedState(onClose)
    val gesto = remember { CierreDeslizando() }
    val conexion = remember(gesto) {
        object : NestedScrollConnection {
            // Capa bajada y el dedo sube: primero regresa la capa, luego la lista.
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (source != NestedScrollSource.UserInput || available.y >= 0f || gesto.arrastre <= 0f) return Offset.Zero
                return Offset(0f, gesto.seguir(scope, available.y, reduce))
            }

            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                if (source != NestedScrollSource.UserInput) return Offset.Zero
                if (consumed.y != 0f) gesto.listaMovida = true
                if (gesto.listaMovida || available.y <= 0f) return Offset.Zero
                return Offset(0f, gesto.seguir(scope, available.y, reduce))
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (gesto.arrastre <= 0f) {
                    gesto.listaMovida = false
                    return Velocity.Zero
                }
                gesto.soltar(available.y, density, reduce, cerrar)
                return available
            }
        }
    }
    return this
        .onSizeChanged { gesto.altura = it.height.toFloat() }
        .draggable(
            rememberDraggableState { gesto.seguir(scope, it, reduce) },
            Orientation.Vertical,
            onDragStopped = { v -> gesto.soltar(v, density, reduce, cerrar) },
        )
        .nestedScroll(conexion)
        .graphicsLayer { translationY = gesto.desplazado.value }
}

/** Estado de [cerrarDeslizando]: [arrastre] es lo que bajó el dedo (px); [desplazado], lo que se ve. */
private class CierreDeslizando {
    val desplazado = Animatable(0f)
    var arrastre = 0f
    var altura = 1f
    var listaMovida = false

    /** Suma [delta] sin subir de 0 y devuelve lo que tomó. */
    fun seguir(scope: CoroutineScope, delta: Float, reduce: Boolean): Float {
        if (arrastre == 0f) arrastre = desplazado.value // tomada mientras regresaba: sigue desde ahí
        val antes = arrastre
        arrastre = (arrastre + delta).coerceAtLeast(0f)
        // Sin despachar, como PlayerSheet: el salto nunca llega después de la animación de soltar.
        if (!reduce) scope.launch(start = CoroutineStart.UNDISPATCHED) { desplazado.snapTo(arrastre) }
        return arrastre - antes
    }

    suspend fun soltar(velocidad: Float, density: Float, reduce: Boolean, cerrar: () -> Unit) {
        val recorrido = arrastre
        arrastre = 0f
        listaMovida = false
        if (swipeCommits(recorrido, velocidad, altura, density)) cerrar() // la salida de la capa sigue desde aquí
        else desplazado.animateTo(0f, RolaMotion.o(reduce, RolaMotion.resorte()), velocidad)
    }
}
