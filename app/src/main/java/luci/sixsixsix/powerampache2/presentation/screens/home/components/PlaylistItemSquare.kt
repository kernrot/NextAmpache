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
package luci.sixsixsix.powerampache2.presentation.screens.home.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.NewReleases
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.outlined.Timeline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import luci.sixsixsix.powerampache2.R
import luci.sixsixsix.powerampache2.common.RandomThemeBackgroundColour
import luci.sixsixsix.powerampache2.common.fontDimensionResource
import luci.sixsixsix.powerampache2.domain.models.FlaggedPlaylist
import luci.sixsixsix.powerampache2.domain.models.FrequentPlaylist
import luci.sixsixsix.powerampache2.domain.models.HighestPlaylist
import luci.sixsixsix.powerampache2.domain.models.Playlist
import luci.sixsixsix.powerampache2.domain.models.RecentPlaylist
import luci.sixsixsix.powerampache2.domain.models.isSmartPlaylist

@Composable
fun PlaylistItemSquare(
    modifier: Modifier = Modifier,
    imageSize: Dp = dimensionResource(id = R.dimen.home_album_item_image_size_default),
    playlist: Playlist,
    onPlaylistClick: (playlist: Playlist) -> Unit
) {
    ColourPlaylistHomeItem(
        playlist = playlist,
        modifier = modifier,
        imageSize = imageSize,
        colour = RandomThemeBackgroundColour("${playlist.id}${playlist.name}"),
        onPlaylistClick = onPlaylistClick
    )
}

@Composable
fun QuickPlayTileSquare(
    modifier: Modifier = Modifier,
    imageSize: Dp = dimensionResource(id = R.dimen.home_album_item_image_size_default),
    isLoading: Boolean = false,
    onClick: () -> Unit
) {
    val paddingHorizontal = dimensionResource(id = R.dimen.home_album_item_image_text_padding)
    val colour = MaterialTheme.colorScheme.primaryContainer

    Card(
        modifier = modifier
            .size(imageSize)
            .padding(horizontal = paddingHorizontal)
            .clickable {
                if (!isLoading) onClick()
            },
        colors = CardDefaults.cardColors(
            containerColor = colour
        ),
        elevation = CardDefaults.cardElevation(0.dp),
        shape = RoundedCornerShape(8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
        ) {
            if (isLoading) {
                androidx.compose.material3.CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier
                        .size(32.dp)
                        .align(Alignment.TopEnd)
                )
            } else {
                Icon(
                    painter = androidx.compose.ui.res.painterResource(id = R.drawable.ic_tune_spinner),
                    contentDescription = "Quick Play",
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier
                        .size(32.dp)
                        .align(Alignment.TopEnd)
                )
            }

            Text(
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.align(Alignment.BottomStart),
                text = androidx.compose.ui.res.stringResource(id = R.string.quick_play_title),
                fontSize = fontDimensionResource(id = R.dimen.home_playlist_title_fontSize),
                textAlign = TextAlign.Start,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                lineHeight = fontDimensionResource(id = R.dimen.home_playlist_title_lineHeight)
            )
        }
    }
}

@Composable
fun ColourPlaylistHomeItem(
    playlist: Playlist,
    modifier: Modifier = Modifier,
    imageSize: Dp = dimensionResource(id = R.dimen.home_album_item_image_size_default),
    colour: Color,
    onPlaylistClick: (playlist: Playlist) -> Unit
) {
    val paddingHorizontal = dimensionResource(id = R.dimen.home_album_item_image_text_padding)
    Card(
        modifier = modifier
            .size(imageSize)
            .padding(horizontal = paddingHorizontal)
            .clickable {
                onPlaylistClick(playlist)
            },
        colors = CardDefaults.cardColors(
            containerColor = colour
        ),
        elevation = CardDefaults.cardElevation(0.dp),
        shape = RoundedCornerShape(8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
        ) {
            getIconForPlaylist(playlist)?.let { icon ->
                Icon(
                    modifier = Modifier
                        .size(32.dp)
                        .align(Alignment.TopEnd),
                    imageVector = icon,
                    contentDescription = null
                )
            }

            Text(
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.align(Alignment.BottomStart),
                text = playlist.name,
                fontSize = fontDimensionResource(id = R.dimen.home_playlist_title_fontSize),
                textAlign = TextAlign.Start,
                fontWeight = FontWeight.SemiBold,
                maxLines = 3,
                lineHeight = fontDimensionResource(id = R.dimen.home_playlist_title_lineHeight)
            )
        }
    }
}

@Composable
private fun getIconForPlaylist(playlist: Playlist) =
    when(playlist) {
        is FlaggedPlaylist -> Icons.Outlined.FavoriteBorder
        is HighestPlaylist -> Icons.Outlined.StarOutline
        is FrequentPlaylist -> Icons.Outlined.Timeline
        is RecentPlaylist -> Icons.Outlined.NewReleases
        else -> if (playlist.isSmartPlaylist()) {
            ImageVector.vectorResource(id = R.drawable.ic_power_ampache_mono)
        } else null
    }

@Composable @Preview
fun PreviewPlaylistItemHome() {
    PlaylistItemSquare(
        playlist = Playlist.mock(),
        onPlaylistClick = { }
    )
}
