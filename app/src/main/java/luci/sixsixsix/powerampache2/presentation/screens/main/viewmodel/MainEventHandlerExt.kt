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

import android.content.Context
import android.widget.Toast
import androidx.annotation.OptIn
import androidx.lifecycle.viewModelScope
import androidx.media3.common.util.UnstableApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import android.util.Log
import luci.sixsixsix.powerampache2.R
import luci.sixsixsix.powerampache2.common.Constants.SEARCH_TIMEOUT
import luci.sixsixsix.powerampache2.presentation.navigation.Ampache2NavGraphs
import luci.sixsixsix.powerampache2.common.startCastPluginActivity
import luci.sixsixsix.powerampache2.common.toPlayerMediaItem
import luci.sixsixsix.powerampache2.player.PlayerEvent.*
import luci.sixsixsix.powerampache2.presentation.models.PlayableUI
import luci.sixsixsix.powerampache2.presentation.models.SongUI
import luci.sixsixsix.powerampache2.presentation.models.toSong
import luci.sixsixsix.powerampache2.presentation.models.toSongUI

/**
 * UI ACTIONS AND EVENTS (play, stop, skip, like, download, etc ...)
 */
@OptIn(UnstableApi::class)
fun MainViewModel.handleEvent(event: MainEvent, context: Context) {
    when(event) {
        is MainEvent.OnSearchQueryChange -> {
            state = state.copy(searchQuery = event.query)
            searchJob?.cancel()
            searchJob = viewModelScope.launch {
                delay(SEARCH_TIMEOUT)
                playlistManager.updateSearchQuery(event.query)
            }
        }
        MainEvent.PlayPauseCurrent -> currentItem()?.let { song ->
            if (loadSongDataJob?.isActive == true) {
                Log.d("MainEventHandlerExt", listOf<Any?>("MainEvent.PlayPauseCurrent", "loadSongDataJob?.isActive").joinToString(" "))
                loadSongDataJob?.invokeOnCompletion { thr ->
                    thr?.let {
                        // an error has occurred waiting for job completion
                        logToErrorLogs(thr.stackTraceToString())
                    } ?: run {
                        Log.d("MainEventHandlerExt", listOf<Any?>("MainEvent.PlayPauseCurrent", "invokeOnCompletion").joinToString(" "))
                        playPauseSong()
                    }
                }
            } else {
                Log.d("MainEventHandlerExt", listOf<Any?>("MainEvent.PlayPauseCurrent", "play directly", song).joinToString(" "))
                playPauseSong()
            }
        }
        is MainEvent.AddSongsToQueueAndPlay ->
            addSongsToQueueAndPlay(event.song, event.songList)
        is MainEvent.PlaySong ->
            playSong(event.song)
        is MainEvent.PlaySongReplacePlaylist ->
            playSongReplacePlaylist(event.song, event.songList)
        is MainEvent.PlaySongAddToQueueTop ->
            playSongAddToQueueTop(event.song, event.songList)
        is MainEvent.AddSongsToQueueAndPlayShuffled ->
            addSongsToQueueAndPlayShuffled(event.songList)

        MainEvent.OnDismissUserMessage ->
            errorHandler.updateUserMessage("")
        MainEvent.OnLogout ->
            logout()
        is MainEvent.OnAddSongToQueueNext ->
            playlistManager.addToCurrentQueueNext(event.song)
        is MainEvent.OnAddSongToQueue ->
            playlistManager.addToCurrentQueue(event.song)
        is MainEvent.OnAddSongToPlaylist -> {}
        is MainEvent.Repeat -> viewModelScope.launch {
            val nextRepeatMode = nextRepeatMode()
            simpleMediaServiceHandler.onPlayerEvent(RepeatToggle(nextRepeatMode))
            repeatMode = nextRepeatMode
        }
        is MainEvent.Shuffle -> viewModelScope.launch {
            simpleMediaServiceHandler.onPlayerEvent(ShuffleToggle(event.shuffleOn))
            shuffleOn = event.shuffleOn
        }
        is MainEvent.SkipNext -> viewModelScope.launch {
            simpleMediaServiceHandler.onPlayerEvent(SkipForward)
        }
        is MainEvent.SkipPrevious -> viewModelScope.launch {
            simpleMediaServiceHandler.onPlayerEvent(SkipBack)
        }
        is MainEvent.UpdateProgress -> viewModelScope.launch {
            progress = event.newProgress
            simpleMediaServiceHandler.onPlayerEvent(Progress(event.newProgress))
        }
        MainEvent.Backwards -> viewModelScope.launch {
            simpleMediaServiceHandler.onPlayerEvent(Backward)
        }
        MainEvent.Forward -> viewModelScope.launch {
            simpleMediaServiceHandler.onPlayerEvent(Forward)
        }
        MainEvent.FavouriteSong -> currentSong()?.let {
            favouriteSong(it)
        }
        MainEvent.OnFabPress ->
            getSongsForQuickPlay()
        MainEvent.OpenQueue -> {
            if (state.isQueueOpen) {
                state = state.copy(isQueueOpen = false)
                Ampache2NavGraphs.popToMainContent()
            } else {
                state = state.copy(isQueueOpen = true, isSongDetailOpen = false, isSearchOpen = false)
                Ampache2NavGraphs.popToMainContent()
                Ampache2NavGraphs.navigateToQueue()
            }
        }
        MainEvent.OpenSongDetail -> {
            if (state.isSongDetailOpen) {
                state = state.copy(isSongDetailOpen = false)
                Ampache2NavGraphs.popToMainContent()
            } else {
                state = state.copy(isSongDetailOpen = true, isQueueOpen = false, isSearchOpen = false)
                Ampache2NavGraphs.popToMainContent()
                Ampache2NavGraphs.navigateToSongDetail()
            }
        }
        MainEvent.ToggleSearch -> {
            val opening = !state.isSearchOpen
            if (opening) {
                state = state.copy(isQueueOpen = false, isSongDetailOpen = false, isSearchOpen = true)
                Ampache2NavGraphs.popToMainContent()
            } else {
                state = state.copy(isSearchOpen = false)
            }
        }
        is MainEvent.SetQueueOpen -> {
            state = if (event.isOpen) {
                state.copy(isQueueOpen = true, isSongDetailOpen = false, isSearchOpen = false)
            } else {
                state.copy(isQueueOpen = false)
            }
        }
        is MainEvent.SetSongDetailOpen -> {
            state = if (event.isOpen) {
                state.copy(isSongDetailOpen = true, isQueueOpen = false, isSearchOpen = false)
            } else {
                state.copy(isSongDetailOpen = false)
            }
        }
        is MainEvent.SetSearchOpen -> {
            if (event.isOpen) {
                state = state.copy(isSearchOpen = true, isQueueOpen = false, isSongDetailOpen = false)
                Ampache2NavGraphs.popToMainContent()
            } else {
                state = state.copy(isSearchOpen = false)
            }
        }
        is MainEvent.PlayFromVoiceSearch -> viewModelScope.launch {
            startPlayLoading()
            val songs = voiceSearchPlaybackResolver.resolveSongs(event.query, event.extras)
            if (songs.isNotEmpty()) {
                val songUIs = songs.toSongUI { false }
                playSongReplacePlaylist(songUIs.first(), songUIs)
            } else {
                stopPlayLoading()
            }
        }
        MainEvent.Reset -> {
            resetStopMusic()
        }
        is MainEvent.OnRateSong -> viewModelScope.launch {
            rateSong(event.song, event.rate)
        }

        MainEvent.OnCastPress -> {
            // only songs can be cast: check if there are songs in the queue before going to chromecast
            val songsToCast = currentQueue().value.filterIsInstance<SongUI>()
            if (songsToCast.isEmpty()) {
                // TODO: showing toast from view model, violating Clean Architecture?
                Toast.makeText(context, context.getString(R.string.plugin_cast_queueEmpty_warning), Toast.LENGTH_LONG).show()
                return
            }

            // send queue to cast plugin
            if (isChromecastPluginInstalled()) {
                viewModelScope.launch {
                    sendQueueToChromecastUseCase(songsToCast.toSong())
                        .also { isSuccess ->
                            if (!isSuccess) {
                                // this is just a safety net, the error should never happen because
                                //  the queue has been reduced before sending it to the Cast plugin.
                                Toast.makeText(context,
                                    context.getString(R.string.plugin_cast_queueTooLarge_error),
                                 Toast.LENGTH_LONG
                                ).show()
                                // TODO: showing toast from view model, violating Clean Architecture?
                            }
                        }
                }
            }
            context.startCastPluginActivity()
            if (isPlaying) playPauseSong()
        }
    }
}

