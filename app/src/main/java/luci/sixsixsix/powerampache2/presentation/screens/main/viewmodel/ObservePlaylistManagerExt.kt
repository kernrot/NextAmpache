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
package luci.sixsixsix.powerampache2.presentation.screens.main.viewmodel

import androidx.annotation.OptIn
import androidx.lifecycle.viewModelScope
import androidx.media3.common.util.UnstableApi
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import android.util.Log
import luci.sixsixsix.powerampache2.R
import luci.sixsixsix.powerampache2.presentation.models.SongUI

@OptIn(UnstableApi::class)
fun MainViewModel.observePlaylistManager() {

    // listen to current-song changes
    viewModelScope.launch {
        playlistManager.currentItemState.collectLatest {
            it?.let { item ->
                startMusicServiceIfNecessary()
                if (item is SongUI) {
                    scrobble(item)
                }
            } ?: stopMusicService()
        }
    }

    viewModelScope.launch {
        errorHandler.logMessageUserReadableState.collectLatest { logMessageState ->
            logMessageState.logMessage?.let { logMessage ->
                state = state.copy(errorMessage = logMessage)
                Log.d("ObservePlaylistManagerExt", (logMessage).toString())
            }
        }
    }

    // listen to queue changes
    viewModelScope.launch {
        playlistManager.currentQueueState.collectLatest { queue ->
            if (queue.isNotEmpty()) {
                startMusicServiceIfNecessary()
            } else if (currentItem() == null) {
                stopMusicService()
            }
            Log.d("ObservePlaylistManagerExt", listOf<Any?>("**** observing playlist change queue (before Load song data) :", queue.size).joinToString(" "))
            loadSongData()
        }
    }
}
