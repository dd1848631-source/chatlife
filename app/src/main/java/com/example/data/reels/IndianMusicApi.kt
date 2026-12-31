package com.example.data.reels

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Locale
import kotlin.math.abs
import kotlin.random.Random

enum class MusicSourceFilter(val label: String) {
    ALL("All Free"),
    FULL_TRACKS("Full Tracks"),
    OFFICIAL_CLIPS("Official Clips")
}

data class IndianCategory(
    val id: String,
    val label: String,
    val query: String,
    val sourceFilter: MusicSourceFilter = MusicSourceFilter.ALL
)

/**
 * Fetches real, free, unlimited Indian songs & Indian music video reels using:
 *  - Official Apple iTunes Search API (`country=IN`) — zero API key, unencrypted AAC/M4V
 *    previews with HD 600x600 album art across Bollywood, Punjabi, South, Bhojpuri, Bhakti, etc.
 *  - Official Audius Discovery API (`https://api.audius.co`) — zero API key, full-length
 *    free streaming audio tracks uploaded by independent & desi remix creators.
 */
object IndianMusicApi {

    private const val USER_AGENT = "ChatVibe/1.0"

    val songCategories: List<IndianCategory> = listOf(
        IndianCategory("trending", "Trending", "arijit singh bollywood hits"),
        IndianCategory("full_hindi", "Full Songs", "hindi bollywood remix", MusicSourceFilter.FULL_TRACKS),
        IndianCategory("bollywood", "Bollywood", "bollywood superhit hindi"),
        IndianCategory("punjabi", "Punjabi", "karan aujla diljit dosanjh punjabi"),
        IndianCategory("romantic", "Romantic", "hindi romantic love songs"),
        IndianCategory("south", "South Hits", "anirudh tamil telugu hits"),
        IndianCategory("bhojpuri", "Bhojpuri", "khesari lal pawan singh bhojpuri"),
        IndianCategory("retro90s", "90s Retro", "kumar sanu alka yagnik 90s hindi"),
        IndianCategory("lofi", "Lo-Fi", "hindi lofi chill slow reverb"),
        IndianCategory("party", "Party DJ", "indian party dance dj hits"),
        IndianCategory("bhakti", "Bhakti", "hanuman chalisa shiv bhajan hindi")
    )

    val reelCategories: List<IndianCategory> = listOf(
        IndianCategory("trending", "Trending", "bollywood music video"),
        IndianCategory("bollywood", "Bollywood", "arijit singh video"),
        IndianCategory("punjabi", "Punjabi", "diljit dosanjh punjabi video"),
        IndianCategory("romantic", "Romantic", "hindi love song video"),
        IndianCategory("south", "South", "tamil telugu video song"),
        IndianCategory("party", "Party", "badshah honey singh video"),
        IndianCategory("bhojpuri", "Bhojpuri", "bhojpuri video song"),
        IndianCategory("retro90s", "90s", "90s bollywood video"),
        IndianCategory("bhakti", "Bhakti", "hindi bhajan devotional video")
    )

    private val reelQueryVariants: Map<String, List<String>> = mapOf(
        "trending" to listOf(
            "bollywood music video",
            "latest hindi video song",
            "indian viral song video",
            "new punjabi video song",
            "arijit singh official video",
            "shreya ghoshal hindi video",
            "jubin nautiyal video song",
            "desi hip hop india video"
        ),
        "bollywood" to listOf(
            "arijit singh video",
            "bollywood superhit video",
            "pritam hindi video song",
            "atif aslam video song",
            "vishal mishra hindi video"
        ),
        "punjabi" to listOf(
            "diljit dosanjh punjabi video",
            "karan aujla video song",
            "sidhu moose wala video",
            "ap dhillon punjabi video",
            "shubh punjabi video song"
        ),
        "romantic" to listOf(
            "hindi love song video",
            "romantic bollywood video",
            "darshan raval video song",
            "armaan malik hindi video",
            "sad romantic hindi video"
        ),
        "south" to listOf(
            "tamil telugu video song",
            "anirudh ravichander video",
            "ar rahman tamil video",
            "telugu mass video song",
            "malayalam hit video song"
        ),
        "party" to listOf(
            "badshah honey singh video",
            "bollywood dance party video",
            "indian dj remix video",
            "neha kakkar party video",
            "guru randhawa video song"
        ),
        "bhojpuri" to listOf(
            "bhojpuri video song",
            "khesari lal yadav video",
            "pawan singh bhojpuri video",
            "bhojpuri hit dance video"
        ),
        "retro90s" to listOf(
            "90s bollywood video",
            "kumar sanu video song",
            "udit narayan 90s video",
            "alka yagnik evergreen video"
        ),
        "bhakti" to listOf(
            "hindi bhajan devotional video",
            "shiv tandav bhajan video",
            "hanuman chalisa video",
            "krishna bhajan hindi video"
        )
    )

