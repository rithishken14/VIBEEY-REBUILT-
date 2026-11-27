
package com.vibeey.music

import android.content.ContentUris
import android.content.Context
import android.net.Uri
import android.provider.MediaStore
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

suspend fun scanDeviceMusic(context: Context): List<Track> =
    withContext(Dispatchers.IO) {

        val tracks = mutableListOf<Track>()

        val collection =
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI

        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.ALBUM_ID
        )

        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0"

        val sortOrder =
            "${MediaStore.Audio.Media.TITLE} COLLATE NOCASE ASC"

        val colors = listOf(
            Color(0xFF51447E),
            Color(0xFF8B526A),
            Color(0xFF345B78),
            Color(0xFF987044),
            Color(0xFF426F70)
        )

        context.contentResolver.query(
            collection,
            projection,
            selection,
            null,
            sortOrder
        )?.use { cursor ->

            val idColumn =
                cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)

            val titleColumn =
                cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)

            val artistColumn =
                cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)

            val durationColumn =
                cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)

            val albumIdColumn =
                cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)

            while (cursor.moveToNext()) {
                val id = cursor.getLong(idColumn)
                val title = cursor.getString(titleColumn)
                    ?: "Unknown title"

                val artist = cursor.getString(artistColumn)
                    ?.takeIf { it != "<unknown>" }
                    ?: "Unknown Artist"

                val duration = cursor.getLong(durationColumn)
                val albumId = cursor.getLong(albumIdColumn)

                val songUri: Uri =
                    ContentUris.withAppendedId(collection, id)

                val artworkUri: Uri? =
                    if (albumId > 0L) {
                        Uri.parse(
                            "content://media/external/audio/albumart/$albumId"
                        )
                    } else {
                        null
                    }

                tracks.add(
                    Track(
                        title = title,
                        artist = artist,
                        color = colors[tracks.size % colors.size],
                        mediaUri = songUri,
                        albumArtUri = artworkUri,
                        durationMs = duration
                    )
                )
            }
        }

        tracks
    }
