package com.luis.rola.feature.lyrics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.luis.rola.core.data.PreferencesRepository
import com.luis.rola.core.data.Song
import com.luis.rola.core.lyrics.LyricsRepository
import com.luis.rola.core.lyrics.OnlineOutcome
import com.luis.rola.core.lyrics.SavedLyrics
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Estado de Letras para una canción (data-model «Estado de Letras»). */
sealed interface LyricsUiState {
    val mediaId: Long

    data class Loading(override val mediaId: Long) : LyricsUiState
    /** SCR-61: nada guardado ni en la carpeta y aún no se intentó buscar. */
    data class Options(override val mediaId: Long) : LyricsUiState
    data class Searching(override val mediaId: Long) : LyricsUiState
    data class Showing(override val mediaId: Long, val lyrics: SavedLyrics) : LyricsUiState
    /** SCR-63: se intentó y no hubo. */
    data class NotFound(override val mediaId: Long) : LyricsUiState
}

/** Avisos de una sola vez (DEC-09). */
enum class LyricsEvent { Saved, Offline, LrclibOff }

class LyricsViewModel(private val repository: LyricsRepository, private val preferences: PreferencesRepository) : ViewModel() {
    private val _state = MutableStateFlow<LyricsUiState>(LyricsUiState.Loading(-1))
    val state: StateFlow<LyricsUiState> = _state.asStateFlow()

    private val _events = Channel<LyricsEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    val lrclibEnabled = preferences.lrclibEnabled.stateIn(viewModelScope, SharingStarted.Eagerly, false)

    /** Canciones en las que ya se buscó sin éxito; solo en memoria (supuesto del data-model). */
    private val tried = mutableSetOf<Long>()
    private var job: Job? = null
    private var searchJob: Job? = null

    /** Resuelve la letra de [song] sin red; al cambiar de canción se vuelve a llamar (FR-006). */
    fun load(song: Song) {
        if (_state.value.mediaId == song.id && _state.value !is LyricsUiState.Loading) return
        job?.cancel()
        _state.value = LyricsUiState.Loading(song.id)
        job = viewModelScope.launch {
            val guardada = repository.local(song)
            set(song.id) {
                when {
                    guardada != null -> LyricsUiState.Showing(song.id, guardada)
                    song.id in tried -> LyricsUiState.NotFound(song.id)
                    else -> LyricsUiState.Options(song.id)
                }
            }
        }
    }

    /** Carpeta recién elegida (FR-033): se guarda y se busca enseguida. */
    fun useFolder(uri: String, song: Song) {
        job?.cancel()
        _state.value = LyricsUiState.Loading(song.id)
        job = viewModelScope.launch {
            preferences.setLyricsFolderUri(uri)
            val letra = repository.local(song)
            set(song.id) { found(song.id, letra) }
        }
    }

    /** LRCLIB (FR-040): una búsqueda a la vez; el resultado se guarda para la canción que la pidió aunque ya no suene. */
    fun searchOnline(song: Song) {
        if (searchJob?.isActive == true) return
        if (!lrclibEnabled.value) {
            _events.trySend(LyricsEvent.LrclibOff)
            return
        }
        val antes = _state.value
        _state.value = LyricsUiState.Searching(song.id)
        searchJob = viewModelScope.launch {
            when (val r = repository.online(song)) {
                is OnlineOutcome.Found -> set(song.id) { found(song.id, r.lyrics) }
                OnlineOutcome.NotFound -> set(song.id) { found(song.id, null) }
                OnlineOutcome.Offline -> {
                    set(song.id) { antes }
                    _events.send(LyricsEvent.Offline)
                }
                // Se apagó mientras tanto.
                OnlineOutcome.Disabled -> {
                    set(song.id) { antes }
                    _events.send(LyricsEvent.LrclibOff)
                }
            }
        }
    }

    private fun found(mediaId: Long, letra: SavedLyrics?): LyricsUiState {
        if (letra == null) {
            tried += mediaId
            return LyricsUiState.NotFound(mediaId)
        }
        _events.trySend(LyricsEvent.Saved)
        return LyricsUiState.Showing(mediaId, letra)
    }

    /** Solo si la pantalla sigue en [mediaId]; si cambió de canción, lo guardado se verá al volver. */
    private inline fun set(mediaId: Long, next: () -> LyricsUiState) {
        if (_state.value.mediaId == mediaId) _state.value = next()
    }

    companion object {
        fun factory(repository: LyricsRepository, preferences: PreferencesRepository) =
            viewModelFactory { initializer { LyricsViewModel(repository, preferences) } }
    }
}
