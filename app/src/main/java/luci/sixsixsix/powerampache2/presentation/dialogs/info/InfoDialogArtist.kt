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
import luci.sixsixsix.powerampache2.domain.models.Artist
import luci.sixsixsix.powerampache2.domain.plugin.info.PluginArtistData

@Composable
fun InfoDialogArtist(artist: Artist, artistPlugin: PluginArtistData?, onDismissRequest: () -> Unit) {
    val name = artistPlugin?.artistName?.ifBlank { artist.name } ?: artist.name
    val description = artistPlugin?.description?.ifBlank {
        artistPlugin.shortDescription.ifBlank { artist.summary }
    } ?: artist.summary ?: ""
    val playCount = artistPlugin?.playCount ?: 0
    val listeners = artistPlugin?.listeners ?: 0

    val details = buildList {
        if (artist.albumCount > 0) add("Album Count" to artist.albumCount.toString())
        if (artist.songCount > 0) add("Song Count" to artist.songCount.toString())
        if (playCount > 0) add("Play Count" to playCount.toString())
        if (listeners > 0) add("Listeners" to listeners.toString())
        if (artist.yearFormed > 0) add("Year Formed" to artist.yearFormed.toString())
        if (artist.placeFormed?.isNotBlank() == true && artist.placeFormed != "null") {
            add("Place Formed" to artist.placeFormed.orEmpty())
        }
        if (artistPlugin?.language?.isNotBlank() == true) {
            add("Language" to artistPlugin.language)
        }
        if (artistPlugin?.onTour == "1") {
            add("Currently On Tour" to "Yes")
        }
    }

    val tags = linkedSetOf<String>().apply {
        artist.genre.forEach { add(it.name.capitalizeWords()) }
        artistPlugin?.tags?.forEach { add(it.capitalizeWords()) }
    }

    val chipSections = buildList {
        if (tags.isNotEmpty()) add("Tags" to tags.toList())
        val similar = artistPlugin?.similar?.map { it.name }.orEmpty()
        if (similar.isNotEmpty()) add("Similar" to similar)
    }

    MediaInfoDialogContainer(
        typeLabel = "Artist",
        title = name,
        subtitle = artist.placeFormed?.takeIf { it.isNotBlank() && it != "null" },
        imageUrl = artistPlugin?.imageUrl?.ifBlank { artist.artUrl } ?: artist.artUrl,
        details = details,
        description = description.ifBlank { null },
        chipSections = chipSections,
        onDismissRequest = onDismissRequest
    )
}
