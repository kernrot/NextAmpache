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

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Album
import androidx.compose.material.icons.outlined.Audiotrack
import androidx.compose.material.icons.outlined.DownloadForOffline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.OfflinePin
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import luci.sixsixsix.powerampache2.R
import luci.sixsixsix.powerampache2.common.isAutomotive
import luci.sixsixsix.powerampache2.presentation.common.LikeButton

enum class SongDetailButtonEvents {
    FAVOURITE_SONG,
    DOWNLOAD_SONG,
    DELETE_DOWNLOADED_SONG,
    GO_TO_ALBUM,
    GO_TO_ARTIST,
    SHOW_INFO
}

@Composable
fun SongDetailButtonRow(
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    isOffline: Boolean,
    isFavourite: Boolean = false,
    isLikeLoading: Boolean = false,
    eventListener: (albumInfoViewEvents: SongDetailButtonEvents) -> Unit
) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val isAutomotive = context.isAutomotive
    val isLargeDisplay = isAutomotive || configuration.screenWidthDp >= 800

    val showDownloadBtn = !isAutomotive || isOffline
    val totalButtons = if (showDownloadBtn) 5 else 4
    val screenW = configuration.screenWidthDp.toFloat()
    val btnModifier = Modifier.width((screenW / totalButtons).dp)

    val iconSize = if (isLargeDisplay) 32.dp else 24.dp
    val fontSize = if (isLargeDisplay) 15.sp else 12.sp

    Row(
        modifier = modifier
            .padding(horizontal = dimensionResource(R.dimen.albumDetailScreen_infoSection_chipsRow_padding))
            .padding(bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceAround
    ) {
        // 1. Like / Favourite
        Column(
            modifier = btnModifier,
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LikeButton(
                modifier = Modifier.size(if (isLargeDisplay) 44.dp else 36.dp),
                isLikeLoading = isLikeLoading,
                isFavourite = isFavourite
            ) {
                eventListener(SongDetailButtonEvents.FAVOURITE_SONG)
            }
            Text(
                text = stringResource(id = R.string.home_section_title_flagged),
                fontSize = fontSize,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                color = tint
            )
        }

        // 2. Info
        PlayerButton(
            text = R.string.player_buttonText_info,
            icon = Icons.Outlined.Info,
            tint = tint,
            iconSize = iconSize,
            fontSize = fontSize,
            modifier = btnModifier
        ) {
            eventListener(SongDetailButtonEvents.SHOW_INFO)
        }

        // 3. Album
        PlayerButton(
            text = R.string.player_buttonText_album,
            icon = Icons.Outlined.Album,
            tint = tint,
            iconSize = iconSize,
            fontSize = fontSize,
            modifier = btnModifier
        ) {
            eventListener(SongDetailButtonEvents.GO_TO_ALBUM)
        }

        // 4. Artist
        PlayerButton(
            text = R.string.player_buttonText_artist,
            icon = Icons.Outlined.Audiotrack,
            tint = tint,
            iconSize = iconSize,
            fontSize = fontSize,
            modifier = btnModifier
        ) {
            eventListener(SongDetailButtonEvents.GO_TO_ARTIST)
        }

        // 5. Download (if mobile/offline)
        if (showDownloadBtn) {
            PlayerButton(
                text = R.string.player_buttonText_download,
                icon = if (isOffline) Icons.Outlined.OfflinePin else Icons.Outlined.DownloadForOffline,
                tint = tint,
                iconSize = iconSize,
                fontSize = fontSize,
                modifier = btnModifier
            ) {
                if (isOffline) {
                    eventListener(SongDetailButtonEvents.DELETE_DOWNLOADED_SONG)
                } else {
                    eventListener(SongDetailButtonEvents.DOWNLOAD_SONG)
                }
            }
        }
    }
}

@Composable
fun PlayerButton(
    modifier: Modifier,
    @StringRes text: Int,
    icon: ImageVector,
    tint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    iconSize: Dp = 24.dp,
    fontSize: TextUnit = 12.sp,
    @StringRes contentDescription: Int = text,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        IconButton(onClick = onClick) {
            Icon(
                tint = tint,
                imageVector = icon,
                contentDescription = stringResource(id = contentDescription),
                modifier = Modifier.size(iconSize)
            )
        }
        Text(
            text = stringResource(id = text),
            fontSize = fontSize,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            color = tint
        )
    }
}

@Composable
@Preview(widthDp = 400, heightDp = 200)
fun PreviewSongDetailButtonRow() {
    SongDetailButtonRow(
        modifier = Modifier.fillMaxWidth(),
        isOffline = false
    ) { }
}
