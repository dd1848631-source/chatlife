package com.example.data.feed

import com.example.data.model.PostEntity
import com.example.data.model.StoryEntity
import kotlin.random.Random

/**
 * Curated catalog of authentic Indian-flavored Feed Posts & Stories (Indian cities,
 * desi creators, Hindi/Hinglish captions) using verified HTTPS photography.
 * Shuffled per launch seed so every app open shows a fresh Feed order while
 * user-created posts and stories stored in Room always appear first.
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
            creatorName = "Aarav Sharma",
            creatorUsername = "aarav.vibes",
            captionEn = "Rishikesh Ganga kinare shaam ka sukoon ✨🇮🇳",
            captionHi = "ऋषिकेश गंगा किनारे शाम का सुकून ✨🇮🇳",
            songId = "song_neon_nights",
            hoursAgo = 1
        ),
        StoryTemplate(
            id = "story_ananya",
            imageUrl = "https://picsum.photos/id/1018/900/1400",
            creatorName = "Ananya Verma",
            creatorUsername = "ananya.escapes",
            captionEn = "Manali ki thandi hawa aur pahadon ka jaadu 🏔️☕",
            captionHi = "मनाली की ठंडी हवा और पहाड़ों का जादू 🏔️☕",
            songId = "song_golden_horizon",
            hoursAgo = 2
        ),
        StoryTemplate(
            id = "story_kabir",
            imageUrl = "https://picsum.photos/id/1025/900/1400",
            creatorName = "Kabir Malhotra",
            creatorUsername = "kabir.clips",
            captionEn = "Sunday gully walk Sheru ke saath 🐾😄",
            captionHi = "संडे वॉक अपने प्यारे दोस्त शेरू के साथ 🐾😄",
            songId = "song_happy_pulse",
            hoursAgo = 3
        ),
        StoryTemplate(
            id = "story_rohan",
            imageUrl = "https://picsum.photos/id/1043/900/1400",
            creatorName = "Rohan Rathore",
            creatorUsername = "rohan.drives",
            captionEn = "Shimla highway sunset roadtrip 🌅🚗",
            captionHi = "शिमला हाईवे पर सनसेट रोडट्रिप 🌅🚗",
            songId = "song_midnight_cruiser",
            hoursAgo = 4
        ),
        StoryTemplate(
            id = "story_meera",
            imageUrl = "https://picsum.photos/id/1062/900/1400",
            creatorName = "Meera Nair",
            creatorUsername = "meera.moods",
            captionEn = "Baarish + garam chai + purane gaane 🎧☕",
            captionHi = "बारिश + गरम चाय + पुराने गाने 🎧☕",
            songId = "song_chill_trap",
            hoursAgo = 5
        ),
        StoryTemplate(
            id = "story_vikram",
            imageUrl = "https://picsum.photos/id/1050/900/1400",
            creatorName = "Vikram Singh",
            creatorUsername = "vikram.explore",
            captionEn = "Goa beach morning vibes 🌊🌴",
            captionHi = "गोवा बीच पर सुबह की ताज़गी 🌊🌴",
            songId = "song_mountain_echo",
            hoursAgo = 7
        ),
        StoryTemplate(
            id = "story_riya",
            imageUrl = "https://picsum.photos/id/164/900/1400",
            creatorName = "Riya Gupta",
            creatorUsername = "riya.auto",
            captionEn = "Udaipur Lake Pichola ki sham 🌆⛵",
            captionHi = "उदयपुर लेक पिछोला की खूबसूरत शाम 🌆⛵",
            songId = "song_city_lights",
            hoursAgo = 9
        ),
        StoryTemplate(
            id = "story_dev",
            imageUrl = "https://picsum.photos/id/312/900/1400",
            creatorName = "Dev Patel",
            creatorUsername = "dev.motors",
            captionEn = "Desi reel shoot editing in Mumbai studio 🎬🔥",
            captionHi = "मुंबई स्टूडियो में नई देसी रील की एडिटिंग 🎬🔥",
            songId = "song_turbo_bass",
            hoursAgo = 11
        ),
        StoryTemplate(
            id = "story_priya",
            imageUrl = "https://picsum.photos/id/1039/900/1400",
            creatorName = "Priya Joshi",
            creatorUsername = "priya.hills",
            captionEn = "Lonavala monsoon waterfall scene 🌧️💚",
            captionHi = "लोनावाला में मॉनसून झरने का नज़ारा 🌧️💚",
            songId = "song_forest_breeze",
            hoursAgo = 13
        ),
        StoryTemplate(
            id = "story_sid",
            imageUrl = "https://picsum.photos/id/349/900/1400",
            creatorName = "Siddharth Rao",
            creatorUsername = "sid.mumbai",
            captionEn = "Marine Drive ki hawa & Mumbai lights ✨🌊",
            captionHi = "मरीन ड्राइव की हवा और मुंबई की रौशनी ✨🌊",
            songId = "song_city_lights",
            hoursAgo = 15
        )
    )

    val posts: List<FeedPostTemplate> = listOf(
        FeedPostTemplate(
            id = "feed_post_1",
            imageUrl = "https://picsum.photos/id/1015/900/1080",
            creatorName = "Aarav Sharma",
            creatorUsername = "aarav.vibes",
            location = "Rishikesh, Uttarakhand",
            captionEn = "Ganga kinare shaam ki aarti aur thandi hawa — asli sukoon toh Bharat ke pahadon mein hi hai! Apna favourite trip spot comment karo 🌄🇮🇳",
            captionHi = "गंगा किनारे शाम की आरती और ठंडी हवा — असली सुकून तो भारत के पहाड़ों में ही है! अपना फेवरेट ट्रिप स्पॉट कमेंट करो 🌄🇮🇳",
            songId = "song_neon_nights",
            baseLikes = 18420,
            hoursAgo = 2
        ),
        FeedPostTemplate(
            id = "feed_post_2",
            imageUrl = "https://picsum.photos/id/1018/900/1080",
            creatorName = "Ananya Verma",
            creatorUsername = "ananya.escapes",
            location = "Solang Valley, Manali",
            captionEn = "Subah 6 baje badalon ke beech chai ki chuski ☕🏔️ Gaana sunne ke liye neeche music par tap karo! #IncredibleIndia #Manali",
            captionHi = "सुबह 6 बजे बादलों के बीच चाय की चुस्की ☕🏔️ गाना सुनने के लिए नीचे म्यूज़िक पर टैप करें! #IncredibleIndia #Manali",
            songId = "song_golden_horizon",
            baseLikes = 24890,
            hoursAgo = 4
        ),
        FeedPostTemplate(
            id = "feed_post_3",
            imageUrl = "https://picsum.photos/id/1025/900/1080",
            creatorName = "Kabir Malhotra",
            creatorUsername = "kabir.clips",
            location = "South Delhi, India",
            captionEn = "Thandi shaam, rajai, aur Sheru ke saath Bollywood movie night 🐶🍿 Kaun kaun weekend par ghar rehna pasand karta hai?",
            captionHi = "ठंडी शाम, रजाई और शेरू के साथ बॉलीवुड मूवी नाइट 🐶🍿 कौन-कौन वीकेंड पर घर रहना पसंद करता है?",
            songId = "song_happy_pulse",
            baseLikes = 31650,
            hoursAgo = 6
        ),
        FeedPostTemplate(
            id = "feed_post_4",
            imageUrl = "https://picsum.photos/id/164/900/1080",
            creatorName = "Riya Gupta",
            creatorUsername = "riya.auto",
            location = "Lake Pichola, Udaipur",
            captionEn = "Shahi Rajasthan ki khoobsurati aur shaam ka jheel view ⛵📸 Tag karo uss dost ko jiske saath Udaipur jaana hai!",
            captionHi = "शाही राजस्थान की खूबसूरती और शाम का झील व्यू ⛵📸 टैग करो उस दोस्त को जिसके साथ उदयपुर जाना है!",
            songId = "song_city_lights",
            baseLikes = 19800,
            hoursAgo = 8
        ),
        FeedPostTemplate(
            id = "feed_post_5",
            imageUrl = "https://picsum.photos/id/1039/900/1080",
            creatorName = "Vikram Singh",
            creatorUsername = "vikram.explore",
            location = "Lonavala, Maharashtra",
            captionEn = "Monsoon mein Lonavala ka waterfall aur garam bhutta 🌧️🌽 Mumbai–Pune walo ka sabse favourite hangout!",
            captionHi = "मॉनसून में लोनावाला का झरना और गरम भुट्टा 🌧️🌽 मुंबई-पुणे वालों का सबसे फेवरेट हैंगआउट!",
            songId = "song_mountain_echo",
            baseLikes = 22410,
            hoursAgo = 11
        ),
        FeedPostTemplate(
            id = "feed_post_6",
            imageUrl = "https://picsum.photos/id/1080/900/1080",
            creatorName = "Meera Nair",
            creatorUsername = "meera.moods",
            location = "Mahabaleshwar, Maharashtra",
            captionEn = "Fresh strawberries aur meetha mausam 🍓☀️ Desi weekend trip vibes!",
            captionHi = "ताज़ा स्ट्रॉबेरी और मीठा मौसम 🍓☀️ देसी वीकेंड ट्रिप वाइब्स!",
            songId = "song_chill_trap",
            baseLikes = 15640,
            hoursAgo = 14
        ),
        FeedPostTemplate(
            id = "feed_post_7",
            imageUrl = "https://picsum.photos/id/1043/900/1080",
            creatorName = "Rohan Rathore",
            creatorUsername = "rohan.drives",
            location = "Kasol & Parvati Valley, HP",
            captionEn = "Long drive, full Punjabi playlist, aur dosto ka saath — zindagi yahin hai bhaiyon 🚗🎶🔥 #Himachal #Roadtrip",
            captionHi = "लॉन्ग ड्राइव, फुल पंजाबी प्लेलिस्ट और दोस्तों का साथ — ज़िंदगी यहीं है भाइयों 🚗🎶🔥 #Himachal #Roadtrip",
            songId = "song_midnight_cruiser",
            baseLikes = 41200,
            hoursAgo = 18
        ),
        FeedPostTemplate(
            id = "feed_post_8",
            imageUrl = "https://picsum.photos/id/1074/900/1080",
            creatorName = "Dev Patel",
            creatorUsername = "dev.motors",
            location = "Gir National Park, Gujarat",
            captionEn = "Apne Bharat ke sher ki shaan! Wildlife photography mein sabse bada khel patience ka hai 🦁📸 #GirForest #India",
            captionHi = "अपने भारत के शेर की शान! वाइल्डलाइफ फोटोग्राफी में सबसे बड़ा खेल धैर्य का है 🦁📸 #GirForest #India",
            songId = "song_turbo_bass",
            baseLikes = 53100,
            hoursAgo = 22
        ),
        FeedPostTemplate(
            id = "feed_post_9",
            imageUrl = "https://picsum.photos/id/237/900/1080",
            creatorName = "Arjun Tales",
            creatorUsername = "arjun.tales",
            location = "Indiranagar, Bengaluru",
            captionEn = "Ek hi frame mein wafadari aur pyar 🖤🐾 Ghar aate hi sabse pehle yeh hi milta hai!",
            captionHi = "एक ही फ्रेम में वफादारी और प्यार 🖤🐾 घर आते ही सबसे पहले यही मिलता है!",
            songId = "song_rising_vibe",
            baseLikes = 27840,
            hoursAgo = 27
        ),
        FeedPostTemplate(
            id = "feed_post_10",
            imageUrl = "https://picsum.photos/id/349/900/1400",
            creatorName = "Siddharth Rao",
            creatorUsername = "sid.mumbai",
            location = "Marine Drive, Mumbai",
            captionEn = "Aamchi Mumbai ki raat, samandar ki lehren aur Queen's Necklace ki chamak 🌆🎶 Dil khush ho jaata hai yahan aakar!",
            captionHi = "आमची मुंबई की रात, समंदर की लहरें और क्वींस नेकलेस की चमक 🌆🎶 दिल खुश हो जाता है यहाँ आकर!",
            songId = "song_forest_breeze",
            baseLikes = 38910,
            hoursAgo = 32
        ),
        FeedPostTemplate(
            id = "feed_post_11",
            imageUrl = "https://picsum.photos/id/1050/900/1080",
            creatorName = "Priya Joshi",
            creatorUsername = "priya.hills",
            location = "Calangute Beach, Goa",
            captionEn = "Goa ka plan akhirkar ban hi gaya bhaiyon! 😂🌊 Sunrise aur sea breeze ki baat hi alag hai.",
            captionHi = "गोवा का प्लान आखिरकार बन ही गया भाइयों! 😂🌊 सनराइज़ और सी ब्रीज़ की बात ही अलग है।",
            songId = "song_happy_pulse",
            baseLikes = 29450,
            hoursAgo = 38
        ),
        FeedPostTemplate(
            id = "feed_post_12",
            imageUrl = "https://picsum.photos/id/1062/900/1080",
            creatorName = "Neha Kapoor",
            creatorUsername = "neha.jaipur",
            location = "Nahargarh Fort, Jaipur",
            captionEn = "Pink City view aur kulhad chai — isse behtar shaam aur kya hogi? ☕🏰 #Jaipur #DesiVibes",
            captionHi = "पिंक सिटी व्यू और कुल्हड़ चाय — इससे बेहतर शाम और क्या होगी? ☕🏰 #Jaipur #DesiVibes",
            songId = "song_golden_horizon",
            baseLikes = 34120,
            hoursAgo = 44
        )
    )

    fun isRemoteMedia(pathOrUrl: String): Boolean =
        pathOrUrl.startsWith("http://") || pathOrUrl.startsWith("https://")

    fun buildPostEntities(
        isHindi: Boolean,
        sessionSeed: Long = 0L
    ): List<Pair<PostEntity, FeedPostTemplate>> {
        val now = System.currentTimeMillis()
        val ordered = if (sessionSeed != 0L) posts.shuffled(Random(sessionSeed xor 0x51A7BEEFL)) else posts
        return ordered.mapIndexed { idx, tpl ->
            val adjustedHours = if (sessionSeed != 0L) (idx + 1).toLong() * 2L else tpl.hoursAgo
            PostEntity(
                id = tpl.id,
                authorUserId = "auto_${tpl.creatorUsername}",
                imagePath = tpl.imageUrl,
                caption = if (isHindi) tpl.captionHi else tpl.captionEn,
                songId = tpl.songId,
                createdAtMs = now - (adjustedHours * 60L * 60L * 1000L)
            ) to tpl
        }
    }

    fun buildStoryEntities(
        isHindi: Boolean,
        sessionSeed: Long = 0L
    ): List<Pair<StoryEntity, StoryTemplate>> {
        val now = System.currentTimeMillis()
        val ordered = if (sessionSeed != 0L) stories.shuffled(Random(sessionSeed xor 0x3C6EF372L)) else stories
        return ordered.map { tpl ->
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
