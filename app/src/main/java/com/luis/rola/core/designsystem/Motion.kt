package com.luis.rola.core.designsystem

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.runtime.staticCompositionLocalOf

/** Movimiento de DEC-28: ≤ 300 ms, salidas más cortas que entradas, resortes interrumpibles. */
object RolaMotion {
    /** Entradas y salidas. */
    val EaseOut = CubicBezierEasing(0.23f, 1f, 0.32f, 1f)

    /** Salidas y cambios de ícono. */
    const val RAPIDA = 100

    /** Fundidos de entrada y cambios de color. */
    const val MEDIA = 150

    /** Entradas con desplazamiento. */
    const val LENTA = 250

    /** Lo que se mueve en pantalla o se transforma (borrado, barras). */
    val EaseInOut = CubicBezierEasing(0.77f, 0f, 0.175f, 1f)

    /** Tope con «reducir movimiento»: solo fundidos de hasta esto (INV-06). */
    const val REDUCIDA = 100

    // Pulido 2026-12 (DEC-28 `pulido_2026_12`). Brian: «la cascada sale muy rápido y brusco», «el cambio de canción
    // es brusco», «el corazón dura muy poco». Cada valor se ajusta aquí, en una línea, tras verlo en el Redmi.

    /** Cascada: escalón entre filas, duración de cada fila (el tope de 300 ms es por fila), subida y filas. */
    const val CASCADA_ESCALON = 40
    const val CASCADA_FILA = 300
    const val CASCADA_SUBIDA_DP = 12
    const val CASCADA_FILAS = 8

    /** Reproduciendo: fundido de la carátula, del título y artista, y de los colores de la portada. */
    const val CARATULA = 350
    const val TEXTO_CANCION = 200
    const val COLORES_PORTADA = 400

    /** Reproduciendo: cerrar con botón o Atrás (abrir es [resorte], ≈ 300 ms). */
    const val CERRAR_REPRODUCIENDO = 200

    /** Reproducir/pausa: el ícono entra con fundido y crece desde [ICONO_DESDE]; el botón baja a [PULSADO]. */
    const val ICONO = 180
    const val ICONO_DESDE = 0.8f
    const val PULSADO = 0.92f

    /** Corazón al marcar: [CORAZON_DESDE] → [CORAZON_PICO] → 1 (≈ 450 ms) + ráfaga; al desmarcar, [CORAZON_QUITAR]. */
    const val CORAZON_DESDE = 0.6f
    const val CORAZON_PICO = 1.25f
    const val CORAZON_SUBIDA = 150
    const val CORAZON_REBOTE = 0.45f
    const val CORAZON_RIGIDEZ = 800f // con el rebote de 0.45, ≈ 300 ms hasta asentarse
    const val CORAZON_RAFAGA = 600
    const val CORAZON_QUITAR = 250
    const val CORAZON_QUITAR_DESDE = 0.85f

    /** Borrado: la fila sale fundiéndose (las demás suben con [resorte]); «Deshacer» la devuelve. */
    const val BORRAR_FILA = 240
    const val DESHACER_FILA = 250

    /** Lista, álbum o artista: entran deslizando desde la derecha y salen hacia ella. */
    const val HIJA_ENTRA = 280
    const val HIJA_SALE = 200
    const val HIJA_DESPLAZA_DP = 24

    /** Repetir y aleatorio: pulso del ícono, cambio de color y el «1» de repetir una. */
    const val MODO_PULSO = 0.85f
    const val MODO_PULSO_BAJA = 80
    const val MODO_COLOR = 200
    const val UNO = 150
    const val UNO_DESDE = 0.6f

    /** Chips de Biblioteca: fundido cruzado con desplazamiento hacia el chip nuevo, y fondo del chip. */
    const val CHIPS = 250
    const val CHIPS_DESPLAZA_DP = 16
    const val CHIP_FONDO = 200

    /** Barras «sonando» (DEC-36): ciclo de cada barra, desfasados. */
    val BARRAS_CICLO = intArrayOf(800, 950, 1_100)

    /** ≈ 0.3 s con rebote sutil; si se interrumpe, sigue desde donde va. */
    fun <T> resorte(): FiniteAnimationSpec<T> = spring(dampingRatio = 0.8f, stiffness = 400f)

    /** Solo la píldora: ≈ 0.35 s, un poco más suave, para que se aprecie su texto (DEC-28 `barra_navegacion`). */
    fun <T> resortePildora(): FiniteAnimationSpec<T> = spring(dampingRatio = 0.8f, stiffness = 300f)

    /** Con «reducir movimiento», salto instantáneo; si no, [spec]. */
    fun <T> o(reduce: Boolean, spec: FiniteAnimationSpec<T>): FiniteAnimationSpec<T> = if (reduce) snap() else spec
}

/**
 * Fila de lista que sale fundiéndose al quitarla mientras las demás suben con resorte, y que «Deshacer»
 * devuelve con un fundido (DEC-28 `borrado`). Con reducir movimiento, sin animación.
 */
@Composable
fun LazyItemScope.filaAnimada(): Modifier = if (LocalReduceMotion.current) {
    Modifier
} else {
    Modifier.animateItem(
        fadeInSpec = tween(RolaMotion.DESHACER_FILA, easing = RolaMotion.EaseOut),
        placementSpec = RolaMotion.resorte(),
        fadeOutSpec = tween(RolaMotion.BORRAR_FILA, easing = RolaMotion.EaseInOut),
    )
}

/** «Quitar animaciones» de Android pone la escala del animador en 0 (INV-06). */
fun reduceMotion(animatorScale: Float) = animatorScale == 0f

/** `true` si el sistema pide reducir movimiento: sin desplazamiento ni escala, solo instantáneo o fundido corto. */
val LocalReduceMotion = staticCompositionLocalOf { false }
