package com.example.data.reels

import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.ConcurrentHashMap

/**
 * Unified catalog of free, live-verified songs backing ChatVibe's Instagram-style
 * Songs, Profile Anthem, Audio Page, Reel music picker, and Story audio.
 *
 * Combines:
 *  - Dynamic real Indian songs fetched live from iTunes India & Audius (registered at runtime)
 *  - Curated always-available free audio loops as instant offline fallback
 */
data class ReelSong(
    val id: String,
    val title: String,
    val artist: String,
    val audioUrl: String,
    val durationLabel: String,
    val mood: String,
    val startColorHex: Long,
    val endColorHex: Long,
    val artworkUrl: String? = null,
    val sourceLabel: String = "Free Audio"
) {
    val label: String get() = "$title • $artist"
    val isFullTrack: Boolean get() = sourceLabel.contains("Full", ignoreCase = true) || sourceLabel.contains("Free Audio", ignoreCase = true)
    val approxDurationMs: Int get() = parseDurationLabelToMs(durationLabel)
}

/**
 * User-selected segment (15s / 20s / 30s / 45s) anywhere inside a full track.
 */
data class SongClipSelection(
    val songId: String,
    val startMs: Int = 0,
    val durationSec: Int = 30
) {
    val safeDurationSec: Int get() = durationSec.coerceIn(5, 60)
    val safeStartMs: Int get() = startMs.coerceAtLeast(0)
    val endMs: Int get() = safeStartMs + safeDurationSec * 1000
    fun formatRange(): String = "${formatMsCompact(safeStartMs)}–${formatMsCompact(endMs)} (${safeDurationSec}s)"
}

private fun formatMsCompact(ms: Int): String {
    val totalSec = (ms / 1000).coerceAtLeast(0)
    val m = totalSec / 60
    val s = totalSec % 60
    return "%d:%02d".format(m, s)
}

private fun parseDurationLabelToMs(label: String): Int {
    val parts = label.trim().split(":")
    if (parts.size == 2) {
        val m = parts[0].toIntOrNull() ?: 0
        val s = parts[1].toIntOrNull() ?: 0
        val total = (m * 60 + s) * 1000
        if (total > 0) return total
    }
    return 30_000
}

object SongCatalog {

    val allowedClipDurationsSec: List<Int> = listOf(15, 20, 30, 45)
    private const val CLIP_MARKER = "#clip="

    fun baseSongId(rawSongId: String?): String? {
        if (rawSongId.isNullOrBlank()) return null
        return rawSongId.substringBefore(CLIP_MARKER).takeIf { it.isNotBlank() }
    }

    fun encodeClipTag(songId: String, startMs: Int, durationSec: Int): String {
        val clean = baseSongId(songId) ?: songId
        return "$clean$CLIP_MARKER${startMs.coerceAtLeast(0)}:${durationSec.coerceIn(5, 60)}"
    }

    fun parseClipTag(rawSongId: String?): SongClipSelection? {
        if (rawSongId.isNullOrBlank()) return null
        val idx = rawSongId.indexOf(CLIP_MARKER)
        if (idx < 0) return null
        val baseId = rawSongId.substring(0, idx).takeIf { it.isNotBlank() } ?: return null
        val meta = rawSongId.substring(idx + CLIP_MARKER.length).split(":")
        val startMs = meta.getOrNull(0)?.toIntOrNull()?.coerceAtLeast(0) ?: 0
        val durSec = meta.getOrNull(1)?.toIntOrNull()?.coerceIn(5, 60) ?: 30
        return SongClipSelection(songId = baseId, startMs = startMs, durationSec = durSec)
    }

    fun serializeClipsMap(map: Map<String, SongClipSelection>): String {
        val obj = JSONObject()
        map.forEach { (id, clip) ->
            val clean = baseSongId(id) ?: return@forEach
            obj.put(
                clean,
                JSONObject().apply {
                    put("startMs", clip.safeStartMs)
                    put("durationSec", clip.safeDurationSec)
                }
            )
        }
        return obj.toString()
    }

