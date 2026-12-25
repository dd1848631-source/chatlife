package com.example.data.reels

import com.example.data.model.ReelEntity
import java.util.concurrent.CopyOnWriteArrayList

/**
 * Curated catalog of live-verified HTTPS MP4 video streams plus dynamically fetched
 * real Indian Music Video Reels from Apple's official iTunes India API.
 */
object AutoReelsCatalog {

    data class AutoReelTemplate(
        val key: String,
        val videoUrl: String,
        val creatorName: String,
        val creatorUsername: String,
        val creatorBio: String,
        val baseFollowers: Int,
        val captionEn: String,
        val captionHi: String,
        val songId: String,
        val musicLabel: String,
        val fontStyleId: String,
        val baseLikes: Int,
        val artworkUrl: String? = null,
        val category: String = "Trending"
    )

    private val dynamicIndianTemplates = CopyOnWriteArrayList<AutoReelTemplate>()

    val templates: List<AutoReelTemplate> = listOf(
        AutoReelTemplate(
            key = "jellyfish",
            videoUrl = "https://test-videos.co.uk/vids/jellyfish/mp4/h264/360/Jellyfish_360_10s_1MB.mp4",
            creatorName = "Aarav Vibes",
            creatorUsername = "aarav.vibes",
            creatorBio = "Ocean visuals, neon moods & late-night beats ✨🌊",
            baseFollowers = 14800,
            captionEn = "Deep blue energy hitting different tonight 🌊✨",
            captionHi = "आज रात की नीली लहरों का वाइब कुछ अलग ही है 🌊✨",
            songId = "song_neon_nights",
            musicLabel = "Neon Nights • Aarav Beats",
            fontStyleId = "outfit",
            baseLikes = 1280
        ),
        AutoReelTemplate(
            key = "butterfly",
            videoUrl = "https://flutter.github.io/assets-for-api-docs/assets/videos/butterfly.mp4",
            creatorName = "Ananya Nature",
            creatorUsername = "ananya.escapes",
            creatorBio = "Slow mornings, macro nature & acoustic stories 🦋🌿",
            baseFollowers = 26400,
            captionEn = "Peaceful morning escape in full bloom 🦋🌼",
            captionHi = "सुबह की शांति और खिलते फूलों का खूबसूरत नज़ारा 🦋🌼",
            songId = "song_golden_horizon",
            musicLabel = "Golden Horizon Lo-Fi • Ananya Lo-Fi",
            fontStyleId = "playfair_display",
            baseLikes = 2430
        ),
        AutoReelTemplate(
            key = "flower",
            videoUrl = "https://interactive-examples.mdn.mozilla.net/media/cc0-videos/flower.mp4",
            creatorName = "Kabir Clips",
            creatorUsername = "kabir.clips",
            creatorBio = "Daily color palettes & happy clips 🌸🎶",
            baseFollowers = 9200,
            captionEn = "Fresh colors & good vibes every single day 🌸✨",
            captionHi = "हर दिन ताज़ा रंग और प्यारी वाइब्स 🌸✨",
            songId = "song_happy_pulse",
            musicLabel = "Happy Pulse • Kabir Vibe",
            fontStyleId = "poppins",
            baseLikes = 945
        ),
        AutoReelTemplate(
            key = "oceans",
            videoUrl = "https://vjs.zencdn.net/v/oceans.mp4",
            creatorName = "Rohan Horizon",
            creatorUsername = "rohan.drives",
            creatorBio = "Chasing coastlines, waves & synthwave sunsets 🌅🎧",
            baseFollowers = 31900,
            captionEn = "Open ocean, endless sky, zero stress 🌊💙",
            captionHi = "खुला समंदर, शांत आसमान, ज़ीरो टेंशन 🌊💙",
            songId = "song_midnight_cruiser",
            musicLabel = "Midnight Cruiser • Rohan Synth",
            fontStyleId = "space_grotesk",
            baseLikes = 3190
        ),
        AutoReelTemplate(
            key = "bee",
            videoUrl = "https://flutter.github.io/assets-for-api-docs/assets/videos/bee.mp4",
            creatorName = "Meera Moods",
            creatorUsername = "meera.moods",
            creatorBio = "Tiny details, lo-fi drops & cozy reels 🎧🍯",
            baseFollowers = 18500,
            captionEn = "When the beat drops with pure nature focus 🐝🎧",
            captionHi = "जब बीट बिल्कुल सही टाइम पर नेचर के साथ मिले 🐝🎧",
            songId = "song_chill_trap",
            musicLabel = "Velvet Drop • Meera Moods",
            fontStyleId = "pacifico",
            baseLikes = 1670
        ),
        AutoReelTemplate(
            key = "bunny_short",
            videoUrl = "https://test-videos.co.uk/vids/bigbuckbunny/mp4/h264/360/Big_Buck_Bunny_360_10s_1MB.mp4",
            creatorName = "Vikram Studio",
            creatorUsername = "vikram.explore",
            creatorBio = "Animation reels, forest vibes & soundtracks 🌲🎬",
            baseFollowers = 22100,
            captionEn = "Forest morning vibes — hit replay if you smiled 🌲😄",
            captionHi = "जंगल की प्यारी सुबह — पसंद आए तो दोबारा देखें 🌲😄",
            songId = "song_mountain_echo",
            musicLabel = "Mountain Echo • Vikram Acoustic",
            fontStyleId = "plus_jakarta_sans",
            baseLikes = 2110
        ),
        AutoReelTemplate(
            key = "sintel_short",
            videoUrl = "https://test-videos.co.uk/vids/sintel/mp4/h264/360/Sintel_360_10s_1MB.mp4",
            creatorName = "Dev Cinema",
            creatorUsername = "dev.motors",
            creatorBio = "Short film edits & bass-heavy cinematic drops ⚡🎥",
            baseFollowers = 41200,
            captionEn = "Every frame tells a fearless story ⚡🎬",
            captionHi = "हर फ्रेम एक दमदार कहानी कहता है ⚡🎬",
            songId = "song_turbo_bass",
            musicLabel = "Turbo Bass • Dev Remix",
            fontStyleId = "roboto_mono",
            baseLikes = 4020
        ),
        AutoReelTemplate(
            key = "friday",
            videoUrl = "https://interactive-examples.mdn.mozilla.net/media/cc0-videos/friday.mp4",
            creatorName = "Riya City",
            creatorUsername = "riya.auto",
            creatorBio = "Weekend energy, city aesthetics & playlists 🌆🎯",
            baseFollowers = 15700,
            captionEn = "That Friday feeling finally kicked in 🎯🎉",
            captionHi = "आखिरकार फ्राइडे वाला मस्त मूड आ ही गया 🎯🎉",
            songId = "song_city_lights",
            musicLabel = "City Lights • Riya Studio",
            fontStyleId = "inter",
            baseLikes = 1540
        ),
        AutoReelTemplate(
            key = "sample5",
            videoUrl = "https://samplelib.com/lib/preview/mp4/sample-5s.mp4",
            creatorName = "Arjun Tales",
            creatorUsername = "arjun.tales",
            creatorBio = "Quick visual loops & indie audio gems 🚀🎵",
            baseFollowers = 8800,
            captionEn = "Fast loop, big mood, pure indie energy 🚀✨",
            captionHi = "छोटी क्लिप, बड़ा वाइब, मस्त म्यूज़िक 🚀✨",
            songId = "song_rising_vibe",
            musicLabel = "Rising Vibe • Arjun Indie",
            fontStyleId = "comfortaa",
            baseLikes = 880
        ),
        AutoReelTemplate(
            key = "sample10",
            videoUrl = "https://samplelib.com/lib/preview/mp4/sample-10s.mp4",
            creatorName = "Studio Loop",
            creatorUsername = "studio.loop",
            creatorBio = "Ambient visuals & relaxing music sessions 🌿🎬",
            baseFollowers = 54100,
            captionEn = "Take a ten-second breath and enjoy the vibe 🌿🎵",
            captionHi = "दस सेकंड रुकें और इस प्यारे वाइब का मज़ा लें 🌿🎵",
            songId = "song_forest_breeze",
            musicLabel = "Forest Breeze • Studio Loop",
            fontStyleId = "comfortaa",
            baseLikes = 5410
        ),
        AutoReelTemplate(
            key = "bunny_trailer",
            videoUrl = "https://media.w3.org/2010/05/bunny/trailer.mp4",
            creatorName = "Cinema Spark",
            creatorUsername = "cinema.spark",
            creatorBio = "Classic open-movie trailers & epic scores ✨🎥",
            baseFollowers = 38700,
            captionEn = "Throwback animation magic in every single frame ✨🎥",
            captionHi = "हर फ्रेम में कमाल का एनीमेशन मैजिक ✨🎥",
            songId = "song_epic_dawn",
            musicLabel = "Epic Dawn • Cinema Spark",
            fontStyleId = "playfair_display",
            baseLikes = 3870
        ),
        AutoReelTemplate(
            key = "sintel_trailer",
            videoUrl = "https://media.w3.org/2010/05/sintel/trailer.mp4",
            creatorName = "Art Motion",
            creatorUsername = "art.motion",
            creatorBio = "Dreamy edits, color grading & synth loops 🌌✨",
            baseFollowers = 19600,
            captionEn = "Late-night cinematic worlds & dreamy soundscapes 🌌🎧",
            captionHi = "देर रात की सिनेमाई दुनिया और ड्रीमी म्यूज़िक 🌌🎧",
            songId = "song_dream_synth",
            musicLabel = "Dream Synth • Art Motion",
            fontStyleId = "space_grotesk",
            baseLikes = 1960
        )
    )

