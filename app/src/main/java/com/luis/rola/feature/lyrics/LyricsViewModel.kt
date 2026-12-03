package com.luis.rola.feature.lyrics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.luis.rola.core.data.Song
import com.luis.rola.core.lyrics.LyricsRepository
import com.luis.rola.core.lyrics.SavedLyrics
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Estado de Letras para una canción (data-model «Estado de Letras»). */
sealed interface LyricsUiState {
    val mediaId: Long

    data class Loading(override val mediaId: Long) : LyricsUiState
    /** SCR-61: nada guardado ni en la carpeta y aún no se intentó buscar. */
    data class Options(override val mediaId: Long) : LyricsUiState
    data class Showing(override val mediaId: Long, val lyrics: SavedLyrics) : LyricsUiState
    /** SCR-63: se intentó y no hubo. */
    data class NotFound(override val mediaId: Long) : LyricsUiState
}

class LyricsViewModel(private val repository: LyricsRepository) : ViewModel() {
    private val _state = MutableStateFlow<LyricsUiState>(LyricsUiState.Loading(-1))
    val state: StateFlow<LyricsUiState> = _state.asStateFlow()

    /** Canciones en las que ya se buscó sin éxito; solo en memoria (supuesto del data-model). */
    private val tried = mutableSetOf<Long>()
    private var job: Job? = null

    /** Resuelve la letra de [song] sin red; al cambiar de canción se vuelve a llamar (FR-006). */
    fun load(song: Song) {
        if (_state.value.mediaId == song.id && _state.value !is LyricsUiState.Loading) return
        job?.cancel()
        _state.value = LyricsUiState.Loading(song.id)
        job = viewModelScope.launch {
            val guardada = repository.local(song)
            _state.value = when {
                guardada != null -> LyricsUiState.Showing(song.id, guardada)
                song.id in tried -> LyricsUiState.NotFound(song.id)
                else -> LyricsUiState.Options(song.id)
            }
        }
    }

    companion object {
        fun factory(repository: LyricsRepository) = viewModelFactory { initializer { LyricsViewModel(repository) } }
    }
}
