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

import androidx.compose.runtime.Composable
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

@Composable
fun InfoDialogSong(song: SongUI, songPlugin: PluginSongData?, onDismissRequest: () -> Unit) {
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

    MediaInfoDialogContainer(
        typeLabel = "Song",
        title = name,
        subtitle = listOf(artistName, albumName).filter { it.isNotBlank() }.joinToString(" • ").ifBlank { null },
        imageUrl = songPlugin?.imageUrl?.ifBlank { song.imageUrl } ?: song.imageUrl,
        details = details,
        description = description.ifBlank { null },
        chipSections = if (tags.isNotEmpty()) listOf("Tags" to tags.toList()) else emptyList(),
        technicalDetails = technicalDetails,
        onDismissRequest = onDismissRequest
    )
}