    fun deserializeClipsMap(rawJson: String?): Map<String, SongClipSelection> {
        if (rawJson.isNullOrBlank()) return emptyMap()
        return runCatching {
            val obj = JSONObject(rawJson)
            val result = mutableMapOf<String, SongClipSelection>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val id = keys.next()
                val item = obj.optJSONObject(id) ?: continue
                result[id] = SongClipSelection(
                    songId = id,
                    startMs = item.optInt("startMs", 0).coerceAtLeast(0),
                    durationSec = item.optInt("durationSec", 30).coerceIn(5, 60)
                )
            }
            result
        }.getOrDefault(emptyMap())
    }

    private val dynamicSongs = ConcurrentHashMap<String, ReelSong>()

    val songs: List<ReelSong> = listOf(
        ReelSong(
            id = "song_neon_nights",
            title = "Neon Nights (Desi Mix)",
            artist = "Aarav Beats",
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3",
            durationLabel = "6:12",
            mood = "Electronic",
            startColorHex = 0xFF7C3AED,
            endColorHex = 0xFFEC4899,
            sourceLabel = "Full Track • Free"
        ),
        ReelSong(
            id = "song_golden_horizon",
            title = "Golden Horizon Lo-Fi",
            artist = "Ananya Lo-Fi",
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3",
            durationLabel = "7:05",
            mood = "Chill Lo-Fi",
            startColorHex = 0xFFF59E0B,
            endColorHex = 0xFFEF4444,
            sourceLabel = "Full Track • Free"
        ),
        ReelSong(
            id = "song_happy_pulse",
            title = "Happy Pulse",
            artist = "Kabir Vibe",
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-3.mp3",
            durationLabel = "5:44",
            mood = "Upbeat",
            startColorHex = 0xFF10B981,
            endColorHex = 0xFF06B6D4,
            sourceLabel = "Full Track • Free"
        ),
        ReelSong(
            id = "song_midnight_cruiser",
            title = "Midnight Cruiser",
            artist = "Rohan Synth",
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-4.mp3",
            durationLabel = "5:02",
            mood = "Synthwave",
            startColorHex = 0xFF3B82F6,
            endColorHex = 0xFF6366F1,
            sourceLabel = "Full Track • Free"
        ),
        ReelSong(
            id = "song_chill_trap",
            title = "Velvet Drop",
            artist = "Meera Moods",
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-5.mp3",
            durationLabel = "5:53",
            mood = "Trending",
            startColorHex = 0xFF8B5CF6,
            endColorHex = 0xFF06B6D4,
            sourceLabel = "Full Track • Free"
        ),
        ReelSong(
            id = "song_mountain_echo",
            title = "Mountain Echo",
            artist = "Vikram Acoustic",
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-6.mp3",
            durationLabel = "4:39",
            mood = "Acoustic",
            startColorHex = 0xFF059669,
            endColorHex = 0xFF84CC16,
            sourceLabel = "Full Track • Free"
        ),
        ReelSong(
            id = "song_turbo_bass",
            title = "Turbo Bass",
            artist = "Dev Remix",
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-7.mp3",
            durationLabel = "7:00",
            mood = "Bass Boost",
            startColorHex = 0xFFDC2626,
            endColorHex = 0xFFF97316,
            sourceLabel = "Full Track • Free"
        ),
        ReelSong(
            id = "song_city_lights",
            title = "City Lights",
            artist = "Riya Studio",
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-8.mp3",
            durationLabel = "5:25",
            mood = "Instrumental",
            startColorHex = 0xFF0EA5E9,
            endColorHex = 0xFF8B5CF6,
            sourceLabel = "Full Track • Free"
        ),
        ReelSong(
            id = "song_rising_vibe",
            title = "Rising Vibe",
            artist = "Arjun Indie",
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-9.mp3",
            durationLabel = "6:29",
            mood = "Indie",
            startColorHex = 0xFFD946EF,
            endColorHex = 0xFF6366F1,
            sourceLabel = "Full Track • Free"
        ),
        ReelSong(
            id = "song_forest_breeze",
            title = "Forest Breeze",
            artist = "Studio Loop",
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-10.mp3",
            durationLabel = "8:47",
            mood = "Ambient",
            startColorHex = 0xFF14B8A6,
            endColorHex = 0xFF0EA5E9,
            sourceLabel = "Full Track • Free"
        ),
        ReelSong(
            id = "song_epic_dawn",
            title = "Epic Dawn",
            artist = "Cinema Spark",
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-11.mp3",
            durationLabel = "8:54",
            mood = "Cinematic",
            startColorHex = 0xFFF43F5E,
            endColorHex = 0xFFF59E0B,
            sourceLabel = "Full Track • Free"
        ),
        ReelSong(
            id = "song_dream_synth",
            title = "Dream Synth",
            artist = "Art Motion",
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-12.mp3",
            durationLabel = "7:40",
            mood = "Dreamy",
            startColorHex = 0xFF4F46E5,
            endColorHex = 0xFFEC4899,
            sourceLabel = "Full Track • Free"
        )
    )

    val allSongs: List<ReelSong>
        get() = dynamicSongs.values.toList() + songs

    fun registerDynamicSong(song: ReelSong) {
        dynamicSongs[song.id] = song
    }

    fun registerDynamicSongs(list: List<ReelSong>) {
        list.forEach { dynamicSongs[it.id] = it }
    }

    fun byId(songId: String?): ReelSong? {
        val cleanId = baseSongId(songId) ?: return null
        return dynamicSongs[cleanId] ?: songs.firstOrNull { it.id == cleanId }
    }

    fun findByMusicLabel(musicLabel: String): ReelSong {
        val clean = musicLabel.trim().lowercase()
        if (clean.isNotEmpty()) {
            dynamicSongs.values.firstOrNull { song ->
                clean == song.id.lowercase() ||
                    clean.contains(song.title.lowercase()) ||
                    (song.title.length >= 4 && clean.startsWith(song.title.lowercase()))
            }?.let { return it }

            songs.firstOrNull { song ->
                clean.contains(song.title.lowercase()) ||
                    clean.contains(song.artist.lowercase()) ||
                    clean == song.id.lowercase()
            }?.let { return it }
        }
        return songs.first()
    }

    /** Serializes a single song into JSON so saved/profile Indian songs persist across restarts. */
    fun toJson(song: ReelSong): String = JSONObject().apply {
        put("id", song.id)
        put("title", song.title)
        put("artist", song.artist)
        put("audioUrl", song.audioUrl)
        put("durationLabel", song.durationLabel)
        put("mood", song.mood)
        put("startColorHex", song.startColorHex)
        put("endColorHex", song.endColorHex)
        put("artworkUrl", song.artworkUrl ?: "")
        put("sourceLabel", song.sourceLabel)
    }.toString()

    fun serializeList(list: Collection<ReelSong>): String {
        val arr = JSONArray()
        list.forEach { arr.put(JSONObject(toJson(it))) }
        return arr.toString()
    }

    fun restoreFromJson(rawJson: String?) {
        if (rawJson.isNullOrBlank()) return
        runCatching {
            val arr = JSONArray(rawJson)
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val id = obj.optString("id").takeIf { it.isNotBlank() } ?: continue
                val audioUrl = obj.optString("audioUrl").takeIf { it.startsWith("https://") } ?: continue
                dynamicSongs[id] = ReelSong(
                    id = id,
                    title = obj.optString("title"),
                    artist = obj.optString("artist"),
                    audioUrl = audioUrl,
                    durationLabel = obj.optString("durationLabel", "0:30"),
                    mood = obj.optString("mood", "Indian"),
                    startColorHex = obj.optLong("startColorHex", 0xFF7C3AED),
                    endColorHex = obj.optLong("endColorHex", 0xFFEC4899),
                    artworkUrl = obj.optString("artworkUrl").takeIf { it.startsWith("https://") },
                    sourceLabel = obj.optString("sourceLabel", "Free Audio")
                )
            }
        }
    }
}
