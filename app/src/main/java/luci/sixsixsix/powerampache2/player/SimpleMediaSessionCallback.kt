package luci.sixsixsix.powerampache2.player

import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSession.MediaItemsWithStartPosition
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.SettableFuture
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import luci.sixsixsix.mrlog.L
import javax.inject.Inject

@UnstableApi
class SimpleMediaSessionCallback @Inject constructor(
    private val voiceSearchPlaybackResolver: VoiceSearchPlaybackResolver
) : MediaSession.Callback {

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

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

        if (!isVoiceSearchRequest) {
            return super.onSetMediaItems(mediaSession, controller, mediaItems, startIndex, startPositionMs)
        }

        L("SimpleMediaSessionCallback.onSetMediaItems", "query=$searchQuery", "extras=$requestExtras")
        val future = SettableFuture.create<MediaItemsWithStartPosition>()
        scope.launch {
            try {
                val songs = voiceSearchPlaybackResolver.resolveSongs(searchQuery, requestExtras)
                val resolvedItems = voiceSearchPlaybackResolver.toMediaItemsAndSyncQueue(songs)
                future.set(MediaItemsWithStartPosition(resolvedItems, 0, 0L))
            } catch (e: Exception) {
                L.e("SimpleMediaSessionCallback.onSetMediaItems", e)
                future.set(MediaItemsWithStartPosition(emptyList(), 0, 0L))
            }
        }
        return future
    }

    override fun onPlaybackResumption(
        mediaSession: MediaSession,
        controller: MediaSession.ControllerInfo
    ): ListenableFuture<MediaItemsWithStartPosition> {
        L("SimpleMediaSessionCallback.onPlaybackResumption", "controller=${controller.packageName}")
        val future = SettableFuture.create<MediaItemsWithStartPosition>()
        scope.launch {
            try {
                val songUIs = voiceSearchPlaybackResolver.resolveQuickPlayOrCurrent()
                val items = voiceSearchPlaybackResolver.songUIsToMediaItems(songUIs)
                future.set(MediaItemsWithStartPosition(items, 0, 0L))
            } catch (e: Exception) {
                L.e("SimpleMediaSessionCallback.onPlaybackResumption", e)
                future.set(MediaItemsWithStartPosition(emptyList(), 0, 0L))
            }
        }
        return future
    }
}
