package com.example.data.feed

import com.example.data.model.PostEntity
import com.example.data.model.StoryEntity

/**
 * Curated catalog of live-verified HTTPS photography (HTTP 206 image/jpeg)
 * powering ChatVibe's Instagram-style Feed (Posts & Stories) immediately on launch.
 * User-created posts and stories stored in Room always appear above these items.
 */
object FeedCatalog {

    data class FeedPostTemplate(
        val id: String,
        val imageUrl: String,
        val creatorName: String,
        val creatorUsername: String,
        val location: String,
        val captionEn: String,
        val captionHi: String,
        val songId: String,
        val baseLikes: Int,
        val hoursAgo: Long
    )

    data class StoryTemplate(
        val id: String,
        val imageUrl: String,
        val creatorName: String,
        val creatorUsername: String,
        val captionEn: String,
        val captionHi: String,
        val songId: String,
        val hoursAgo: Long
    )

    val stories: List<StoryTemplate> = listOf(
        StoryTemplate(
            id = "story_aarav",
            imageUrl = "https://picsum.photos/id/1015/900/1400",
            creatorName = "Aarav Vibes",
            creatorUsername = "aarav.vibes",
            captionEn = "River view & fresh evening air ✨",
            captionHi = "शाम की ताज़ा हवा और खूबसूरत नज़ारा ✨",
            songId = "song_neon_nights",
            hoursAgo = 1
        ),
        StoryTemplate(
            id = "story_ananya",
            imageUrl = "https://picsum.photos/id/1018/900/1400",
            creatorName = "Ananya Nature",
            creatorUsername = "ananya.escapes",
            captionEn = "Chasing mountain fog today 🏔️🌿",
            captionHi = "आज पहाड़ों की धुंध के बीच सुकून 🏔️🌿",
            songId = "song_golden_horizon",
            hoursAgo = 2
        ),
        StoryTemplate(
            id = "story_kabir",
            imageUrl = "https://picsum.photos/id/1025/900/1400",
            creatorName = "Kabir Clips",
            creatorUsername = "kabir.clips",
            captionEn = "Sunday walk with my best buddy 🐾",
            captionHi = "संडे वॉक अपने बेस्ट फ्रेंड के साथ 🐾",
            songId = "song_happy_pulse",
            hoursAgo = 3
        ),
        StoryTemplate(
            id = "story_rohan",
            imageUrl = "https://picsum.photos/id/1043/900/1400",
            creatorName = "Rohan Horizon",
            creatorUsername = "rohan.drives",
            captionEn = "Golden hour hitting the peaks 🌅",
            captionHi = "पहाड़ों पर गोल्डन आवर का जादू 🌅",
            songId = "song_midnight_cruiser",
            hoursAgo = 4
        ),
        StoryTemplate(
            id = "story_meera",
            imageUrl = "https://picsum.photos/id/1062/900/1400",
            creatorName = "Meera Moods",
            creatorUsername = "meera.moods",
            captionEn = "Cozy playlist & chill weather 🎧",
            captionHi = "कोज़ी प्लेलिस्ट और मस्त मौसम 🎧",
            songId = "song_chill_trap",
            hoursAgo = 5
        ),
        StoryTemplate(
            id = "story_vikram",
            imageUrl = "https://picsum.photos/id/1050/900/1400",
            creatorName = "Vikram Studio",
            creatorUsername = "vikram.explore",
            captionEn = "Coastal cliffs from this morning 🌊",
            captionHi = "सुबह का समुद्री किनारा और शांति 🌊",
            songId = "song_mountain_echo",
            hoursAgo = 7
        ),
        StoryTemplate(
            id = "story_riya",
            imageUrl = "https://picsum.photos/id/164/900/1400",
            creatorName = "Riya City",
            creatorUsername = "riya.auto",
            captionEn = "Bridge lights & canal reflections 🌆",
            captionHi = "शहर की लाइट्स और शाम की वाइब 🌆",
            songId = "song_city_lights",
            hoursAgo = 9
        ),
        StoryTemplate(
            id = "story_dev",
            imageUrl = "https://picsum.photos/id/312/900/1400",
            creatorName = "Dev Cinema",
            creatorUsername = "dev.motors",
            captionEn = "Editing tonight's short film drop 🎬",
            captionHi = "आज रात की नई शॉर्ट फिल्म एडिट हो रही है 🎬",
            songId = "song_turbo_bass",
            hoursAgo = 11
        )
    )

