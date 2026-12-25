package com.example.data.reels

/**
 * Curated catalog of free, live-verified HTTPS MP3 audio tracks (HTTP 200 audio/mpeg)
 * powering ChatVibe's Instagram-style Songs, Profile Anthem, Audio Page, and Reel music picker.
 */
data class ReelSong(
    val id: String,
    val title: String,
    val artist: String,
    val audioUrl: String,
    val durationLabel: String,
    val mood: String,
    val startColorHex: Long,
    val endColorHex: Long
) {
    val label: String get() = "$title • $artist"
}

object SongCatalog {

    val songs: List<ReelSong> = listOf(
        ReelSong(
            id = "song_neon_nights",
            title = "Neon Nights",
            artist = "Aarav Beats",
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3",
            durationLabel = "6:12",
            mood = "Electronic",
            startColorHex = 0xFF7C3AED,
            endColorHex = 0xFFEC4899
        ),
        ReelSong(
            id = "song_golden_horizon",
            title = "Golden Horizon",
            artist = "Ananya Lo-Fi",
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3",
            durationLabel = "7:05",
            mood = "Chill Lo-Fi",
            startColorHex = 0xFFF59E0B,
            endColorHex = 0xFFEF4444
        ),
        ReelSong(
            id = "song_happy_pulse",
            title = "Happy Pulse",
            artist = "Kabir Vibe",
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-3.mp3",
            durationLabel = "5:44",
            mood = "Upbeat",
            startColorHex = 0xFF10B981,
            endColorHex = 0xFF06B6D4
        ),
        ReelSong(
            id = "song_midnight_cruiser",
            title = "Midnight Cruiser",
            artist = "Rohan Synth",
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-4.mp3",
            durationLabel = "5:02",
            mood = "Synthwave",
            startColorHex = 0xFF3B82F6,
            endColorHex = 0xFF6366F1
        ),
        ReelSong(
            id = "song_chill_trap",
            title = "Velvet Drop",
            artist = "Meera Moods",
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-5.mp3",
            durationLabel = "5:53",
            mood = "Trending",
            startColorHex = 0xFF8B5CF6,
            endColorHex = 0xFF06B6D4
        ),
        ReelSong(
            id = "song_mountain_echo",
            title = "Mountain Echo",
            artist = "Vikram Acoustic",
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-6.mp3",
            durationLabel = "4:39",
            mood = "Acoustic",
            startColorHex = 0xFF059669,
            endColorHex = 0xFF84CC16
        ),
        ReelSong(
            id = "song_turbo_bass",
            title = "Turbo Bass",
            artist = "Dev Remix",
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-7.mp3",
            durationLabel = "7:00",
            mood = "Bass Boost",
            startColorHex = 0xFFDC2626,
            endColorHex = 0xFFF97316
        ),
        ReelSong(
            id = "song_city_lights",
            title = "City Lights",
            artist = "Riya Studio",
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-8.mp3",
            durationLabel = "5:25",
            mood = "Instrumental",
            startColorHex = 0xFF0EA5E9,
            endColorHex = 0xFF8B5CF6
        ),
        ReelSong(
            id = "song_rising_vibe",
            title = "Rising Vibe",
            artist = "Arjun Indie",
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-9.mp3",
            durationLabel = "6:29",
            mood = "Indie",
            startColorHex = 0xFFD946EF,
            endColorHex = 0xFF6366F1
        ),
        ReelSong(
            id = "song_forest_breeze",
            title = "Forest Breeze",
            artist = "Studio Loop",
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-10.mp3",
            durationLabel = "8:47",
            mood = "Ambient",
            startColorHex = 0xFF14B8A6,
            endColorHex = 0xFF0EA5E9
        ),
        ReelSong(
            id = "song_epic_dawn",
            title = "Epic Dawn",
            artist = "Cinema Spark",
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-11.mp3",
            durationLabel = "8:54",
            mood = "Cinematic",
            startColorHex = 0xFFF43F5E,
            endColorHex = 0xFFF59E0B
        ),
        ReelSong(
            id = "song_dream_synth",
            title = "Dream Synth",
            artist = "Art Motion",
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-12.mp3",
            durationLabel = "7:40",
            mood = "Dreamy",
            startColorHex = 0xFF4F46E5,
            endColorHex = 0xFFEC4899
        )
    )

    fun byId(songId: String?): ReelSong? {
        if (songId.isNullOrBlank()) return null
        return songs.firstOrNull { it.id == songId }
    }

    fun findByMusicLabel(musicLabel: String): ReelSong {
        val clean = musicLabel.trim().lowercase()
        if (clean.isNotEmpty()) {
            songs.firstOrNull { song ->
                clean.contains(song.title.lowercase()) ||
                    clean.contains(song.artist.lowercase()) ||
                    clean == song.id.lowercase()
            }?.let { return it }
        }
        return songs.first()
    }
}
