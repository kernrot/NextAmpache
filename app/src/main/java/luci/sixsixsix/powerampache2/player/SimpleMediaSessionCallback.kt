package luci.sixsixsix.powerampache2.player

import android.content.Context
import android.os.Bundle
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.LibraryResult
import androidx.media3.session.MediaConstants
import androidx.media3.session.MediaLibraryService
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSession.MediaItemsWithStartPosition
import androidx.media3.session.SessionError
import com.google.common.collect.ImmutableList
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.SettableFuture
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import android.util.Log
import luci.sixsixsix.powerampache2.R
import luci.sixsixsix.powerampache2.common.toMediaItem
import luci.sixsixsix.powerampache2.presentation.models.SongUI
import luci.sixsixsix.powerampache2.presentation.models.toSongUI
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject

@UnstableApi
class SimpleMediaSessionCallback @Inject constructor(
    @ApplicationContext private val context: Context,
    private val voiceSearchPlaybackResolver: VoiceSearchPlaybackResolver,
    private val playlistManager: MusicPlaylistManager
) : MediaLibraryService.MediaLibrarySession.Callback {

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val searchCache = ConcurrentHashMap<String, List<SongUI>>()

    private fun rootLibraryParams(params: MediaLibraryService.LibraryParams?): MediaLibraryService.LibraryParams {
        val extras = Bundle(params?.extras ?: Bundle()).apply {
            putBoolean(CONTENT_STYLE_SUPPORTED, true)
            putInt(
                MediaConstants.EXTRAS_KEY_CONTENT_STYLE_BROWSABLE,
                MediaConstants.EXTRAS_VALUE_CONTENT_STYLE_LIST_ITEM
            )
            putInt(
                MediaConstants.EXTRAS_KEY_CONTENT_STYLE_PLAYABLE,
                MediaConstants.EXTRAS_VALUE_CONTENT_STYLE_LIST_ITEM
            )
        }
        return MediaLibraryService.LibraryParams.Builder()
            .setExtras(extras)
            .setRecent(params?.isRecent == true)
            .setOffline(params?.isOffline == true)
            .setSuggested(params?.isSuggested == true)
            .build()
    }

    private fun rootMediaItem(): MediaItem = MediaItem.Builder()
        .setMediaId(ROOT_ID)
        .setMediaMetadata(
            MediaMetadata.Builder()
                .setTitle(context.getString(R.string.app_name))
                .setIsBrowsable(true)
                .setIsPlayable(false)
                .setMediaType(MediaMetadata.MEDIA_TYPE_FOLDER_MIXED)
                .build()
        )
        .build()

    private fun currentPlaylistTabItem(): MediaItem = MediaItem.Builder()
        .setMediaId(CURRENT_PLAYLIST_ID)
        .setMediaMetadata(
            MediaMetadata.Builder()
                .setTitle(context.getString(R.string.queue))
                .setIsBrowsable(true)
                .setIsPlayable(false)
                .setMediaType(MediaMetadata.MEDIA_TYPE_FOLDER_PLAYLISTS)
                .build()
        )
        .build()

    override fun onGetLibraryRoot(
        session: MediaLibraryService.MediaLibrarySession,
        browser: MediaSession.ControllerInfo,
        params: MediaLibraryService.LibraryParams?
    ): ListenableFuture<LibraryResult<MediaItem>> {
        return Futures.immediateFuture(
            LibraryResult.ofItem(rootMediaItem(), rootLibraryParams(params))
        )
    }

    override fun onGetItem(
        session: MediaLibraryService.MediaLibrarySession,
        browser: MediaSession.ControllerInfo,
        mediaId: String
    ): ListenableFuture<LibraryResult<MediaItem>> {
        return when (mediaId) {
            ROOT_ID -> Futures.immediateFuture(LibraryResult.ofItem(rootMediaItem(), null))
            CURRENT_PLAYLIST_ID -> Futures.immediateFuture(LibraryResult.ofItem(currentPlaylistTabItem(), null))
            else -> {
                val songUI = findSongByMediaId(mediaId)
                if (songUI != null) {
                    Futures.immediateFuture(LibraryResult.ofItem(toBrowseMediaItem(songUI), null))
                } else {
                    Futures.immediateFuture(LibraryResult.ofError(SessionError.ERROR_BAD_VALUE))
                }
            }
        }
    }

    override fun onGetChildren(
        session: MediaLibraryService.MediaLibrarySession,
        browser: MediaSession.ControllerInfo,
        parentId: String,
        page: Int,
        pageSize: Int,
        params: MediaLibraryService.LibraryParams?
    ): ListenableFuture<LibraryResult<ImmutableList<MediaItem>>> {
        if (parentId == ROOT_ID) {
            val rootChildren = listOf(currentPlaylistTabItem()).paginate(page, pageSize)
            return Futures.immediateFuture(
                LibraryResult.ofItemList(ImmutableList.copyOf(rootChildren), rootLibraryParams(params))
            )
        }

        if (parentId != CURRENT_PLAYLIST_ID) {
            return Futures.immediateFuture(LibraryResult.ofItemList(ImmutableList.of(), params))
        }

        val future = SettableFuture.create<LibraryResult<ImmutableList<MediaItem>>>()
        scope.launch {
            try {
                val songUIs = voiceSearchPlaybackResolver.resolveQuickPlayOrCurrent()
                val browseList = songUIs.take(MAX_BROWSE_ITEMS)
                val pageSlice = browseList.paginate(page, pageSize)
                val items = pageSlice.map { toBrowseMediaItem(it) }
                future.set(LibraryResult.ofItemList(ImmutableList.copyOf(items), rootLibraryParams(params)))
            } catch (e: Exception) {
                Log.e("SimpleMediaSessionCallback", listOf<Any?>("SimpleMediaSessionCallback.onGetChildren", e).joinToString(" "))
                future.set(LibraryResult.ofItemList(ImmutableList.of(), params))
            }
        }
        return future
    }

    override fun onSearch(
        session: MediaLibraryService.MediaLibrarySession,
        browser: MediaSession.ControllerInfo,
        query: String,
        params: MediaLibraryService.LibraryParams?
    ): ListenableFuture<LibraryResult<Void>> {
        val future = SettableFuture.create<LibraryResult<Void>>()
        scope.launch {
            try {
                val songs = voiceSearchPlaybackResolver.resolveSongs(query, params?.extras)
                val songUIs = songs.toSongUI { false }
                searchCache[query] = songUIs
                session.notifySearchResultChanged(browser, query, songUIs.size, params)
                future.set(LibraryResult.ofVoid(params))
            } catch (e: Exception) {
                Log.e("SimpleMediaSessionCallback", listOf<Any?>("SimpleMediaSessionCallback.onSearch", e).joinToString(" "))
                searchCache[query] = emptyList()
                session.notifySearchResultChanged(browser, query, 0, params)
                future.set(LibraryResult.ofVoid(params))
            }
        }
        return future
    }

    override fun onGetSearchResult(
        session: MediaLibraryService.MediaLibrarySession,
        browser: MediaSession.ControllerInfo,
        query: String,
        page: Int,
        pageSize: Int,
        params: MediaLibraryService.LibraryParams?
    ): ListenableFuture<LibraryResult<ImmutableList<MediaItem>>> {
        val future = SettableFuture.create<LibraryResult<ImmutableList<MediaItem>>>()
        scope.launch {
            try {
                val cached = searchCache[query]
                    ?: voiceSearchPlaybackResolver.resolveSongs(query, params?.extras).toSongUI { false }
                        .also { searchCache[query] = it }
                val pageSlice = cached.paginate(page, pageSize)
                val items = pageSlice.map { toBrowseMediaItem(it) }
                future.set(LibraryResult.ofItemList(ImmutableList.copyOf(items), rootLibraryParams(params)))
            } catch (e: Exception) {
                Log.e("SimpleMediaSessionCallback", listOf<Any?>("SimpleMediaSessionCallback.onGetSearchResult", e).joinToString(" "))
                future.set(LibraryResult.ofItemList(ImmutableList.of(), params))
            }
        }
        return future
    }

    override fun onAddMediaItems(
        mediaSession: MediaSession,
        controller: MediaSession.ControllerInfo,
        mediaItems: MutableList<MediaItem>
    ): ListenableFuture<MutableList<MediaItem>> {
        val needsResolution = mediaItems.any { it.localConfiguration == null && it.mediaId.isNotBlank() }
        if (!needsResolution) {
            return super.onAddMediaItems(mediaSession, controller, mediaItems)
        }
        val future = SettableFuture.create<MutableList<MediaItem>>()
        scope.launch {
            try {
                val resolved = mediaItems.mapNotNull { item ->
                    if (item.localConfiguration != null) {
                        item
                    } else {
                        val songUI = findSongByMediaId(item.mediaId)
                        songUI?.let { voiceSearchPlaybackResolver.songUIsToMediaItems(listOf(it)).firstOrNull() }
                    }
                }.toMutableList()
                future.set(resolved)
            } catch (e: Exception) {
                Log.e("SimpleMediaSessionCallback", listOf<Any?>("SimpleMediaSessionCallback.onAddMediaItems", e).joinToString(" "))
                future.set(mediaItems)
            }
        }
        return future
    }

    override fun onSetMediaItems(
        mediaSession: MediaSession,
        controller: MediaSession.ControllerInfo,
        mediaItems: MutableList<MediaItem>,
        startIndex: Int,
        startPositionMs: Long
    ): ListenableFuture<MediaItemsWithStartPosition> {
        val firstItem = mediaItems.firstOrNull()
        val searchQuery = firstItem?.requestMetadata?.searchQuery
        val requestExtras = firstItem?.requestMetadata?.extras
        val isVoiceSearchRequest = searchQuery != null ||
            (mediaItems.size == 1 && firstItem?.localConfiguration == null && firstItem?.mediaId.isNullOrBlank())

        if (isVoiceSearchRequest) {
            Log.d("SimpleMediaSessionCallback", listOf<Any?>("SimpleMediaSessionCallback.onSetMediaItems", "query=$searchQuery", "extras=$requestExtras").joinToString(" "))
            val future = SettableFuture.create<MediaItemsWithStartPosition>()
            scope.launch {
                try {
                    val songs = voiceSearchPlaybackResolver.resolveSongs(searchQuery, requestExtras)
                    val resolvedItems = voiceSearchPlaybackResolver.toMediaItemsAndSyncQueue(songs)
                    future.set(MediaItemsWithStartPosition(resolvedItems, 0, 0L))
                } catch (e: Exception) {
                    Log.e("SimpleMediaSessionCallback", listOf<Any?>("SimpleMediaSessionCallback.onSetMediaItems", e).joinToString(" "))
                    future.set(MediaItemsWithStartPosition(emptyList(), 0, 0L))
                }
            }
            return future
        }

        val needsResolution = mediaItems.any { it.localConfiguration == null && it.mediaId.isNotBlank() }
        if (!needsResolution) {
            return super.onSetMediaItems(mediaSession, controller, mediaItems, startIndex, startPositionMs)
        }

        val tappedMediaId = mediaItems.getOrNull(startIndex.coerceAtLeast(0))?.mediaId ?: firstItem?.mediaId
        if (tappedMediaId.isNullOrBlank()) {
            return super.onSetMediaItems(mediaSession, controller, mediaItems, startIndex, startPositionMs)
        }

        val future = SettableFuture.create<MediaItemsWithStartPosition>()
        scope.launch {
            try {
                val currentQueue = playlistManager.currentQueueState.value.filterIsInstance<SongUI>()
                val queueIndex = currentQueue.indexOfFirst { it.mediaId == tappedMediaId }
                if (queueIndex >= 0) {
                    val resolvedItems = voiceSearchPlaybackResolver.songUIsToMediaItems(currentQueue)
                    playlistManager.updateCurrentSong(currentQueue[queueIndex])
                    future.set(MediaItemsWithStartPosition(resolvedItems, queueIndex, 0L))
                    return@launch
                }

                val cachedList = searchCache.values.firstOrNull { list ->
                    list.any { it.mediaId == tappedMediaId }
                } ?: voiceSearchPlaybackResolver.resolveQuickPlayOrCurrent()
                val tappedIndex = cachedList.indexOfFirst { it.mediaId == tappedMediaId }
                if (tappedIndex >= 0) {
                    val resolvedItems = voiceSearchPlaybackResolver.songUIsToMediaItems(cachedList)
                    playlistManager.replaceQueuePlaySong(cachedList, cachedList[tappedIndex])
                    future.set(MediaItemsWithStartPosition(resolvedItems, tappedIndex, 0L))
                    return@launch
                }

                future.set(MediaItemsWithStartPosition(emptyList(), 0, 0L))
            } catch (e: Exception) {
                Log.e("SimpleMediaSessionCallback", listOf<Any?>("SimpleMediaSessionCallback.onSetMediaItems(browse)", e).joinToString(" "))
                future.set(MediaItemsWithStartPosition(emptyList(), 0, 0L))
            }
        }
        return future
    }

    override fun onPlaybackResumption(
        mediaSession: MediaSession,
        controller: MediaSession.ControllerInfo
    ): ListenableFuture<MediaItemsWithStartPosition> {
        Log.d("SimpleMediaSessionCallback", listOf<Any?>("SimpleMediaSessionCallback.onPlaybackResumption", "controller=${controller.packageName}").joinToString(" "))
        val future = SettableFuture.create<MediaItemsWithStartPosition>()
        scope.launch {
            try {
                val songUIs = voiceSearchPlaybackResolver.resolveQuickPlayOrCurrent()
                val items = voiceSearchPlaybackResolver.songUIsToMediaItems(songUIs)
                future.set(MediaItemsWithStartPosition(items, 0, 0L))
            } catch (e: Exception) {
                Log.e("SimpleMediaSessionCallback", listOf<Any?>("SimpleMediaSessionCallback.onPlaybackResumption", e).joinToString(" "))
                future.set(MediaItemsWithStartPosition(emptyList(), 0, 0L))
            }
        }
        return future
    }

    private fun toBrowseMediaItem(songUI: SongUI): MediaItem {
        val baseItem = songUI.toMediaItem(songUI.songUrl)
        val contentArtUri = ArtworkContentProvider.buildContentUri(context, songUI.imageUrl)
            ?: return baseItem
        val updatedMetadata = baseItem.mediaMetadata.buildUpon()
            .setArtworkUri(contentArtUri)
            .build()
        return baseItem.buildUpon()
            .setMediaMetadata(updatedMetadata)
            .build()
    }

    private fun findSongByMediaId(mediaId: String): SongUI? {
        playlistManager.currentQueueState.value
            .filterIsInstance<SongUI>()
            .firstOrNull { it.mediaId == mediaId }
            ?.let { return it }
        return searchCache.values.asSequence().flatten().firstOrNull { it.mediaId == mediaId }
    }

    private fun <T> List<T>.paginate(page: Int, pageSize: Int): List<T> {
        if (isEmpty()) return emptyList()
        if (pageSize <= 0 || pageSize == Int.MAX_VALUE) {
            return if (page == 0) this else emptyList()
        }
        val fromIndexLong = page.toLong() * pageSize.toLong()
        if (fromIndexLong >= size) return emptyList()
        val fromIndex = fromIndexLong.toInt()
        val toIndex = minOf(fromIndex + pageSize, size)
        return subList(fromIndex, toIndex)
    }

    companion object {
        const val ROOT_ID = "nextampache_root"
        const val CURRENT_PLAYLIST_ID = "nextampache_current_playlist"
        private const val CONTENT_STYLE_SUPPORTED = "android.media.browse.CONTENT_STYLE_SUPPORTED"
        private const val MAX_BROWSE_ITEMS = 100
    }
}
