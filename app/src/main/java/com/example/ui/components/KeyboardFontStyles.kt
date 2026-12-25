package com.example.ui.components

import androidx.compose.runtime.Immutable

@Immutable
data class KeyboardFontStyle(
    val id: String,
    val name: String,
    val sample: String,
    val tag: String,
    val transform: (String) -> String
)

/**
 * Pure-Kotlin Unicode fancy keyboard font engine.
 * Converts ASCII Latin letters (and digits where the Unicode block defines them)
 * into styled Unicode characters so recipients see the chosen style in any chat.
 * Devanagari, emojis, punctuation, and whitespace are preserved untouched.
 */
object KeyboardFontRegistry {

    private fun mapAlphaDigits(
        text: String,
        upperMap: ((Char) -> String)? = null,
        lowerMap: ((Char) -> String)? = null,
        digitMap: ((Char) -> String)? = null
    ): String {
        val sb = StringBuilder(text.length * 2)
        for (ch in text) {
            when {
                ch in 'A'..'Z' && upperMap != null -> sb.append(upperMap(ch))
                ch in 'a'..'z' && lowerMap != null -> sb.append(lowerMap(ch))
                ch in '0'..'9' && digitMap != null -> sb.append(digitMap(ch))
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    private fun codePointOffset(base: Int, delta: Int): String =
        String(Character.toChars(base + delta))

    private fun mapRange(ch: Char, startChar: Char, baseCodePoint: Int): String =
        codePointOffset(baseCodePoint, ch - startChar)

    private val scriptUpperExceptions = mapOf(
        'B' to "\u212C",
        'E' to "\u2130",
        'F' to "\u2131",
        'H' to "\u210B",
        'I' to "\u2110",
        'L' to "\u2112",
        'M' to "\u2133",
        'R' to "\u211B"
    )

    private val scriptLowerExceptions = mapOf(
        'e' to "\u212F",
        'g' to "\u210A",
        'o' to "\u2134"
    )

    private val doubleStruckUpperExceptions = mapOf(
        'C' to "\u2102",
        'H' to "\u210D",
        'N' to "\u2115",
        'P' to "\u2119",
        'Q' to "\u211A",
        'R' to "\u211D",
        'Z' to "\u2124"
    )

    private val smallCapsMap = mapOf(
        'a' to "ᴀ", 'b' to "ʙ", 'c' to "ᴄ", 'd' to "ᴅ", 'e' to "ᴇ",
        'f' to "ꜰ", 'g' to "ɢ", 'h' to "ʜ", 'i' to "ɪ", 'j' to "ᴊ",
        'k' to "ᴋ", 'l' to "ʟ", 'm' to "ᴍ", 'n' to "ɴ", 'o' to "ᴏ",
        'p' to "ᴘ", 'q' to "ǫ", 'r' to "ʀ", 's' to "ꜱ", 't' to "ᴛ",
        'u' to "ᴜ", 'v' to "ᴠ", 'w' to "ᴡ", 'x' to "x", 'y' to "ʏ", 'z' to "ᴢ"
    )

    private val bubbleDigits = arrayOf("⓪", "①", "②", "③", "④", "⑤", "⑥", "⑦", "⑧", "⑨")

    val allStyles: List<KeyboardFontStyle> = listOf(
        KeyboardFontStyle(
            id = "normal",
            name = "Normal",
            sample = "Aa",
            tag = "Classic",
            transform = { it }
        ),
        KeyboardFontStyle(
            id = "bold",
            name = "Bold",
            sample = "𝐀𝐚",
            tag = "Strong",
            transform = { text ->
                mapAlphaDigits(
                    text,
                    upperMap = { mapRange(it, 'A', 0x1D400) },
                    lowerMap = { mapRange(it, 'a', 0x1D41A) },
                    digitMap = { mapRange(it, '0', 0x1D7CE) }
                )
            }
        ),
        KeyboardFontStyle(
            id = "italic",
            name = "Italic",
            sample = "𝐴𝑎",
            tag = "Sleek",
            transform = { text ->
                mapAlphaDigits(
                    text,
                    upperMap = { mapRange(it, 'A', 0x1D434) },
                    lowerMap = { if (it == 'h') "\u210E" else mapRange(it, 'a', 0x1D44E) }
                )
            }
        ),
        KeyboardFontStyle(
            id = "bold_italic",
            name = "Bold Italic",
            sample = "𝑨𝒂",
            tag = "Expressive",
            transform = { text ->
                mapAlphaDigits(
                    text,
                    upperMap = { mapRange(it, 'A', 0x1D468) },
                    lowerMap = { mapRange(it, 'a', 0x1D482) }
                )
            }
        ),
        KeyboardFontStyle(
            id = "script",
            name = "Script",
            sample = "𝒜𝒶",
            tag = "Cursive",
            transform = { text ->
                mapAlphaDigits(
                    text,
                    upperMap = { scriptUpperExceptions[it] ?: mapRange(it, 'A', 0x1D49C) },
                    lowerMap = { scriptLowerExceptions[it] ?: mapRange(it, 'a', 0x1D4B6) }
                )
            }
        ),
        KeyboardFontStyle(
            id = "bold_script",
            name = "Bold Script",
            sample = "𝓐𝓪",
            tag = "Vibe",
            transform = { text ->
                mapAlphaDigits(
                    text,
                    upperMap = { mapRange(it, 'A', 0x1D4D0) },
                    lowerMap = { mapRange(it, 'a', 0x1D4EA) }
                )
            }
        ),
        KeyboardFontStyle(
            id = "monospace",
            name = "Mono",
            sample = "𝙰𝚊",
            tag = "Typewriter",
            transform = { text ->
                mapAlphaDigits(
                    text,
                    upperMap = { mapRange(it, 'A', 0x1D670) },
                    lowerMap = { mapRange(it, 'a', 0x1D68A) },
                    digitMap = { mapRange(it, '0', 0x1D7F6) }
                )
            }
        ),
        KeyboardFontStyle(
            id = "double_struck",
            name = "Outline",
            sample = "𝔸𝕒",
            tag = "Luxury",
            transform = { text ->
                mapAlphaDigits(
                    text,
                    upperMap = { doubleStruckUpperExceptions[it] ?: mapRange(it, 'A', 0x1D538) },
                    lowerMap = { mapRange(it, 'a', 0x1D552) },
                    digitMap = { mapRange(it, '0', 0x1D7D8) }
                )
            }
        ),
        KeyboardFontStyle(
            id = "small_caps",
            name = "Small Caps",
            sample = "ᴀᴀ",
            tag = "Clean",
            transform = { text ->
                mapAlphaDigits(
                    text,
                    lowerMap = { smallCapsMap[it] ?: it.toString() }
                )
            }
        ),
        KeyboardFontStyle(
            id = "bubble",
            name = "Bubble",
            sample = "Ⓐⓐ",
            tag = "Playful",
            transform = { text ->
                mapAlphaDigits(
                    text,
                    upperMap = { codePointOffset(0x24B6, it - 'A') },
                    lowerMap = { codePointOffset(0x24D0, it - 'a') },
                    digitMap = { bubbleDigits[it - '0'] }
                )
            }
        ),
        KeyboardFontStyle(
            id = "vaporwave",
            name = "Wide",
            sample = "Ａａ",
            tag = "Aesthetic",
            transform = { text ->
                mapAlphaDigits(
                    text,
                    upperMap = { codePointOffset(0xFF21, it - 'A') },
                    lowerMap = { codePointOffset(0xFF41, it - 'a') },
                    digitMap = { codePointOffset(0xFF10, it - '0') }
                )
            }
        ),
        KeyboardFontStyle(
            id = "square",
            name = "Boxed",
            sample = "🅰🅰",
            tag = "Neon",
            transform = { text ->
                mapAlphaDigits(
                    text,
                    upperMap = { codePointOffset(0x1F170, it - 'A') },
                    lowerMap = { codePointOffset(0x1F170, it - 'a') }
                )
            }
        )
    )

    fun byId(id: String): KeyboardFontStyle =
        allStyles.firstOrNull { it.id == id } ?: allStyles.first()

    fun apply(text: String, styleId: String): String {
        if (text.isEmpty() || styleId == "normal") return text
        return byId(styleId).transform(text)
    }
}
