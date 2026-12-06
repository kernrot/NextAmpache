/**
 * Copyright (C) 2024  Antonio Tari
 *
 * This file is a part of Power Ampache 2
 * Ampache Android client application
 * @author Antonio Tari
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 *
 */
package luci.sixsixsix.powerampache2.player

import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.CacheBitmapLoader
import androidx.media3.session.MediaLibraryService
import androidx.media3.session.MediaSession
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import android.util.Log
import luci.sixsixsix.powerampache2.presentation.models.SongUI
import javax.inject.Inject

@UnstableApi
@AndroidEntryPoint
class SimpleMediaService : MediaLibraryService() {
    @Inject
    lateinit var notificationManager: SimpleMediaNotificationManager

    @Inject
    lateinit var playerManager: PlayerManager

    @Inject
    lateinit var playlistManager: MusicPlaylistManager

    @Inject
    lateinit var mediaSessionCallback: SimpleMediaSessionCallback

    private lateinit var mediaLibrarySession: MediaLibrarySession
    private val serviceScope = CoroutineScope(Dispatchers.Main.immediate + SupervisorJob())

    override fun onCreate() {
        super.onCreate()
        isRunning = true
        Log.d("SimpleMediaService", "SERVICE- onCreate")
        mediaLibrarySession = MediaLibrarySession.Builder(
            this,
            playerManager.player,
            mediaSessionCallback
        )
            .setBitmapLoader(CacheBitmapLoader(CoilBitmapLoader(this)))
            .setSessionActivity(SimpleMediaNotificationManager.notificationPendingIntent(this))
            .build()

        notificationManager.startNotificationService(
            mediaSessionService = this,
            mediaSession = mediaLibrarySession
        )

        serviceScope.launch {
            playlistManager.currentQueueState.collect { queue ->
                val count = queue.filterIsInstance<SongUI>().size
                mediaLibrarySession.notifyChildrenChanged(
                    SimpleMediaSessionCallback.CURRENT_PLAYLIST_ID,
                    count,
                    null
                )
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d("SimpleMediaService", "SERVICE- DESTROY")
        serviceScope.cancel()
        if (::mediaLibrarySession.isInitialized) {
            mediaLibrarySession.run {
                if (player.playbackState != Player.STATE_IDLE) {
                    player.playWhenReady = false
                    player.stop()
                }
                try {
                    playerManager.releasePlayer()
                } catch (e: Exception) {
                    Log.d("SimpleMediaService", (e).toString())
                }
                release()
            }
        }
        notificationManager.stopNotificationService(this)
        isRunning = false
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaLibrarySession =
        mediaLibrarySession

    companion object {
        @Volatile
        var isRunning = false
    }
}
