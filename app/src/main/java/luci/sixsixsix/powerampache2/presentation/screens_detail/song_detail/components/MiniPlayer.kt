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
package luci.sixsixsix.powerampache2.presentation.screens_detail.song_detail.components

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.SkipNext
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.util.UnstableApi
import luci.sixsixsix.powerampache2.R
import luci.sixsixsix.powerampache2.common.isAutomotive
import luci.sixsixsix.powerampache2.domain.common.WeakContext
import luci.sixsixsix.powerampache2.player.RepeatMode
import luci.sixsixsix.powerampache2.presentation.common.PlayButton
import luci.sixsixsix.powerampache2.presentation.models.SongUI
import luci.sixsixsix.powerampache2.presentation.screens.main.viewmodel.MainEvent
import luci.sixsixsix.powerampache2.presentation.screens.main.viewmodel.MainViewModel

import androidx.compose.ui.graphics.RectangleShape

import luci.sixsixsix.powerampache2.domain.models.ServerInfo

@androidx.annotation.OptIn(UnstableApi::class)
@Composable
fun MiniPlayer(
    modifier: Modifier = Modifier,
    mainViewModel: MainViewModel,
    isQueueOpen: Boolean = mainViewModel.state.isQueueOpen,
    isSongDetailOpen: Boolean = mainViewModel.state.isSongDetailOpen,
    isSearchOpen: Boolean = mainViewModel.state.isSearchOpen,
    onQueueToggleClick: () -> Unit = { mainViewModel.onEvent(MainEvent.OpenQueue) },
    onSearchToggleClick: () -> Unit = { mainViewModel.onEvent(MainEvent.ToggleSearch) }
) {
    val currentSongState by mainViewModel.currentSongStateFlow().collectAsState()
    val serverInfo by mainViewModel.serverInfoStateFlow.collectAsState(ServerInfo())

    MiniPlayerContent(
        song = currentSongState,
        serverInfo = serverInfo,
        modifier = modifier.fillMaxSize(),
        shuffleOn = mainViewModel.shuffleOn,
        repeatMode = mainViewModel.repeatMode,
        isPlaying = mainViewModel.isPlaying,
        isBuffering = mainViewModel.isBuffering,
        isPlayLoading = mainViewModel.isPlayLoading(),
        isQueueOpen = isQueueOpen,
        isSongDetailOpen = isSongDetailOpen,
        isSearchOpen = isSearchOpen,
        onQueueToggleClick = onQueueToggleClick,
        onSearchToggleClick = onSearchToggleClick
    ) { event ->
        mainViewModel.onEvent(event)
    }
}

