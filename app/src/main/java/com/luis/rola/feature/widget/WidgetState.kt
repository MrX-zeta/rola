package com.luis.rola.feature.widget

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
