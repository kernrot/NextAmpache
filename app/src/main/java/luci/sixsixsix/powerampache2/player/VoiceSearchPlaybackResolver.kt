package luci.sixsixsix.powerampache2.player

import android.os.Bundle
import android.provider.MediaStore
import androidx.media3.common.MediaItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext
import android.util.Log
import luci.sixsixsix.powerampache2.common.Resource
import luci.sixsixsix.powerampache2.common.toMediaItem
import luci.sixsixsix.powerampache2.domain.AlbumsRepository
import luci.sixsixsix.powerampache2.domain.ArtistsRepository
import luci.sixsixsix.powerampache2.domain.SongsRepository
import luci.sixsixsix.powerampache2.domain.models.Song
import luci.sixsixsix.powerampache2.presentation.models.SongUI
import luci.sixsixsix.powerampache2.presentation.models.toSong
import luci.sixsixsix.powerampache2.presentation.models.toSongUI
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VoiceSearchPlaybackResolver @Inject constructor(
    private val songsRepository: SongsRepository,
    private val artistsRepository: ArtistsRepository,
    private val albumsRepository: AlbumsRepository,
    private val playlistManager: MusicPlaylistManager
) {
    suspend fun resolveSongs(query: String?, extras: Bundle?): List<Song> = withContext(Dispatchers.IO) {
        val mediaFocus = extras?.getString(MediaStore.EXTRA_MEDIA_FOCUS)
        val artistExtra = extras?.getString(MediaStore.EXTRA_MEDIA_ARTIST)?.trim().orEmpty()
        val titleExtra = extras?.getString(MediaStore.EXTRA_MEDIA_TITLE)?.trim().orEmpty()
        val albumExtra = extras?.getString(MediaStore.EXTRA_MEDIA_ALBUM)?.trim().orEmpty()
        val rawQuery = query?.trim().orEmpty()

        Log.d("VoiceSearchPlaybackResolver", listOf<Any?>("VoiceSearch resolveSongs", "focus=$mediaFocus", "query=$rawQuery", "artist=$artistExtra", "title=$titleExtra", "album=$albumExtra").joinToString(" "))

        if (rawQuery.isBlank() && artistExtra.isBlank() && titleExtra.isBlank() && albumExtra.isBlank()) {
            return@withContext fetchQuickPlaySongs()
        }

        val resolved = when (mediaFocus) {
            MediaStore.Audio.Artists.ENTRY_CONTENT_TYPE -> {
                val target = artistExtra.ifBlank { rawQuery }
                searchByArtist(target).ifEmpty { searchSongs(target) }
            }
            MediaStore.Audio.Albums.ENTRY_CONTENT_TYPE -> {
                val target = albumExtra.ifBlank { rawQuery }
                searchByAlbum(target).ifEmpty { searchSongs(target) }
            }
            MediaStore.Audio.Media.ENTRY_CONTENT_TYPE -> {
                searchByTitleAndArtist(titleExtra.ifBlank { rawQuery }, artistExtra)
                    .ifEmpty { if (artistExtra.isNotBlank()) searchByArtist(artistExtra) else emptyList() }
            }
            else -> {
                if (titleExtra.isNotBlank()) {
                    searchByTitleAndArtist(titleExtra, artistExtra)
                } else if (artistExtra.isNotBlank()) {
                    searchByArtist(artistExtra).ifEmpty { searchSongs(artistExtra) }
                } else if (albumExtra.isNotBlank()) {
                    searchByAlbum(albumExtra).ifEmpty { searchSongs(albumExtra) }
                } else {
                    searchSongs(rawQuery)
                        .ifEmpty { searchByArtist(rawQuery) }
                        .ifEmpty { searchByAlbum(rawQuery) }
                }
            }
        }

        if (resolved.isNotEmpty()) {
            resolved
        } else {
            Log.d("VoiceSearchPlaybackResolver", "VoiceSearch: no exact match for '$rawQuery', falling back to quick play")
            fetchQuickPlaySongs()
        }
    }

    suspend fun resolveQuickPlayOrCurrent(): List<SongUI> = withContext(Dispatchers.IO) {
        val currentQueue = playlistManager.currentQueueState.value.filterIsInstance<SongUI>()
        if (currentQueue.isNotEmpty()) {
            currentQueue
        } else {
            fetchQuickPlaySongs().toSongUI { false }
        }
    }

    suspend fun toMediaItemsAndSyncQueue(songs: List<Song>): List<MediaItem> = withContext(Dispatchers.IO) {
        if (songs.isEmpty()) return@withContext emptyList()
        val songUIs = songs.toSongUI { false }
        playlistManager.replaceQueuePlaySong(songUIs, songUIs.first())
        songUIs.mapIndexed { index, songUI ->
            val uri = songsRepository.getSongUri(songs[index])
            songUI.toMediaItem(uri)
        }
    }

    suspend fun songUIsToMediaItems(songUIs: List<SongUI>): List<MediaItem> = withContext(Dispatchers.IO) {
        songUIs.map { songUI ->
            val uri = songsRepository.getSongUri(songUI.toSong())
            songUI.toMediaItem(uri)
        }
    }

    private suspend fun fetchQuickPlaySongs(): List<Song> {
        return songsRepository.getSongsForQuickPlay()
            .firstOrNull { it is Resource.Success && !it.data.isNullOrEmpty() }
            ?.data
            .orEmpty()
    }

    private suspend fun searchSongs(query: String): List<Song> {
        if (query.isBlank()) return emptyList()
        return songsRepository.getSongs(fetchRemote = true, query = query)
            .firstOrNull { it is Resource.Success && !it.data.isNullOrEmpty() }
            ?.data
            .orEmpty()
    }

    private suspend fun searchByTitleAndArtist(title: String, artist: String): List<Song> {
        val songs = searchSongs(title)
        if (artist.isBlank() || songs.isEmpty()) return songs
        val normalizedArtist = normalize(artist)
        val artistMatches = songs.filter { normalize(it.artist.name).contains(normalizedArtist) }
        return artistMatches.ifEmpty { songs }
    }

    private suspend fun searchByArtist(artistQuery: String): List<Song> {
        if (artistQuery.isBlank()) return emptyList()
        val artists = artistsRepository.getArtists(fetchRemote = true, query = artistQuery)
            .firstOrNull { it is Resource.Success && !it.data.isNullOrEmpty() }
            ?.data
            .orEmpty()
        val matchedArtist = artists.firstOrNull() ?: run {
            val normalizedTarget = normalize(artistQuery)
            artistsRepository.getArtists(fetchRemote = false, query = "")
                .firstOrNull { it is Resource.Success && !it.data.isNullOrEmpty() }
                ?.data
                ?.firstOrNull { normalize(it.name).contains(normalizedTarget) }
        } ?: return emptyList()

        return artistsRepository.getSongsFromArtist(artistId = matchedArtist.id, fetchRemote = true)
            .firstOrNull { it is Resource.Success && !it.data.isNullOrEmpty() }
            ?.data
            .orEmpty()
    }

    private suspend fun searchByAlbum(albumQuery: String): List<Song> {
        if (albumQuery.isBlank()) return emptyList()
        val album = albumsRepository.getAlbums(fetchRemote = true, query = albumQuery)
            .firstOrNull { it is Resource.Success && !it.data.isNullOrEmpty() }
            ?.data
            ?.firstOrNull() ?: return emptyList()

        return songsRepository.getSongsFromAlbum(albumId = album.id, fetchRemote = true)
            .firstOrNull { it is Resource.Success && !it.data.isNullOrEmpty() }
            ?.data
            .orEmpty()
    }

    private fun normalize(value: String): String =
        value.lowercase().replace(Regex("[^a-z0-9]"), "")
}
