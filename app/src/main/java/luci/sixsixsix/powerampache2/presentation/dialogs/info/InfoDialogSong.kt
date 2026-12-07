/**
 * Copyright (C) 2025  Antonio Tari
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
package luci.sixsixsix.powerampache2.presentation.dialogs.info

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import luci.sixsixsix.powerampache2.R
import luci.sixsixsix.powerampache2.common.capitalizeWords
import luci.sixsixsix.powerampache2.domain.common.Constants.ERROR_FLOAT
import luci.sixsixsix.powerampache2.domain.common.Constants.ERROR_INT
import luci.sixsixsix.powerampache2.domain.common.Constants.ERROR_LONG
import luci.sixsixsix.powerampache2.domain.plugin.info.PluginSongData
import luci.sixsixsix.powerampache2.domain.plugin.info.totalTime
import luci.sixsixsix.powerampache2.presentation.models.SongUI
import luci.sixsixsix.powerampache2.presentation.models.totalTime

data class ShowSongInfoDialogOpen(
    val isOpen: Boolean,
    val song: SongUI? = null,
    val songPlugin: PluginSongData? = null,
)

private data class SongInfoModel(
    val title: String,
    val subtitle: String?,
    val imageUrl: String?,
    val details: List<Pair<String, String>>,
    val description: String?,
    val chipSections: List<Pair<String, List<String>>>,
    val technicalDetails: List<Pair<String, String>>
)

private fun buildSongInfoModel(song: SongUI, songPlugin: PluginSongData?): SongInfoModel {
    val name = songPlugin?.title?.ifBlank { song.title } ?: song.title
    val albumName = songPlugin?.albumName?.ifBlank { song.album.name } ?: song.album.name
    val artistAlbum = songPlugin?.artistAlbum?.ifBlank { song.albumArtist.name } ?: song.albumArtist.name
    val artistName = songPlugin?.artistName?.ifBlank { song.artist.name } ?: song.artist.name
    val description = songPlugin?.description?.ifBlank { songPlugin.shortDescription } ?: ""
    val playCount = songPlugin?.playCount ?: 0
    val listeners = songPlugin?.listeners ?: 0
    val duration = songPlugin?.duration?.let { dur ->
        if (dur > 0) songPlugin.totalTime() else song.totalTime()
    } ?: song.totalTime()
    val year = try { (songPlugin?.year ?: "0").toInt() } catch (e: Exception) { 0 }

    val details = buildList {
        if (albumName.isNotBlank()) add("Album" to albumName)
        if (artistName.isNotBlank()) add("Artist" to artistName)
        if (duration.isNotBlank()) add("Duration" to duration)
        if (year > 0) add("Year" to year.toString())
        if (playCount > 0) add("Play Count" to playCount.toString())
        if (listeners > 0) add("Listeners" to listeners.toString())
        if (songPlugin?.language?.isNotBlank() == true) add("Language" to songPlugin.language)
        if (artistAlbum.isNotBlank()) add("Album Artist" to artistAlbum)
    }

    val tags = linkedSetOf<String>().apply {
        song.genre.forEach { add(it.name.capitalizeWords()) }
        songPlugin?.topTags?.forEach { add(it.capitalizeWords()) }
    }

    val songKeys = linkedMapOf<String, Any?>(
        "Bitrate" to song.bitrate,
        "Stream Bitrate" to song.streamBitrate,
        "Format" to song.format,
        "Stream Format" to song.streamFormat,
        "MIME" to song.mime,
        "Stream MIME" to song.streamMime,
        "Sample Rate (Hz)" to song.rateHz,
        "Mode" to song.mode,
        "Size" to song.size,
        "Channels" to song.channels,
        "Catalog" to song.catalog,
        "Composer" to song.composer,
        "Publisher" to song.publisher,
        "Disc" to song.disk,
        "Disc Subtitle" to song.diskSubtitle,
        "Comment" to song.comment,
        "Language" to song.language,
        "MusicBrainz ID" to song.mbId,
        "Average Rating" to song.averageRating,
        "Rating" to song.rating,
        "ReplayGain Track" to song.replayGainTrackGain,
        "ReplayGain Peak" to song.replayGainTrackPeak,
        "Filename" to song.filename
    )

    val technicalDetails = songKeys.entries
        .filter { (_, value) ->
            value != null && value != "" && value != ERROR_FLOAT && value != ERROR_INT && value != ERROR_LONG
        }
        .map { (key, value) -> key to value.toString() }

    return SongInfoModel(
        title = name,
        subtitle = listOf(artistName, albumName).filter { it.isNotBlank() }.joinToString(" • ").ifBlank { null },
        imageUrl = songPlugin?.imageUrl?.ifBlank { song.imageUrl } ?: song.imageUrl,
        details = details,
        description = description.ifBlank { null },
        chipSections = if (tags.isNotEmpty()) listOf("Tags" to tags.toList()) else emptyList(),
        technicalDetails = technicalDetails
    )
}

@Composable
fun InfoDialogSong(song: SongUI, songPlugin: PluginSongData?, onDismissRequest: () -> Unit) {
    val model = buildSongInfoModel(song, songPlugin)
    MediaInfoDialogContainer(
        typeLabel = "Song",
        title = model.title,
        subtitle = model.subtitle,
        imageUrl = model.imageUrl,
        details = model.details,
        description = model.description,
        chipSections = model.chipSections,
        technicalDetails = model.technicalDetails,
        onDismissRequest = onDismissRequest
    )
}

@Composable
fun SongInfoInlineContent(
    song: SongUI,
    songPlugin: PluginSongData?,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val model = buildSongInfoModel(song, songPlugin)
    Surface(
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier
            .fillMaxSize()
            .clickable { onClick() }
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    model = model.imageUrl,
                    contentScale = ContentScale.Crop,
                    placeholder = painterResource(id = R.drawable.placeholder_album),
                    error = painterResource(id = R.drawable.placeholder_album),
                    contentDescription = model.title
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = model.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!model.subtitle.isNullOrBlank()) {
                        Text(
                            text = model.subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            MediaInfoBody(
                details = model.details,
                description = model.description,
                chipSections = model.chipSections,
                technicalDetails = model.technicalDetails,
                modifier = Modifier
                    .weight(1f)
                    .clickable { onClick() }
            )
        }
    }
}
