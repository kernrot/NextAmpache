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
import luci.sixsixsix.powerampache2.domain.models.Album
import luci.sixsixsix.powerampache2.domain.models.totalTime
import luci.sixsixsix.powerampache2.domain.plugin.info.PluginAlbumData
import luci.sixsixsix.powerampache2.domain.plugin.info.totalTime

@Composable
fun InfoDialogAlbum(album: Album, albumPlugin: PluginAlbumData?, onDismissRequest: () -> Unit) {
    val name = albumPlugin?.albumName?.ifBlank { album.name } ?: album.name
    val artist = albumPlugin?.artistName?.ifBlank { album.artist.name } ?: album.artist.name
    val duration = albumPlugin?.duration?.let { dur ->
        if (dur > 0) albumPlugin.totalTime() else album.totalTime()
    } ?: album.totalTime()
    val description = albumPlugin?.description?.ifBlank { albumPlugin.shortDescription }
        ?: albumPlugin?.shortDescription
        ?: ""
    val playCount = albumPlugin?.playCount ?: 0
    val listeners = albumPlugin?.listeners ?: 0
    val rank = albumPlugin?.rank ?: 0
    val year = albumPlugin?.year?.ifBlank { album.year.toString() } ?: album.year.toString()

    val details = buildList {
        if (duration.isNotBlank()) add("Duration" to duration)
        if (year.isNotBlank() && year != "0") add("Year" to year)
        if (album.songCount > 0) add("Songs" to album.songCount.toString())
        if (album.diskCount > 0) add("Disc Count" to album.diskCount.toString())
        if (playCount > 0) add("Play Count" to playCount.toString())
        if (listeners > 0) add("Listeners" to listeners.toString())
        if (rank > 0) add("Rank" to rank.toString())
    }

    val tags = linkedSetOf<String>().apply {
        album.genre.forEach { add(it.name.capitalizeWords()) }
        albumPlugin?.tags?.forEach { add(it.capitalizeWords()) }
    }

    val chipSections = buildList {
        if (album.artists.isNotEmpty()) add("Artists" to album.artists.map { it.name })
        if (tags.isNotEmpty()) add("Tags" to tags.toList())
    }

    MediaInfoDialogContainer(
        typeLabel = "Album",
        title = name,
        subtitle = artist.ifBlank { null },
        imageUrl = albumPlugin?.imageUrl?.ifBlank { album.artUrl } ?: album.artUrl,
        details = details,
        description = description.ifBlank { null },
        chipSections = chipSections,
        onDismissRequest = onDismissRequest
    )
}