/**
 * to play albums and playlists
 */
@UnstableApi
fun MainViewModel.addSongsToQueueAndPlay(song: PlayableUI, songList: List<PlayableUI>) {
    startPlayLoading()
    playlistManager.updateCurrentSong(song)
    playlistManager.addToCurrentQueueTop(songList)
    play(song)
}

/**
 * select a single song, play, and put it on the top of the queue
 * the song list is just for verification (TODO: should that be optional?)
 */
private fun MainViewModel.playSongAddToQueueTop(song: PlayableUI, songList: List<PlayableUI>) {
    startPlayLoading()
    playlistManager.addToCurrentQueueUpdateTopSong(song, songList)
    play(song)
}

/**
 * select a single song, play, and put it on the top of the queue
 * the song list is just for verification (TODO: should that be optional?)
 */
@OptIn(UnstableApi::class)
private fun MainViewModel.playSongReplacePlaylist(song: PlayableUI, songList: List<PlayableUI>) {
    startPlayLoading()
    playlistManager.replaceQueuePlaySong(songList, song)
    play(song)
}

/**
 * select song from current queue and play
 */
private fun MainViewModel.playSong(song: PlayableUI) {
    startPlayLoading()
    playlistManager.updateCurrentSong(song)
    play(song)
}

private fun  MainViewModel.addSongsToQueueAndPlayShuffled(songList: List<PlayableUI>) {
    startPlayLoading()
    val shuffled = songList.shuffled()
    playlistManager.replaceCurrentQueue(shuffled)
    playlistManager.updateCurrentSong(shuffled[0])

    if (!isPlaying) {
        onEvent(MainEvent.PlayPauseCurrent)
    }
}

