
package com.vibeey.music

import android.net.Uri
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class JamendoTrack(
    val id: String,
    val track: Track,
    val licenseUrl: String,
    val trackPageUrl: String
)

object JamendoRepository {

    private const val CLIENT_ID = "38ddb860"

    suspend fun searchTracks(query: String): List<JamendoTrack> =
        withContext(Dispatchers.IO) {

            val encodedQuery = URLEncoder.encode(query, "UTF-8")

            val endpoint =
                "https://api.jamendo.com/v3.0/tracks/" +
                "?client_id=$CLIENT_ID" +
                "&format=json" +
                "&limit=20" +
                "&namesearch=$encodedQuery" +
                "&audioformat=mp31"

            val connection =
                URL(endpoint).openConnection() as HttpURLConnection

            try {
                connection.requestMethod = "GET"
connection.setRequestProperty(
    "User-Agent",
    "VIBEEY/1.0 (Android)"
)
connection.connectTimeout = 15000
connection.readTimeout = 15000

                val responseCode = connection.responseCode

                if (responseCode !in 200..299) {
                    throw Exception("Jamendo API error: $responseCode")
                }

                val response = connection.inputStream
                    .bufferedReader()
                    .use { it.readText() }

                val json = JSONObject(response)
                val results = json.getJSONArray("results")
                if (results.length() > 0) {
                val first = results.getJSONObject(0)
                throw Exception(
        "Results: ${results.length()}, Audio: ${first.optString("audio", "MISSING").take(80)}"
    )
}

                val colors = listOf(
                    Color(0xFF51447E),
                    Color(0xFF8B526A),
                    Color(0xFF345B78),
                    Color(0xFF987044),
                    Color(0xFF426F70)
                )

                buildList {
                    for (i in 0 until results.length()) {
                        val item = results.getJSONObject(i)

                        val audioUrl = item.optString("audio")
                        if (audioUrl.isBlank() || audioUrl == "null") {
                            continue
                        }

                        val id = item.optString("id")
                        val title = item.optString("name", "Unknown title")
                        val artist = item.optString(
                            "artist_name",
                            "Unknown Artist"
                        )

                        val artwork = item.optString("image")
                        val license = item.optString("license_ccurl")
                        val trackPage = item.optString("shareurl")

                        val track = Track(
                            title = title,
                            artist = artist,
                            color = colors[i % colors.size],
                            mediaUri = Uri.parse(audioUrl),
                            albumArtUri = if (artwork.isNotBlank()) {
                                Uri.parse(artwork)
                            } else null,
                            durationMs = item.optLong("duration") * 1000L
                        )

                        add(
                            JamendoTrack(
                                id = id,
                                track = track,
                                licenseUrl = license,
                                trackPageUrl = trackPage
                            )
                        )
                    }
                }
            } finally {
                connection.disconnect()
            }
        }
}
