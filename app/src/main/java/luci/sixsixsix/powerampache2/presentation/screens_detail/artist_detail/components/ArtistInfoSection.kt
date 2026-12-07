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
package luci.sixsixsix.powerampache2.presentation.screens_detail.artist_detail.components

import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddBox
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import luci.sixsixsix.powerampache2.R
import luci.sixsixsix.powerampache2.common.fontDimensionResource
import luci.sixsixsix.powerampache2.common.isAutomotive
import luci.sixsixsix.powerampache2.domain.models.Artist
import luci.sixsixsix.powerampache2.domain.plugin.info.PluginArtistData
import luci.sixsixsix.powerampache2.presentation.common.ButtonWithLoadingIndicator
import luci.sixsixsix.powerampache2.presentation.common.CircleBackButton
import luci.sixsixsix.powerampache2.presentation.common.LikeButton
import luci.sixsixsix.powerampache2.presentation.common.PlayButton
import luci.sixsixsix.powerampache2.presentation.common.ShuffleToggleButton
import luci.sixsixsix.powerampache2.presentation.common.TopBarCircularProgress

@Composable
fun ArtistInfoSection(
    modifier: Modifier,
    artist: Artist,
    infoPluginArtist: PluginArtistData?,
    summaryOpen: MutableState<Boolean>,
    isLikeLoading: Boolean,
    isBuffering: Boolean,
    isPlayLoading: Boolean,
    isPlaylistEditLoading: Boolean,
    isGlobalShuffleOn: Boolean,
    isLoading: Boolean = false,
    onBackClick: () -> Unit = {},
    onInfoClick: () -> Unit = {},
    eventListener: (albumInfoViewEvents: ArtistInfoEvent) -> Unit
) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val isLargeDisplay = context.isAutomotive || configuration.screenWidthDp >= 800
    val dividerHeight = if (isLargeDisplay) 32.dp else 24.dp
    val dividerSpacing = if (isLargeDisplay) 12.dp else 8.dp
    val dividerColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
    val metaFontSize = if (isLargeDisplay) 15.sp else 13.sp
    val genreText = artist.genre.joinToString(", ") { it.name }
    val songsLabel = stringResource(id = R.string.albumDetailScreen_infoSection_songs)
    val secondLineText = buildList {
        if (genreText.isNotBlank()) add(genreText)
        if (artist.songCount > 0) add("$songsLabel ${artist.songCount}")
    }.joinToString(" • ")

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onBackClick() }
            .padding(horizontal = 4.dp, vertical = 4.dp)
    ) {
        // Row 1 (top): Artist badge + Artist name + Genre • Songs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Text(
                    text = "Artist",
                    fontSize = metaFontSize,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                )
            }

            Spacer(modifier = Modifier.width(dividerSpacing))
            Box(
                modifier = Modifier
                    .height(22.dp)
                    .width(1.dp)
                    .background(dividerColor)
            )
            Spacer(modifier = Modifier.width(dividerSpacing))

            Text(
                text = artist.name,
                fontSize = fontDimensionResource(id = R.dimen.albumDetail_title_fontSize),
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1.2f)
                    .basicMarquee()
            )

            if (secondLineText.isNotBlank()) {
                Spacer(modifier = Modifier.width(dividerSpacing))
                Box(
                    modifier = Modifier
                        .height(22.dp)
                        .width(1.dp)
                        .background(dividerColor)
                )
                Spacer(modifier = Modifier.width(dividerSpacing))

                Text(
                    text = secondLineText,
                    fontSize = metaFontSize,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .basicMarquee()
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Row 2 (bottom): all buttons (Back | Like | Add | Play | Shuffle | Info)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                CircleBackButton { onBackClick() }
            }

            Box(
                modifier = Modifier
                    .height(dividerHeight)
                    .width(1.dp)
                    .background(dividerColor)
            )

            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                LikeButton(
                    modifier = Modifier.size(if (isLargeDisplay) 40.dp else 32.dp),
                    isLikeLoading = isLikeLoading,
                    isFavourite = artist.flag == 1
                ) {
                    eventListener(ArtistInfoEvent.FAVOURITE_ARTIST)
                }
            }

            Box(
                modifier = Modifier
                    .height(dividerHeight)
                    .width(1.dp)
                    .background(dividerColor)
            )

            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                ButtonWithLoadingIndicator(
                    imageVector = Icons.Outlined.AddBox,
                    imageContentDescription = "Add to playlist",
                    background = Color.Transparent,
                    iconTint = MaterialTheme.colorScheme.onSurfaceVariant,
                    isLoading = isPlaylistEditLoading,
                    showBoth = true
                ) {
                    eventListener(ArtistInfoEvent.ADD_ARTIST_TO_PLAYLIST)
                }
            }

            Box(
                modifier = Modifier
                    .height(dividerHeight)
                    .width(1.dp)
                    .background(dividerColor)
            )

            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                PlayButton(
                    isPlayLoading = isPlayLoading,
                    isPlaying = false,
                    isBuffering = isBuffering,
                    enabled = true
                ) {
                    eventListener(ArtistInfoEvent.PLAY_ARTIST)
                }
            }

            Box(
                modifier = Modifier
                    .height(dividerHeight)
                    .width(1.dp)
                    .background(dividerColor)
            )

            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                ShuffleToggleButton(isGlobalShuffleOn = isGlobalShuffleOn) {
                    eventListener(ArtistInfoEvent.SHUFFLE_PLAY_ARTIST)
                }
            }

            Box(
                modifier = Modifier
                    .height(dividerHeight)
                    .width(1.dp)
                    .background(dividerColor)
            )

            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                TopBarCircularProgress(isLoading)
                IconButton(onClick = onInfoClick) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = "show hide artist info",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Preview(widthDp = 800)
@Composable
fun ArtistInfoSectionPreview() {
    ArtistInfoSection(
        Modifier,
        Artist.mockArtist(),
        eventListener = {},
        isLikeLoading = false,
        isBuffering = false,
        isPlayLoading = false,
        isPlaylistEditLoading = false,
        isGlobalShuffleOn = true,
        infoPluginArtist = null,
        summaryOpen = remember { mutableStateOf(false) }
    )
}