    private val palettePairs: List<Pair<Long, Long>> = listOf(
        0xFFE11D48L to 0xFFF97316L,
        0xFF7C3AEDL to 0xFFEC4899L,
        0xFF0EA5E9L to 0xFF6366F1L,
        0xFF10B981L to 0xFF06B6D4L,
        0xFFF59E0BL to 0xFFEF4444L,
        0xFF8B5CF6L to 0xFF14B8A6L,
        0xFFD946EFL to 0xFF3B82F6L,
        0xFFDC2626L to 0xFFF59E0BL
    )

    private val fontRotation = listOf(
        "poppins", "outfit", "plus_jakarta_sans", "playfair_display", "space_grotesk", "comfortaa", "inter"
    )

    suspend fun searchIndianSongs(
        query: String,
        source: MusicSourceFilter = MusicSourceFilter.ALL,
        limit: Int = 24
    ): List<ReelSong> = coroutineScope {
        val cleanQuery = query.trim().ifBlank { "bollywood trending hindi" }
        val fetchItunes = source != MusicSourceFilter.FULL_TRACKS
        val fetchAudius = source != MusicSourceFilter.OFFICIAL_CLIPS

        val itunesDeferred = if (fetchItunes) {
            async(Dispatchers.IO) { fetchItunesSongs(cleanQuery, limit = if (fetchAudius) (limit * 2) / 3 else limit) }
        } else null

        val audiusDeferred = if (fetchAudius) {
            async(Dispatchers.IO) { fetchAudiusSongs(cleanQuery, limit = if (fetchItunes) (limit / 2).coerceAtLeast(10) else limit) }
        } else null

        val itunesList = runCatching { itunesDeferred?.await().orEmpty() }.getOrDefault(emptyList())
        var audiusList = runCatching { audiusDeferred?.await().orEmpty() }.getOrDefault(emptyList())

        // If user asked for Full Tracks but the niche query returned zero Audius matches, fall back to iTunes clips
        val fallbackItunes = if (source == MusicSourceFilter.FULL_TRACKS && audiusList.isEmpty()) {
            runCatching { withContext(Dispatchers.IO) { fetchItunesSongs(cleanQuery, limit = limit) } }
                .getOrDefault(emptyList())
        } else {
            emptyList()
        }

        // Prioritize FULL tracks first so users can cut any 15s–45s part from the middle
        val merged = when (source) {
            MusicSourceFilter.FULL_TRACKS -> audiusList.ifEmpty { fallbackItunes }
            MusicSourceFilter.OFFICIAL_CLIPS -> itunesList
            MusicSourceFilter.ALL -> {
                if (audiusList.isNotEmpty() && itunesList.isNotEmpty()) {
                    buildList {
                        // Put full-length tracks first so users get full songs upfront
                        addAll(audiusList)
                        addAll(itunesList)
                    }
                } else {
                    audiusList + itunesList
                }
            }
        }.distinctBy { it.id }

        if (merged.isNotEmpty()) {
            SongCatalog.registerDynamicSongs(merged)
        }
        merged
    }