@androidx.annotation.OptIn(UnstableApi::class)
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MiniPlayerContent(
    song: SongUI?,
    serverInfo: ServerInfo? = null,
    isPlaying: Boolean,
    isPlayLoading: Boolean,
    isBuffering: Boolean,
    // TODO: unused parameters
    shuffleOn: Boolean,
    repeatMode: RepeatMode,
    modifier: Modifier = Modifier,
    isQueueOpen: Boolean = false,
    isSongDetailOpen: Boolean = false,
    isSearchOpen: Boolean = false,
    onQueueToggleClick: () -> Unit = {},
    onSearchToggleClick: () -> Unit = {},
    onEvent: (MainEvent) -> Unit
) {
    val weakContext = WeakContext(LocalContext.current.applicationContext)
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val isLargeDisplay = context.isAutomotive || configuration.screenWidthDp >= 800

    val titleFontSize = if (isLargeDisplay) 20.sp else 16.sp
    val artistFontSize = if (isLargeDisplay) 16.sp else 14.sp
    val iconMinSize = if (isLargeDisplay) 52.dp else 36.dp
    val iconMaxSize = if (isLargeDisplay) 68.dp else 48.dp
    val controlIconSize = if (isLargeDisplay) 44.dp else 30.dp
    val playButtonSize = if (isLargeDisplay) 68.dp else 56.dp
    val nextIconSize = if (isLargeDisplay) 42.dp else 32.dp
    val controlSpacing = if (isLargeDisplay) 12.dp else 6.dp
    val dividerSpacing = if (isLargeDisplay) 12.dp else 8.dp
    val controlRingColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)

    val displayTitle = song?.title?.ifBlank { "-" } ?: "-"

    val subtitleText = remember(song?.artist?.name, song?.album?.name, song?.year) {
        if (song != null) {
            val artist = song.artist.name
            val album = song.album.name
            val year = song.year
            val yearAlbum = if (year > 0 && album.isNotBlank()) {
                "$year - $album"
            } else if (album.isNotBlank()) {
                album
            } else ""

            if (artist.isNotBlank() && yearAlbum.isNotBlank()) {
                "$artist • $yearAlbum"
            } else if (artist.isNotBlank()) {
                artist
            } else {
                yearAlbum.ifBlank { "-" }
            }
        } else {
            "-"
        }
    }

    Card(
        border = BorderStroke(
            width = dimensionResource(id = R.dimen.songItem_card_borderStroke),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ),
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(1.dp),
        shape = RectangleShape
    ) {
        Row(
            modifier = modifier
                .fillMaxSize()
                .padding(
                    start = if (isLargeDisplay) 18.dp else 10.dp,
                    end = if (isLargeDisplay) 18.dp else 10.dp,
                    top = if (isLargeDisplay) 6.dp else 5.dp,
                    bottom = if (isLargeDisplay) 6.dp else 5.dp
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // LEFT: Controls
            Row(
                modifier = Modifier.fillMaxHeight(),
                horizontalArrangement = Arrangement.spacedBy(controlSpacing),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(playButtonSize),
                    contentAlignment = Alignment.Center
                ) {
                    PlayButton(
                        modifier = Modifier.fillMaxSize(),
                        isPlayLoading = isPlayLoading,
                        isPlaying = isPlaying,
                        isBuffering = isBuffering
                    ) {
                        if (song == null) {
                            onEvent(MainEvent.OnFabPress)
                        } else {
                            onEvent(MainEvent.PlayPauseCurrent)
                        }
                    }
                }

                IconButton(
                    modifier = Modifier
                        .size(playButtonSize)
                        .border(width = 2.dp, color = controlRingColor, shape = CircleShape),
                    onClick = {
                        if (song != null) onEvent(MainEvent.SkipNext)
                    }
                ) {
                    Icon(
                        imageVector = Icons.Outlined.SkipNext,
                        contentDescription = "SkipNext",
                        modifier = Modifier.size(nextIconSize)
                    )
                }
            }

            // Divider 1: between play controls and queue button
            Spacer(modifier = Modifier.width(dividerSpacing))
            Box(
                modifier = Modifier
                    .fillMaxHeight(0.55f)
                    .width(1.dp)
                    .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f))
            )
            Spacer(modifier = Modifier.width(dividerSpacing))

            // Queue Button between controls and title
            IconButton(
                modifier = Modifier
                    .widthIn(min = iconMinSize, max = iconMaxSize)
                    .background(
                        color = if (isQueueOpen) MaterialTheme.colorScheme.primary else Color.Transparent,
                        shape = RoundedCornerShape(8.dp)
                    ),
                onClick = onQueueToggleClick
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.QueueMusic,
                    contentDescription = stringResource(id = R.string.queue),
                    modifier = Modifier.size(controlIconSize),
                    tint = if (isQueueOpen) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                )
            }

            // Divider 2: between queue button and song info
            Spacer(modifier = Modifier.width(dividerSpacing))
            Box(
                modifier = Modifier
                    .fillMaxHeight(0.55f)
                    .width(1.dp)
                    .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f))
            )
            Spacer(modifier = Modifier.width(dividerSpacing))

            // MIDDLE: Title / Artist Jahr-Album
            Column(
                modifier = Modifier
                    .weight(1.0f)
                    .fillMaxHeight()
                    .background(
                        color = if (isSongDetailOpen) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                        shape = RoundedCornerShape(8.dp)
                    )
                    .padding(horizontal = if (isSongDetailOpen) 6.dp else 0.dp)
                    .clickable {
                        onEvent(MainEvent.OpenSongDetail)
                    },
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    modifier = Modifier.basicMarquee(),
                    text = displayTitle,
                    fontWeight = FontWeight.Bold,
                    fontSize = titleFontSize,
                    maxLines = 1,
                    color = if (isSongDetailOpen) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Start
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    modifier = Modifier.basicMarquee(),
                    text = subtitleText,
                    fontWeight = FontWeight.Medium,
                    fontSize = artistFontSize,
                    maxLines = 1,
                    color = if (isSongDetailOpen) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Start
                )
            }

            // Divider 3: between song info and search button
            Spacer(modifier = Modifier.width(dividerSpacing))
            Box(
                modifier = Modifier
                    .fillMaxHeight(0.55f)
                    .width(1.dp)
                    .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f))
            )
            Spacer(modifier = Modifier.width(dividerSpacing))

            // RIGHT: Search button
            IconButton(
                modifier = Modifier
                    .widthIn(min = iconMinSize, max = iconMaxSize)
                    .background(
                        color = if (isSearchOpen) MaterialTheme.colorScheme.primary else Color.Transparent,
                        shape = RoundedCornerShape(8.dp)
                    ),
                onClick = onSearchToggleClick
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search",
                    modifier = Modifier.size(controlIconSize),
                    tint = if (isSearchOpen) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}


@Composable
@Preview
fun PreviewMiniPlayer() {
    MiniPlayerContent(
        song = SongUI.mockSongUI,
        modifier = Modifier
            .width(400.dp)
            .height(50.dp),
        isPlaying = true,
        isPlayLoading = false,
        shuffleOn = true,
        isBuffering = true,
        repeatMode = RepeatMode.OFF
    ) { }
}
