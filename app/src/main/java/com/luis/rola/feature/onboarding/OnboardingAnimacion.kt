package com.luis.rola.feature.onboarding

import androidx.compose.ui.semantics.SemanticsPropertyKey
import com.luis.rola.core.designsystem.RolaMotion

// Lógica pura de la bienvenida animada (spec 014) y llaves para observarla en pruebas.

/** La línea resaltada en el diseño (Figma 22:358): donde empieza y adonde vuelve la letra. */
internal const val LINEA_DISENO = 1

/** Línea que sigue a [i] en una letra de [total]; tras la última vuelve a [LINEA_DISENO]. */
internal fun siguienteLinea(i: Int, total: Int) = if (i >= total - 1) LINEA_DISENO else i + 1

/** «1:24» para 84 s. */
internal fun textoCrono(segundos: Int) = "${segundos / 60}:${(segundos % 60).toString().padStart(2, '0')}"

/** Opacidad de una línea a [distancia] de la activa (positiva = después), como Figma 22:358. */
internal fun opacidadLinea(distancia: Int) = when (distancia) {
    0, 1 -> 1f
    -1 -> RolaMotion.LETRA_ANTERIOR
    else -> RolaMotion.LETRA_LEJANA
}

/** Pose del abanico en el progreso [p] (0 apiladas, 1 Figma; > 1 es el rebote). */
internal data class PoseAbanico(val giro: Float, val haciaElCentro: Float, val escalaFrente: Float)

internal fun poseAbanico(p: Float) = PoseAbanico(
    giro = RolaMotion.ABANICO_GIRO * p,
    haciaElCentro = 1f - p,
    escalaFrente = RolaMotion.ABANICO_FRENTE_DESDE + (1f - RolaMotion.ABANICO_FRENTE_DESDE) * p,
)

// Funciones y no valores: leerlas no invalida la semántica en cada cuadro. TalkBack no lee llaves propias.
internal val ProgresoAbanico = SemanticsPropertyKey<() -> Float>("ProgresoAbanico")
internal val LineaActiva = SemanticsPropertyKey<() -> Int>("LineaActiva")
internal val Segundos = SemanticsPropertyKey<() -> Int>("Segundos")
internal val ProgresoRaya = SemanticsPropertyKey<() -> Float>("ProgresoRaya")
