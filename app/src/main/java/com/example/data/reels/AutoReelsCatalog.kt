package com.example.data.reels

import com.example.data.model.ReelEntity

/**
 * Curated catalog of real, fast-loading HTTPS MP4 video streams used to auto-populate
 * ChatVibe's endless Reels discovery feed immediately on launch.
 * User-posted gallery reels stored in Room always appear above these items.
 */
object AutoReelsCatalog {

    data class AutoReelTemplate(
        val key: String,
        val videoUrl: String,
        val creatorName: String,
        val creatorUsername: String,
        val captionEn: String,
        val captionHi: String,
        val musicLabel: String,
        val fontStyleId: String,
        val baseLikes: Int
    )

    val templates: List<AutoReelTemplate> = listOf(
        AutoReelTemplate(
            key = "blazes",
            videoUrl = "https://storage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
            creatorName = "Aarav Vibes",
            creatorUsername = "aarav.vibes",
            captionEn = "Evening energy hitting different tonight 🔥✨",
            captionHi = "आज शाम का वाइब कुछ अलग ही है 🔥✨",
            musicLabel = "Neon Nights • Original Audio",
            fontStyleId = "outfit",
            baseLikes = 1280
        ),
        AutoReelTemplate(
            key = "escapes",
            videoUrl = "https://storage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4",
            creatorName = "Ananya Travel",
            creatorUsername = "ananya.escapes",
            captionEn = "Weekend getaway mode activated 🌄🚗",
            captionHi = "वीकेंड ट्रिप मोड ऑन 🌄🚗",
            musicLabel = "Golden Horizon • Lo-Fi Mix",
            fontStyleId = "playfair_display",
            baseLikes = 2430
        ),
        AutoReelTemplate(
            key = "fun",
            videoUrl = "https://storage.googleapis.com/gtv-videos-bucket/sample/ForBiggerFun.mp4",
            creatorName = "Kabir Clips",
            creatorUsername = "kabir.clips",
            captionEn = "Good vibes & louder laughs every single day 😄🎶",
            captionHi = "हर दिन अच्छी वाइब्स और खूब मस्ती 😄🎶",
            musicLabel = "Happy Pulse • Beat Drop",
            fontStyleId = "poppins",
            baseLikes = 945
        ),
        AutoReelTemplate(
            key = "joyrides",
            videoUrl = "https://storage.googleapis.com/gtv-videos-bucket/sample/ForBiggerJoyrides.mp4",
            creatorName = "Rohan Drift",
            creatorUsername = "rohan.drives",
            captionEn = "Open roads, windows down, zero stress 🛣️💨",
            captionHi = "खुला रास्ता, फुल म्यूज़िक, ज़ीरो टेंशन 🛣️💨",
            musicLabel = "Midnight Cruiser • Synth",
            fontStyleId = "space_grotesk",
            baseLikes = 3190
        ),
        AutoReelTemplate(
            key = "meltdowns",
            videoUrl = "https://storage.googleapis.com/gtv-videos-bucket/sample/ForBiggerMeltdowns.mp4",
            creatorName = "Meera Moods",
            creatorUsername = "meera.moods",
            captionEn = "When the beat drops at the exact right moment 🎧✨",
            captionHi = "जब बीट बिल्कुल सही टाइम पर ड्रॉप हो 🎧✨",
            musicLabel = "Chill Trap • Trending",
            fontStyleId = "pacifico",
            baseLikes = 1670
        ),
        AutoReelTemplate(
            key = "subaru",
            videoUrl = "https://storage.googleapis.com/gtv-videos-bucket/sample/SubaruOutbackOnStreetAndDirt.mp4",
            creatorName = "Vikram Explore",
            creatorUsername = "vikram.explore",
            captionEn = "Street to dirt trail — adventure never stops 🏔️",
            captionHi = "शहर से पहाड़ों तक — सफर रुकता नहीं 🏔️",
            musicLabel = "Mountain Echo • Acoustic",
            fontStyleId = "plus_jakarta_sans",
            baseLikes = 2110
        ),
        AutoReelTemplate(
            key = "bullrun",
            videoUrl = "https://storage.googleapis.com/gtv-videos-bucket/sample/WeAreGoingOnBullrun.mp4",
            creatorName = "Dev Motors",
            creatorUsername = "dev.motors",
            captionEn = "Highway squad rolling out strong this morning ⚡",
            captionHi = "सुबह की हाईवे राइड टीम के साथ ⚡",
            musicLabel = "Turbo Bass • Remix",
            fontStyleId = "roboto_mono",
            baseLikes = 4020
        ),
        AutoReelTemplate(
            key = "gti",
            videoUrl = "https://storage.googleapis.com/gtv-videos-bucket/sample/VolkswagenGTIReview.mp4",
            creatorName = "Riya Reviews",
            creatorUsername = "riya.auto",
            captionEn = "Clean lines and smooth handling — pure craft 🎯",
            captionHi = "क्लीन डिज़ाइन और स्मूद राइड — कमाल है 🎯",
            musicLabel = "City Lights • Instrumental",
            fontStyleId = "inter",
            baseLikes = 1540
        ),
        AutoReelTemplate(
            key = "grand",
            videoUrl = "https://storage.googleapis.com/gtv-videos-bucket/sample/WhatCarCanYouGetForAGrand.mp4",
            creatorName = "Arjun Tales",
            creatorUsername = "arjun.tales",
            captionEn = "Every story starts with one crazy idea 🚀",
            captionHi = "हर कहानी एक नए आइडिया से शुरू होती है 🚀",
            musicLabel = "Rising Vibe • Indie",
            fontStyleId = "comfortaa",
            baseLikes = 880
        ),
        AutoReelTemplate(
            key = "bunny",
            videoUrl = "https://storage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
            creatorName = "Studio Loop",
            creatorUsername = "studio.loop",
            captionEn = "Classic animation vibes for a relaxing break 🌿🎬",
            captionHi = "ब्रेक टाइम के लिए प्यारा एनीमेशन वाइब 🌿🎬",
            musicLabel = "Forest Breeze • Ambient",
            fontStyleId = "comfortaa",
            baseLikes = 5410
        ),
        AutoReelTemplate(
            key = "sintel",
            videoUrl = "https://storage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4",
            creatorName = "Cinema Spark",
            creatorUsername = "cinema.spark",
            captionEn = "Cinematic storytelling in every single frame ✨🎥",
            captionHi = "हर फ्रेम में सिनेमाई जादू ✨🎥",
            musicLabel = "Epic Dawn • Score",
            fontStyleId = "playfair_display",
            baseLikes = 3870
        ),
        AutoReelTemplate(
            key = "elephants",
            videoUrl = "https://storage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4",
            creatorName = "Art Motion",
            creatorUsername = "art.motion",
            captionEn = "Surreal visuals & late-night creative energy 🌌",
            captionHi = "देर रात की क्रिएटिव वाइब और विज़ुअल्स 🌌",
            musicLabel = "Dream Synth • Loop",
            fontStyleId = "space_grotesk",
            baseLikes = 1960
        )
    )

    fun isRemoteVideo(pathOrUrl: String): Boolean =
        pathOrUrl.startsWith("http://") || pathOrUrl.startsWith("https://")

    fun buildBatch(batchCount: Int, isHindi: Boolean): List<Pair<ReelEntity, AutoReelTemplate>> {
        val safeBatches = batchCount.coerceAtLeast(1)
        val result = ArrayList<Pair<ReelEntity, AutoReelTemplate>>(safeBatches * templates.size)
        val now = System.currentTimeMillis()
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
