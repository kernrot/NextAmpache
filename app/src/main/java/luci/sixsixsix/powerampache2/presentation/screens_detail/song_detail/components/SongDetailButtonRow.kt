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
import androidx.compose.material.icons.outlined.Album
import androidx.compose.material.icons.outlined.Audiotrack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import luci.sixsixsix.powerampache2.R
import luci.sixsixsix.powerampache2.common.fontDimensionResource
import luci.sixsixsix.powerampache2.common.isAutomotive
import luci.sixsixsix.powerampache2.presentation.common.LikeButton

enum class SongDetailButtonEvents {
    FAVOURITE_SONG,
    GO_TO_ALBUM,
    GO_TO_ARTIST
}

@Composable
fun SongDetailButtonRow(
    artistName: String,
    songTitle: String,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    isFavourite: Boolean = false,
    isLikeLoading: Boolean = false,
    eventListener: (albumInfoViewEvents: SongDetailButtonEvents) -> Unit
) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val isAutomotive = context.isAutomotive
    val isLargeDisplay = isAutomotive || configuration.screenWidthDp >= 800

    val iconSize = if (isLargeDisplay) 28.dp else 22.dp
    val fontSize = if (isLargeDisplay) 15.sp else 12.sp
    val likeButtonSize = if (isLargeDisplay) 44.dp else 36.dp
    val dividerHeight = if (isLargeDisplay) 30.dp else 24.dp
    val dividerSpacing = if (isLargeDisplay) 12.dp else 8.dp
    val dividerColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
    val titleLine = listOf(songTitle, artistName).filter { it.isNotBlank() }.joinToString(" • ")

    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        // Row 1 (top): Song badge + actual song info
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Text(
                    text = "Song",
                    fontSize = fontSize,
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
                text = titleLine,
                fontWeight = FontWeight.SemiBold,
                fontSize = fontDimensionResource(id = R.dimen.player_songTitle_size),
                color = MaterialTheme.colorScheme.onSurface,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
                modifier = Modifier
                    .weight(1f)
                    .basicMarquee()
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Row 2 (bottom): all buttons (Like | Artist | Album)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 1. Like / Favourite
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { eventListener(SongDetailButtonEvents.FAVOURITE_SONG) }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                LikeButton(
                    modifier = Modifier.size(likeButtonSize),
                    isLikeLoading = isLikeLoading,
                    isFavourite = isFavourite
                ) {
                    eventListener(SongDetailButtonEvents.FAVOURITE_SONG)
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(id = R.string.home_section_title_flagged),
                    fontSize = fontSize,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = tint
                )
            }

            Box(
                modifier = Modifier
                    .height(dividerHeight)
                    .width(1.dp)
                    .background(dividerColor)
            )

            // 2. Artist button
            PlayerDividerButton(
                text = R.string.player_buttonText_artist,
                icon = Icons.Outlined.Audiotrack,
                tint = tint,
                iconSize = iconSize,
                fontSize = fontSize,
                modifier = Modifier.weight(1f)
            ) {
                eventListener(SongDetailButtonEvents.GO_TO_ARTIST)
            }

            Box(
                modifier = Modifier
                    .height(dividerHeight)
                    .width(1.dp)
                    .background(dividerColor)
            )

            // 3. Album button
            PlayerDividerButton(
                text = R.string.player_buttonText_album,
                icon = Icons.Outlined.Album,
                tint = tint,
                iconSize = iconSize,
                fontSize = fontSize,
                modifier = Modifier.weight(1f)
            ) {
                eventListener(SongDetailButtonEvents.GO_TO_ALBUM)
            }
        }
    }
}

@Composable
private fun PlayerDividerButton(
    @StringRes text: Int,
    icon: ImageVector,
    tint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    iconSize: Dp = 24.dp,
    fontSize: TextUnit = 13.sp,
    @StringRes contentDescription: Int = text,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            tint = tint,
            imageVector = icon,
            contentDescription = stringResource(id = contentDescription),
            modifier = Modifier.size(iconSize)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = stringResource(id = text),
            fontSize = fontSize,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            color = tint
        )
    }
}

@Composable
@Preview(widthDp = 800, heightDp = 80)
fun PreviewSongDetailButtonRow() {
    SongDetailButtonRow(
        artistName = "Megadeth",
        songTitle = "Blood of Heroes",
        modifier = Modifier.fillMaxWidth()
    ) { }
}