    suspend fun fetchIndianVideoReels(
        category: IndianCategory,
        limit: Int = 20,
        sessionSeed: Long = System.currentTimeMillis(),
        refreshToken: Int = 0,
        bypassFreshCache: Boolean = false
    ): List<AutoReelsCatalog.AutoReelTemplate> = coroutineScope {
        val rng = Random(sessionSeed xor (refreshToken.toLong() * 0x517CC1B727220A95L))
        val variants = reelQueryVariants[category.id].orEmpty().ifEmpty { listOf(category.query) }
        val shuffledQueries = variants.shuffled(rng)
        // Fetch 2 different Indian queries for variety on normal networks, 1 on slow networks or Data Saver mode
        val queryCount = if (category.id == "trending" && !NetworkMonitor.isSlowNetwork() && !ReelVideoCacheManager.isDataSaverEnabled) 2 else 1
        val chosenQueries = shuffledQueries.take(queryCount)
        val perQueryLimit = if (ReelVideoCacheManager.isDataSaverEnabled) limit.coerceAtMost(10)
        else if (queryCount == 2) (limit / 2 + 4).coerceAtLeast(10) else limit

        val deferredLists = chosenQueries.mapIndexed { idx, q ->
            val offset = if (refreshToken == 0 && idx == 0) {
                rng.nextInt(0, 4) * 4
            } else {
                rng.nextInt(0, 6) * 5
            }
            async(Dispatchers.IO) {
                fetchIndianVideoReelsForQuery(
                    category = category,
                    query = q,
                    limit = perQueryLimit,
                    offset = offset,
                    bypassFreshCache = bypassFreshCache
                )
            }
        }

        val combined = deferredLists
            .flatMap { runCatching { it.await() }.getOrDefault(emptyList()) }
            .distinctBy { it.key }
            .shuffled(rng)

        // If offset returned empty results (rare niche query), retry once at offset 0
        val finalResults = if (combined.isEmpty()) {
            withContext(Dispatchers.IO) {
                fetchIndianVideoReelsForQuery(
                    category = category,
                    query = category.query,
                    limit = limit,
                    offset = 0,
                    bypassFreshCache = false
                )
            }.shuffled(rng)
        } else {
            combined
        }

        finalResults
    }