    val posts: List<FeedPostTemplate> = listOf(
        FeedPostTemplate(
            id = "feed_post_1",
            imageUrl = "https://picsum.photos/id/1015/900/1080",
            creatorName = "Aarav Vibes",
            creatorUsername = "aarav.vibes",
            location = "Valley Overlook",
            captionEn = "Nothing beats calm water and wide open skies after a busy week. Drop your favorite weekend spot below! 🌄✨",
            captionHi = "पूरे हफ्ते की भागदौड़ के बाद शांत पानी और खुले आसमान जैसा सुकून कहीं नहीं। अपना फेवरेट वीकेंड स्पॉट बताएं! 🌄✨",
            songId = "song_neon_nights",
            baseLikes = 1420,
            hoursAgo = 2
        ),
        FeedPostTemplate(
            id = "feed_post_2",
            imageUrl = "https://picsum.photos/id/1018/900/1080",
            creatorName = "Ananya Nature",
            creatorUsername = "ananya.escapes",
            location = "Highland Trail",
            captionEn = "Lost in the mist, found in the silence. Tap the song to listen while scrolling 🎧🌿",
            captionHi = "धुंध में खोए, शांति में मिले। स्क्रॉल करते हुए गाना सुनने के लिए नीचे टैप करें 🎧🌿",
            songId = "song_golden_horizon",
            baseLikes = 2890,
            hoursAgo = 4
        ),
        FeedPostTemplate(
            id = "feed_post_3",
            imageUrl = "https://picsum.photos/id/1025/900/1080",
            creatorName = "Kabir Clips",
            creatorUsername = "kabir.clips",
            location = "Home Vibes",
            captionEn = "Wrapped up cozy and ready for movie night 🐶🍿 Who else loves lazy evenings?",
            captionHi = "कंबल ओढ़कर मूवी नाइट के लिए पूरी तैयारी 🐶🍿 किसे-किसे ऐसी शाम पसंद है?",
            songId = "song_happy_pulse",
            baseLikes = 3650,
            hoursAgo = 6
        ),
        FeedPostTemplate(
            id = "feed_post_4",
            imageUrl = "https://picsum.photos/id/164/900/1080",
            creatorName = "Riya City",
            creatorUsername = "riya.auto",
            location = "Old Canal Street",
            captionEn = "Boats, reflections and quiet city corners — favorite frame of the month ⛵📸",
            captionHi = "नावें, पानी में परछाई और शांत गलियाँ — इस महीने की मेरी सबसे पसंदीदा फोटो ⛵📸",
            songId = "song_city_lights",
            baseLikes = 1980,
            hoursAgo = 8
        ),
        FeedPostTemplate(
            id = "feed_post_5",
            imageUrl = "https://picsum.photos/id/1039/900/1080",
            creatorName = "Vikram Studio",
            creatorUsername = "vikram.explore",
            location = "Canyon Falls",
            captionEn = "Nature sounds loud enough to quiet the mind 🌊🌲",
            captionHi = "झरने की आवाज़ इतनी खूबसूरत कि मन बिल्कुल शांत हो जाए 🌊🌲",
            songId = "song_mountain_echo",
            baseLikes = 2240,
            hoursAgo = 11
        ),
        FeedPostTemplate(
            id = "feed_post_6",
            imageUrl = "https://picsum.photos/id/1080/900/1080",
            creatorName = "Meera Moods",
            creatorUsername = "meera.moods",
            location = "Berry Farm",
            captionEn = "Fresh picks and sweet energy for a bright afternoon 🍓☀️",
            captionHi = "ताज़े फल और दोपहर की प्यारी मिठास 🍓☀️",
            songId = "song_chill_trap",
            baseLikes = 1560,
            hoursAgo = 14
        ),
        FeedPostTemplate(
            id = "feed_post_7",
            imageUrl = "https://picsum.photos/id/1043/900/1080",
            creatorName = "Rohan Horizon",
            creatorUsername = "rohan.drives",
            location = "Timber Ridge",
            captionEn = "Drive until the signal fades and the stars show up ✨🚗",
            captionHi = "तब तक चलो जब तक तारे साफ नज़र न आने लगें ✨🚗",
            songId = "song_midnight_cruiser",
            baseLikes = 4120,
            hoursAgo = 19
        ),
        FeedPostTemplate(
            id = "feed_post_8",
            imageUrl = "https://picsum.photos/id/1074/900/1080",
            creatorName = "Dev Cinema",
            creatorUsername = "dev.motors",
            location = "Wild Sanctuary",
            captionEn = "Patience and respect — wild photography at its finest 🦁🎬",
            captionHi = "धैर्य और सम्मान — वाइल्डलाइफ फोटोग्राफी का असली मज़ा 🦁🎬",
            songId = "song_turbo_bass",
            baseLikes = 5310,
            hoursAgo = 26
        ),
        FeedPostTemplate(
            id = "feed_post_9",
            imageUrl = "https://picsum.photos/id/237/900/1080",
            creatorName = "Arjun Tales",
            creatorUsername = "arjun.tales",
            location = "Backyard Stories",
            captionEn = "Pure loyalty in one picture 🖤🐾",
            captionHi = "एक ही तस्वीर में सच्ची दोस्ती और प्यार 🖤🐾",
            songId = "song_rising_vibe",
            baseLikes = 2780,
            hoursAgo = 32
        ),
        FeedPostTemplate(
            id = "feed_post_10",
            imageUrl = "https://picsum.photos/id/349/900/1400",
            creatorName = "Studio Loop",
            creatorUsername = "studio.loop",
            location = "Harbor View",
            captionEn = "Evening reflections before the lights take over 🌆🎶",
            captionHi = "रात की रौशनी शुरू होने से पहले शाम का शांत रंग 🌆🎶",
            songId = "song_forest_breeze",
            baseLikes = 3190,
            hoursAgo = 40
        )
    )

