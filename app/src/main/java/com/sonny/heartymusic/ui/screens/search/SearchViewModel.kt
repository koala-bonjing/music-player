package com.sonny.heartymusic.ui.screens.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sonny.heartymusic.data.model.Song
import com.sonny.heartymusic.data.repository.MusicRepository
import com.sonny.heartymusic.player.MusicPlayerManager
import com.sonny.heartymusic.player.PlayerState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope

class SearchViewModel(
    private val musicRepository: MusicRepository,
    private val playerManager: MusicPlayerManager
) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _suggestions = MutableStateFlow<List<String>>(emptyList())
    val suggestions: StateFlow<List<String>> = _suggestions.asStateFlow()

    private val _musicPredictions = MutableStateFlow<List<Song>>(emptyList())
    val musicPredictions: StateFlow<List<Song>> = _musicPredictions.asStateFlow()

    private val _uiState = MutableStateFlow<SearchUiState>(SearchUiState.Idle)
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    val playerState: StateFlow<PlayerState> = playerManager.playerState

    private var suggestionJob: Job? = null

    fun onQueryChange(newQuery: String) {
        _query.value = newQuery
        suggestionJob?.cancel()
        val trimmed = newQuery.trim()
        if (trimmed.isBlank()) {
            _suggestions.value = emptyList()
            _musicPredictions.value = emptyList()
        } else {
            if (trimmed.length < 2) {
                _musicPredictions.value = emptyList()
            }
            suggestionJob = viewModelScope.launch {
                delay(220)
                supervisorScope {
                    launch {
                        val textList = runCatching { musicRepository.getSearchSuggestions(trimmed) }.getOrDefault(emptyList())
                        if (_query.value.trim() == trimmed) {
                            _suggestions.value = textList
                        }
                    }
                    if (trimmed.length >= 2) {
                        launch {
                            val songList = runCatching { musicRepository.searchSongs(trimmed).getOrDefault(emptyList()) }.getOrDefault(emptyList())
                            if (_query.value.trim() == trimmed) {
                                _musicPredictions.value = songList.take(5)
                            }
                        }
                    }
                }
            }
        }
    }

    fun selectSuggestion(suggestion: String) {
        suggestionJob?.cancel()
        _query.value = suggestion
        _suggestions.value = emptyList()
        _musicPredictions.value = emptyList()
        search()
    }

    fun clearSuggestions() {
        suggestionJob?.cancel()
        _suggestions.value = emptyList()
        _musicPredictions.value = emptyList()
    }

    fun search() {
        suggestionJob?.cancel()
        _suggestions.value = emptyList()
        _musicPredictions.value = emptyList()
        val currentQuery = _query.value.trim()
        if (currentQuery.isBlank()) return

        viewModelScope.launch {
            _uiState.value = SearchUiState.Loading
            musicRepository.searchSongs(currentQuery)
                .onSuccess { songs ->
                    _uiState.value = if (songs.isEmpty()) {
                        SearchUiState.Error("No tracks found for \"$currentQuery\"")
                    } else {
                        SearchUiState.Success(songs)
                    }
                }
                .onFailure { error ->
                    _uiState.value = SearchUiState.Error(
                        error.localizedMessage ?: "Unable to fetch search results. Check your connection."
                    )
                }
        }
    }

    fun retry() {
        search()
    }

    fun playSong(song: Song) {
        playerManager.play(song)
    }

    fun playNext(song: Song) {
        playerManager.playNext(song)
    }

    fun addToQueue(song: Song) {
        playerManager.addToQueue(song)
    }

    fun togglePlayPause() {
        playerManager.togglePlayPause()
    }
}