    private fun fetchIndianVideoReelsForQuery(
        category: IndianCategory,
        query: String,
        limit: Int,
        offset: Int,
        bypassFreshCache: Boolean
    ): List<AutoReelsCatalog.AutoReelTemplate> {
        val encoded = URLEncoder.encode(query, "UTF-8")
        val url = "https://itunes.apple.com/search?country=IN&media=musicVideo&entity=musicVideo&limit=$limit&offset=$offset&term=$encoded"
        val body = httpGet(url, bypassFreshCache = bypassFreshCache) ?: return emptyList()
        val json = runCatching { JSONObject(body) }.getOrNull() ?: return emptyList()
        val results = json.optJSONArray("results") ?: return emptyList()

        val templates = mutableListOf<AutoReelsCatalog.AutoReelTemplate>()
        val dynamicSongs = mutableListOf<ReelSong>()

        for (i in 0 until results.length()) {
            val item = results.optJSONObject(i) ?: continue
            val trackId = item.optLong("trackId", 0L)
            val previewUrl = item.optString("previewUrl").trim()
            if (trackId == 0L || !previewUrl.startsWith("https://")) continue

            val trackName = item.optString("trackName").trim()
            val artistName = item.optString("artistName").trim().ifBlank { "Indian Artist" }
            if (trackName.isBlank()) continue

            val primaryArtist = artistName.split(",", "&", "feat.", "Feat.")
                .firstOrNull()?.trim()?.ifBlank { artistName } ?: artistName
            val usernameHandle = primaryArtist
                .lowercase(Locale.US)
                .replace(Regex("[^a-z0-9]+"), ".")
                .trim('.')
                .take(20)
                .ifBlank { "indian.music" }

            val rawArt = item.optString("artworkUrl100").trim()
            val artSize = if (NetworkMonitor.isSlowNetwork()) "300x300bb" else "600x600bb"
            val hdArt = rawArt.takeIf { it.startsWith("https://") }
                ?.replace("100x100bb", artSize)

            val durationMs = item.optLong("trackTimeMillis", 30_000L).coerceAtLeast(15_000L)
            val palette = palettePairs[abs(trackId.hashCode()) % palettePairs.size]
            val songId = "in_mv_song_$trackId"
            val song = ReelSong(
                id = songId,
                title = trackName,
                artist = primaryArtist,
                audioUrl = previewUrl,
                durationLabel = formatSecondsLabel((durationMs / 1000L).toInt().coerceAtMost(30)),
                mood = category.label,
                startColorHex = palette.first,
                endColorHex = palette.second,
                artworkUrl = hdArt,
                sourceLabel = "Indian Reel Audio • iTunes IN"
            )
            dynamicSongs.add(song)

            val caption = when (category.id) {
                "punjabi" -> "$trackName • $primaryArtist 🔥 Punjabi vibes only 🎶"
                "romantic" -> "$trackName • $primaryArtist ❤️ Dil ko chhoo jaane wala gaana ✨"
                "bhojpuri" -> "$trackName • $primaryArtist 💃 Full desi tadka & swag 🔥"
                "south" -> "$trackName • $primaryArtist ⚡ South blockbuster energy 🎬"
                "retro90s" -> "$trackName • $primaryArtist 📻 Evergreen 90s nostalgia ✨"
                "bhakti" -> "$trackName • $primaryArtist 🙏 Har Har Mahadev / Jai Shree Ram ✨"
                "party" -> "$trackName • $primaryArtist 🎉 Volume full karo! Dance mode ON 🔊"
                else -> "$trackName • $primaryArtist 🇮🇳 Trending Indian Reel 🔥🎶"
            }

            templates.add(
                AutoReelsCatalog.AutoReelTemplate(
                    key = "in_${category.id}_$trackId",
                    videoUrl = previewUrl,
                    creatorName = primaryArtist,
                    creatorUsername = usernameHandle,
                    creatorBio = "Official Indian Music Reel • ${category.label} 🇮🇳🎶",
                    baseFollowers = 120_000 + (abs(trackId.hashCode()) % 900_000),
                    captionEn = caption,
                    captionHi = caption,
                    songId = songId,
                    musicLabel = "$trackName • $primaryArtist",
                    fontStyleId = fontRotation[i % fontRotation.size],
                    baseLikes = 12_400 + (abs((trackId * 7).hashCode()) % 180_000),
                    artworkUrl = hdArt,
                    category = category.label
                )
            )
        }

        if (dynamicSongs.isNotEmpty()) {
            SongCatalog.registerDynamicSongs(dynamicSongs)
        }
        return templates
    }

    private fun fetchItunesSongs(query: String, limit: Int): List<ReelSong> {
        val encoded = URLEncoder.encode(query, "UTF-8")
        val url = "https://itunes.apple.com/search?country=IN&media=music&entity=song&limit=$limit&term=$encoded"
        val body = httpGet(url) ?: return emptyList()
        val json = runCatching { JSONObject(body) }.getOrNull() ?: return emptyList()
        val results = json.optJSONArray("results") ?: return emptyList()

        val list = mutableListOf<ReelSong>()
        for (i in 0 until results.length()) {
            val item = results.optJSONObject(i) ?: continue
            val trackId = item.optLong("trackId", 0L)
            val previewUrl = item.optString("previewUrl").trim()
            if (trackId == 0L || !previewUrl.startsWith("https://")) continue

            val title = item.optString("trackName").trim()
            val artist = item.optString("artistName").trim().ifBlank { "Indian Artist" }
            if (title.isBlank()) continue

            val genre = item.optString("primaryGenreName").ifBlank { "Indian" }
            val artSize = if (NetworkMonitor.isSlowNetwork()) "300x300bb" else "600x600bb"
            val art = item.optString("artworkUrl100").trim()
                .takeIf { it.startsWith("https://") }
                ?.replace("100x100bb", artSize)
            val palette = palettePairs[abs(trackId.hashCode()) % palettePairs.size]

            list.add(
                ReelSong(
                    id = "itunes_$trackId",
                    title = title,
                    artist = artist,
                    audioUrl = previewUrl,
                    durationLabel = "0:30",
                    mood = genre,
                    startColorHex = palette.first,
                    endColorHex = palette.second,
                    artworkUrl = art,
                    sourceLabel = "Preview • iTunes IN"
                )
            )
        }
        return list
    }