    fun registerIndianTemplates(newItems: List<AutoReelTemplate>) {
        val existingKeys = dynamicIndianTemplates.mapTo(mutableSetOf()) { it.key }
        newItems.forEach { item ->
            if (existingKeys.add(item.key)) {
                dynamicIndianTemplates.add(item)
            }
        }
    }

    fun isRemoteVideo(pathOrUrl: String): Boolean =
        pathOrUrl.startsWith("http://") || pathOrUrl.startsWith("https://")

    fun findCreatorByUsername(username: String): AutoReelTemplate? =
        dynamicIndianTemplates.firstOrNull { it.creatorUsername == username }
            ?: templates.firstOrNull { it.creatorUsername == username }

    fun findTemplateByReelIdOrUrl(reelId: String, videoPath: String): AutoReelTemplate? =
        dynamicIndianTemplates.firstOrNull { reelId.startsWith("auto_${it.key}_") || videoPath == it.videoUrl }
            ?: templates.firstOrNull { reelId.startsWith("auto_${it.key}_") || videoPath == it.videoUrl }

    fun buildBatch(
        batchCount: Int,
        isHindi: Boolean,
        remoteTemplates: List<AutoReelTemplate> = emptyList()
    ): List<Pair<ReelEntity, AutoReelTemplate>> {
        val pool = if (remoteTemplates.isNotEmpty()) remoteTemplates else dynamicIndianTemplates.toList().ifEmpty { templates }
        val safeBatches = batchCount.coerceAtLeast(1)
        val result = ArrayList<Pair<ReelEntity, AutoReelTemplate>>(safeBatches * pool.size)
        val now = System.currentTimeMillis()

        if (remoteTemplates.isNotEmpty()) {
            // Put real live Indian reels first without duplicating aggressively
            remoteTemplates.forEachIndexed { idx, template ->
                val stableId = "auto_${template.key}_b0"
                val entity = ReelEntity(
                    id = stableId,
                    authorUserId = "auto_${template.creatorUsername}",
                    videoPath = template.videoUrl,
                    caption = if (isHindi) template.captionHi else template.captionEn,
                    musicLabel = template.musicLabel,
                    fontStyleId = template.fontStyleId,
                    createdAtMs = now - ((idx + 1) * 12L * 60L * 1000L)
                )
                result.add(entity to template)
            }
            // Append looped fallback/extra batches for endless swipe
            if (safeBatches > 1) {
                for (batch in 1 until safeBatches) {
                    val offset = (batch * 3) % pool.size
                    for (idx in pool.indices) {
                        val template = pool[(idx + offset) % pool.size]
                        val stableId = "auto_${template.key}_b$batch"
                        val entity = ReelEntity(
                            id = stableId,
                            authorUserId = "auto_${template.creatorUsername}",
                            videoPath = template.videoUrl,
                            caption = if (isHindi) template.captionHi else template.captionEn,
                            musicLabel = template.musicLabel,
                            fontStyleId = template.fontStyleId,
                            createdAtMs = now - ((batch * pool.size + idx + 1) * 15L * 60L * 1000L)
                        )
                        result.add(entity to template)
                    }
                }
            }
            return result
        }

        for (batch in 0 until safeBatches) {
            val offset = (batch * 3) % templates.size
            for (idx in templates.indices) {
                val template = templates[(idx + offset) % templates.size]
                val stableId = "auto_${template.key}_b$batch"
                val entity = ReelEntity(
                    id = stableId,
                    authorUserId = "auto_${template.creatorUsername}",
                    videoPath = template.videoUrl,
                    caption = if (isHindi) template.captionHi else template.captionEn,
                    musicLabel = template.musicLabel,
                    fontStyleId = template.fontStyleId,
                    createdAtMs = now - ((batch * templates.size + idx + 1) * 18L * 60L * 1000L)
                )
                result.add(entity to template)
            }
        }
        return result
    }
}
