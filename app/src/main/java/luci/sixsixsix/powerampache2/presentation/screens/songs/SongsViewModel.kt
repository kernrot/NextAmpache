package luci.sixsixsix.powerampache2.presentation.screens.songs

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import android.util.Log
import luci.sixsixsix.powerampache2.common.Resource
import luci.sixsixsix.powerampache2.domain.usecase.songs.GetSongsUseCase
import luci.sixsixsix.powerampache2.presentation.models.toSongUI
import javax.inject.Inject

@HiltViewModel
class SongsViewModel @Inject constructor(
    private val getSongsUseCase: GetSongsUseCase,
) : ViewModel() {
    var state by mutableStateOf(SongsState())

    init {
        Log.d("SongsViewModel", "SongsListScreen")
        getSongs()
    }

    fun onEvent(event: SongsEvent) {
        when(event) {
            is SongsEvent.Refresh -> {
                Log.d("SongsViewModel", "Refresh")
                getSongs(fetchRemote = true, refresh = true)
            }
            is SongsEvent.OnSearchQueryChange -> {
                Log.d("SongsViewModel", "SongsEvent.OnSearchQueryChange")
                // force refresh when deleting the search query
                // start a search only if the new query is different from the previous
                // TODO: invert the check to avoid empty if body
                if (event.query.isBlank() && state.searchQuery.isBlank()) {
                } else {
                    state = state.copy(searchQuery = event.query)
                    getSongs(refresh = event.query.isEmpty())
                }
            }

            is SongsEvent.OnSongSelected -> {
                Log.d("SongsViewModel", listOf<Any?>("SongsEvent.OnSongSelected", event.song).joinToString(" "))
                //playlistManager.addToCurrentQueueUpdateTopSong(event.song, state.getSongList())
            }
        }
    }

    private fun getSongs(
        query: String = state.searchQuery.lowercase(),
        fetchRemote: Boolean = true,
        refresh: Boolean = false,
        offset: Int = 0
    ) {
        viewModelScope.launch {
            getSongsUseCase(fetchRemote, query, offset)
                .collect { result ->
                    when(result) {
                        is Resource.Success -> {
                            result.data?.let { songs ->
                                state = state.copy(songs = songs.toSongUI { false })
                                Log.d("SongsViewModel", listOf<Any?>("viewmodel.getSongs SONGS size at the end", state.songs.size).joinToString(" "))
                            }
                        }

                        is Resource.Error -> {
                            state = state.copy(isFetchingMore = false, isLoading = false)
                            Log.d("SongsViewModel", "ERROR SongsViewModel.getSongs ${result.exception}")
                        }
                        is Resource.Loading -> {
                            state = state.copy(isLoading = result.isLoading)
                            if(!result.isLoading) {
                                state = state.copy(isFetchingMore = false)
                            }
                        }
                    }
                }
        }
    }
}
