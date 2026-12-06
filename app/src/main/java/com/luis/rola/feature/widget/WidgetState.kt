package com.luis.rola.feature.widget

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.coerceAtMost
import androidx.compose.ui.unit.dp
import com.luis.rola.core.data.Song

/** Lo que suena, publicado por PlaybackService; `null` sin cola o sin servicio. */
data class NowPlaying(val mediaId: Long, val isPlaying: Boolean)

/** Lo que muestra la tarjeta (data-model «WidgetState»). */
sealed interface WidgetState {
    data class Playing(val song: Song, val playing: Boolean) : WidgetState

    /** Sin nada o sin permiso de música: toda la tarjeta abre Rola (FR-012, FR-013). */
    data object Empty : WidgetState
}

/** Lo que suena; si no, la canción guardada en pausa (DEC-31); si ya no existe o no hay permiso, nada. */
fun widgetState(now: NowPlaying?, savedId: Long?, songs: List<Song>, hasPermission: Boolean): WidgetState {
    if (!hasPermission) return WidgetState.Empty
    val porId = songs.associateBy { it.id }
    now?.let { n -> porId[n.mediaId]?.let { return WidgetState.Playing(it, n.isPlaying) } }
    return savedId?.let(porId::get)?.let { WidgetState.Playing(it, playing = false) } ?: WidgetState.Empty
}

/** Medidas de la tarjeta según su tamaño real (Figma 112:3470): solo hay completo (4×2) y mediano (4×1). */
data class WidgetLayout(val medium: Boolean, val cover: Dp)

/** Por debajo de este alto no caben título, artista y botones uno sobre otro: va el mediano. */
private val ALTO_COMPLETO = 130.dp

/** Si baja el ancho se achica la carátula; los tres botones (148 dp juntos) nunca. */
fun widgetLayout(width: Dp, height: Dp): WidgetLayout = if (height < ALTO_COMPLETO) {
    // Mediano: 60 dp a 360 de ancho, 52 a 280; un dp menos por cada 10 de ancho.
    WidgetLayout(true, (52.dp + (width - 280.dp) / 10).coerceAtMost(60.dp).coerceAtMost(height - 24.dp).coerceAtLeast(44.dp))
} else {
    // Completo: lo que dejan relleno (14 + 16), separación (16) y botones (148); 122 a 360, 86 a 280.
    WidgetLayout(false, (width - 194.dp).coerceAtMost(122.dp).coerceAtMost(height - 28.dp).coerceAtLeast(56.dp))
}

/** Alto de 2 filas: 4×2 del Pixel Launcher (≈ 223 dp) con margen. shortcut: valor fijo, no el de cada inicio; si un inicio da 2 filas más altas, subirlo. */
val ALTO_MAXIMO = 230.dp

/** Alto que usa la tarjeta: el real, sin pasar de 2 filas aunque el inicio deje estirarla más. */
fun altoTarjeta(height: Dp): Dp = height.coerceAtMost(ALTO_MAXIMO)