    fun isRemoteMedia(pathOrUrl: String): Boolean =
        pathOrUrl.startsWith("http://") || pathOrUrl.startsWith("https://")

    fun buildPostEntities(isHindi: Boolean): List<Pair<PostEntity, FeedPostTemplate>> {
        val now = System.currentTimeMillis()
        return posts.map { tpl ->
            PostEntity(
                id = tpl.id,
                authorUserId = "auto_${tpl.creatorUsername}",
                imagePath = tpl.imageUrl,
                caption = if (isHindi) tpl.captionHi else tpl.captionEn,
                songId = tpl.songId,
                createdAtMs = now - (tpl.hoursAgo * 60L * 60L * 1000L)
            ) to tpl
        }
    }

    fun buildStoryEntities(isHindi: Boolean): List<Pair<StoryEntity, StoryTemplate>> {
        val now = System.currentTimeMillis()
        return stories.map { tpl ->
            StoryEntity(
                id = tpl.id,
                authorUserId = "auto_${tpl.creatorUsername}",
                imagePath = tpl.imageUrl,
                caption = if (isHindi) tpl.captionHi else tpl.captionEn,
                songId = tpl.songId,
                createdAtMs = now - (tpl.hoursAgo * 60L * 60L * 1000L)
            ) to tpl
        }
    }
}