    private fun fetchAudiusSongs(query: String, limit: Int): List<ReelSong> {
        val encoded = URLEncoder.encode(query, "UTF-8")
        val url = "https://api.audius.co/v1/tracks/search?query=$encoded&app_name=chatvibe"
        val body = httpGet(url) ?: return emptyList()
        val json = runCatching { JSONObject(body) }.getOrNull() ?: return emptyList()
        val data = json.optJSONArray("data") ?: return emptyList()

        val list = mutableListOf<ReelSong>()
        for (i in 0 until data.length()) {
            if (list.size >= limit) break
            val item = data.optJSONObject(i) ?: continue
            val id = item.optString("id").trim()
            if (id.isEmpty()) continue
            val title = item.optString("title").trim()
            if (title.isBlank()) continue
            val userObj = item.optJSONObject("user")
            val artist = userObj?.optString("name")?.trim()?.ifBlank { "Audius Artist" } ?: "Audius Artist"
            val durationSec = item.optInt("duration", 0)
            if (durationSec in 1..15) continue

            val artworkObj = item.optJSONObject("artwork")
            val art = if (NetworkMonitor.isSlowNetwork()) {
                (artworkObj?.optString("150x150")?.takeIf { it.startsWith("https://") })
                    ?: (artworkObj?.optString("480x480")?.takeIf { it.startsWith("https://") })
            } else {
                (artworkObj?.optString("480x480")?.takeIf { it.startsWith("https://") })
                    ?: (artworkObj?.optString("150x150")?.takeIf { it.startsWith("https://") })
            }

            val mood = item.optString("mood").takeIf { it.isNotBlank() && it != "null" }
                ?: item.optString("genre").takeIf { it.isNotBlank() && it != "null" }
                ?: "Full Track"
            val palette = palettePairs[abs(id.hashCode()) % palettePairs.size]

            list.add(
                ReelSong(
                    id = "audius_$id",
                    title = title,
                    artist = artist,
                    audioUrl = "https://api.audius.co/v1/tracks/$id/stream?app_name=chatvibe",
                    durationLabel = if (durationSec > 0) formatSecondsLabel(durationSec) else "Full",
                    mood = mood,
                    startColorHex = palette.first,
                    endColorHex = palette.second,
                    artworkUrl = art,
                    sourceLabel = "Full Track • Free"
                )
            )
        }
        return list
    }

    private fun httpGet(urlString: String, bypassFreshCache: Boolean = false): String? {
        if (!bypassFreshCache) {
            ApiResponseCache.getFresh(urlString)?.let { return it }
        }
        if (!NetworkMonitor.isConnected()) {
            return ApiResponseCache.getAny(urlString)
        }
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 5_000
                readTimeout = 6_000
                instanceFollowRedirects = true
                setRequestProperty("Accept", "application/json")
                setRequestProperty("User-Agent", USER_AGENT)
            }
            if (conn.responseCode in 200..299) {
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                if (body.isNotBlank()) {
                    ApiResponseCache.put(urlString, body)
                    body
                } else {
                    ApiResponseCache.getAny(urlString)
                }
            } else {
                ApiResponseCache.getAny(urlString)
            }
        } catch (_: Exception) {
            ApiResponseCache.getAny(urlString)
        } finally {
            conn?.disconnect()
        }
    }

    private fun formatSecondsLabel(totalSec: Int): String {
        val safe = totalSec.coerceAtLeast(0)
        val m = safe / 60
        val s = safe % 60
        return String.format(Locale.US, "%d:%02d", m, s)
    }
}
