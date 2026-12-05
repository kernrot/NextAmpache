package luci.sixsixsix.powerampache2.common.delegates

import luci.sixsixsix.powerampache2.common.Resource
import luci.sixsixsix.powerampache2.domain.usecase.artists.SongsFromArtistUseCase
import luci.sixsixsix.powerampache2.presentation.models.SongUI
import luci.sixsixsix.powerampache2.presentation.models.toSongUI

class FetchArtistSongsHandlerImpl(
    private val songsFromArtistUseCase: SongsFromArtistUseCase,
): FetchArtistSongsHandler {
    override suspend fun getSongsFromArtist(
        artistId: String,
        isOfflineMode: Boolean,
        fetchRemote: Boolean,
        songsCallback: (List<SongUI>) -> Unit,
        loadingCallback: (Boolean) -> Unit,
        errorCallback: (Throwable?) -> Unit
    ) {
        songsFromArtistUseCase(artistId, fetchRemote = fetchRemote)
            .collect { result ->
                when(result) {
                    is Resource.Success -> {
                        if (result.networkData != null) {
                            result.data?.let { songs ->
                                songsCallback(songs.toSongUI { false })
                            }
                        }
                    }
                    is Resource.Error -> errorCallback(result.exception)
                    is Resource.Loading -> loadingCallback(result.isLoading)
                }
            }

    }
}
