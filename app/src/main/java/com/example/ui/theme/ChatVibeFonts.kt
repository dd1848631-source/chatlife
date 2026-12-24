package com.example.ui.theme

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.example.R

data class ChatVibeFontSpec(
    val id: String,
    val displayName: String,
    val categoryEn: String,
    val categoryHi: String,
    val sampleEn: String,
    val sampleHi: String,
    val fontFamily: FontFamily
)

object ChatVibeFontRegistry {
    val fonts: List<ChatVibeFontSpec> = listOf(
        ChatVibeFontSpec(
            id = "plus_jakarta_sans",
            displayName = "Plus Jakarta Sans",
            categoryEn = "Modern Clean",
            categoryHi = "आधुनिक क्लीन",
            sampleEn = "Your Chat, Your Vibe.",
            sampleHi = "आपकी चैट, आपका अंदाज़।",
            fontFamily = FontFamily(Font(R.font.plus_jakarta_sans, FontWeight.Normal))
        ),
        ChatVibeFontSpec(
            id = "outfit",
            displayName = "Outfit",
            categoryEn = "Geometric Fresh",
            categoryHi = "ज्योमेट्रिक फ्रेश",
            sampleEn = "Bold & effortless chats",
            sampleHi = "स्मार्ट और आकर्षक चैट",
            fontFamily = FontFamily(Font(R.font.outfit, FontWeight.Normal))
        ),
        ChatVibeFontSpec(
            id = "inter",
            displayName = "Inter",
            categoryEn = "Ultra Readable",
            categoryHi = "आसानी से पठनीय",
            sampleEn = "Crisp clarity on any screen",
            sampleHi = "हर स्क्रीन पर स्पष्ट अक्षर",
            fontFamily = FontFamily(Font(R.font.inter, FontWeight.Normal))
        ),
        ChatVibeFontSpec(
            id = "poppins",
            displayName = "Poppins",
            categoryEn = "Hindi & English",
            categoryHi = "हिन्दी और अंग्रेज़ी",
            sampleEn = "Friendly rounded curves",
            sampleHi = "गोल और सुंदर देवनागरी",
            fontFamily = FontFamily(Font(R.font.poppins, FontWeight.Normal))
        ),
        ChatVibeFontSpec(
            id = "noto_sans_devanagari",
            displayName = "Noto Devanagari",
            categoryEn = "Hindi Specialist",
            categoryHi = "हिन्दी विशेष",
            sampleEn = "Smooth bilingual typing",
            sampleHi = "बेहतरीन हिन्दी अनुभव",
            fontFamily = FontFamily(Font(R.font.noto_sans_devanagari, FontWeight.Normal))
        ),
        ChatVibeFontSpec(
            id = "playfair_display",
            displayName = "Playfair Display",
            categoryEn = "Luxury Serif",
            categoryHi = "लक्ज़री सेरिफ़",
            sampleEn = "Timeless editorial elegance",
            sampleHi = "क्लासिक और शाही शैली",
            fontFamily = FontFamily(Font(R.font.playfair_display, FontWeight.Normal))
        ),
        ChatVibeFontSpec(
            id = "space_grotesk",
            displayName = "Space Grotesk",
            categoryEn = "Tech Futuristic",
            categoryHi = "टेक फ़्यूचरिस्टिक",
            sampleEn = "Sharp cyber-minimal energy",
            sampleHi = "मॉडर्न टेक वाइब",
            fontFamily = FontFamily(Font(R.font.space_grotesk, FontWeight.Normal))
        ),
        ChatVibeFontSpec(
            id = "roboto_mono",
            displayName = "Roboto Mono",
            categoryEn = "Monospace",
            categoryHi = "मोनोस्पेस",
            sampleEn = "Clean aligned code-style",
            sampleHi = "सटीक मोनोस्पेस टेक्स्ट",
            fontFamily = FontFamily(Font(R.font.roboto_mono, FontWeight.Normal))
        ),
        ChatVibeFontSpec(
            id = "comfortaa",
            displayName = "Comfortaa",
            categoryEn = "Soft Rounded",
            categoryHi = "कोमल गोल",
            sampleEn = "Warm & playful messages",
            sampleHi = "प्यारे और हल्के संदेश",
            fontFamily = FontFamily(Font(R.font.comfortaa, FontWeight.Normal))
        ),
        ChatVibeFontSpec(
            id = "pacifico",
            displayName = "Pacifico",
            categoryEn = "Expressive Script",
            categoryHi = "स्टाइलिश स्क्रिप्ट",
            sampleEn = "Signature vibe notes",
            sampleHi = "खास अंदाज़ में लिखें",
            fontFamily = FontFamily(Font(R.font.pacifico, FontWeight.Normal))
        )
    )

    fun byId(id: String): ChatVibeFontSpec =
        fonts.firstOrNull { it.id == id } ?: fonts.first()
}