/**
 * the single duty of this function is to call playSongForce, either right away or upon
 * completion of loadSongDataJob
 *
 * call stopPlayLoading() in case of errors
 */
private fun MainViewModel.play(song: PlayableUI) {
    startPlayLoading()
    if (loadSongDataJob?.isActive == true) {
        loadSongDataJob?.invokeOnCompletion {
            it?.let { e ->
                stopPlayLoading()
                logToErrorLogs(e.stackTraceToString())
            } ?: run {
                playSongForce(song)
            }
        }
    } else {
        Log.d("MainEventHandlerExt", listOf<Any?>("MainEvent.Play", "play directly").joinToString(" "))
        playSongForce(song)
    }
}

private fun MainViewModel.playSongForce(song: PlayableUI) = viewModelScope.launch {
    Log.d("MainEventHandlerExt", listOf<Any?>("MainEvent.Play", "playing song").joinToString(" "))
    try {
        simpleMediaServiceHandler.onPlayerEvent(
            ForcePlay(song.toPlayerMediaItem(playableUriResolver(song)), 0L)
        )
    } catch (e: Exception) {
        logToErrorLogs("fun MainViewModel.playSongForce EXCEPTION, loading song data now")
        logToErrorLogs(e.stackTraceToString())
    }

    stopPlayLoading()
    Log.d("MainEventHandlerExt", listOf<Any?>("MainEvent.Play", "aaaa play song launched. After").joinToString(" "))
}

private fun MainViewModel.playPauseSong() = viewModelScope.launch {
    startPlayLoading()
    startMusicServiceIfNecessary()
    Log.d("MainEventHandlerExt", listOf<Any?>("MainEvent.Play", "playing song").joinToString(" "))
    try {
        simpleMediaServiceHandler.onPlayerEvent(PlayPause)
    } catch (e: Exception) {
        stopPlayLoading()
        logToErrorLogs(e.stackTraceToString())
    }
    stopPlayLoading()
    Log.d("MainEventHandlerExt", listOf<Any?>("aaaa", "after play pause").joinToString(" "))
}
