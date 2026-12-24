package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.data.model.BubbleShapeType
import com.example.data.model.ChatCustomizationPrefs
import com.example.data.model.WallpaperType

@Immutable
data class ResolvedChatVibeStyle(
    val themeSpec: ChatVibeThemeSpec,
    val background: Color,
    val gradientStart: Color,
    val gradientEnd: Color,
    val useGradient: Boolean,
    val sentBubble: Color,
    val onSentBubble: Color,
    val receivedBubble: Color,
    val onReceivedBubble: Color,
    val bubbleShape: BubbleShapeType,
    val wallpaper: WallpaperType,
    val fontFamily: FontFamily,
    val fontSizeScale: Float
)

val LocalChatVibeStyle = staticCompositionLocalOf {
    val defaultTheme = ChatVibeThemeRegistry.themes.first()
    ResolvedChatVibeStyle(
        themeSpec = defaultTheme,
        background = defaultTheme.background,
        gradientStart = defaultTheme.gradientStart,
        gradientEnd = defaultTheme.gradientEnd,
        useGradient = true,
        sentBubble = defaultTheme.sentBubble,
        onSentBubble = defaultTheme.onSentBubble,
        receivedBubble = defaultTheme.receivedBubble,
        onReceivedBubble = defaultTheme.onReceivedBubble,
        bubbleShape = BubbleShapeType.TAIL,
        wallpaper = WallpaperType.NONE,
        fontFamily = ChatVibeFontRegistry.fonts.first().fontFamily,
        fontSizeScale = 1.0f
    )
}

private fun contrastingContentColor(background: Color): Color =
    if (background.luminance() > 0.45f) Color(0xFF12141E) else Color(0xFFFFFFFF)

fun resolveChatVibeStyle(prefs: ChatCustomizationPrefs): ResolvedChatVibeStyle {
    val base = ChatVibeThemeRegistry.byId(prefs.selectedThemeId)
    val fontSpec = ChatVibeFontRegistry.byId(prefs.selectedFontId)
    val bg = if (prefs.useCustomColors) {
        ChatVibeThemeRegistry.parseHexColor(prefs.customBgColorHex, base.background)
    } else base.background
    val gradStart = if (prefs.useCustomColors && prefs.useCustomGradient) {
        ChatVibeThemeRegistry.parseHexColor(prefs.customGradientStartHex, base.gradientStart)
    } else base.gradientStart
    val gradEnd = if (prefs.useCustomColors && prefs.useCustomGradient) {
        ChatVibeThemeRegistry.parseHexColor(prefs.customGradientEndHex, base.gradientEnd)
    } else base.gradientEnd
    val sent = if (prefs.useCustomColors) {
        ChatVibeThemeRegistry.parseHexColor(prefs.customSentBubbleHex, base.sentBubble)
    } else base.sentBubble
    val received = if (prefs.useCustomColors) {
        ChatVibeThemeRegistry.parseHexColor(prefs.customReceivedBubbleHex, base.receivedBubble)
    } else base.receivedBubble

    return ResolvedChatVibeStyle(
        themeSpec = base,
        background = bg,
        gradientStart = gradStart,
        gradientEnd = gradEnd,
        useGradient = if (prefs.useCustomColors) prefs.useCustomGradient else true,
        sentBubble = sent,
        onSentBubble = if (prefs.useCustomColors) contrastingContentColor(sent) else base.onSentBubble,
        receivedBubble = received,
        onReceivedBubble = if (prefs.useCustomColors) contrastingContentColor(received) else base.onReceivedBubble,
        bubbleShape = prefs.bubbleShape,
        wallpaper = prefs.wallpaper,
        fontFamily = fontSpec.fontFamily,
        fontSizeScale = prefs.fontSizeScale.coerceIn(0.85f, 1.35f)
    )
}

fun buildChatVibeTypography(fontFamily: FontFamily, scale: Float): Typography = Typography(
    displayLarge = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Bold, fontSize = (34f * scale).sp, lineHeight = (40f * scale).sp),
    headlineMedium = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Bold, fontSize = (24f * scale).sp, lineHeight = (30f * scale).sp),
    headlineSmall = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.SemiBold, fontSize = (20f * scale).sp, lineHeight = (26f * scale).sp),
    titleLarge = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.SemiBold, fontSize = (18f * scale).sp, lineHeight = (24f * scale).sp),
    titleMedium = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.SemiBold, fontSize = (16f * scale).sp, lineHeight = (22f * scale).sp),
    titleSmall = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Medium, fontSize = (14f * scale).sp, lineHeight = (20f * scale).sp),
    bodyLarge = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Normal, fontSize = (15.5f * scale).sp, lineHeight = (22f * scale).sp),
    bodyMedium = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Normal, fontSize = (14f * scale).sp, lineHeight = (20f * scale).sp),
    bodySmall = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Normal, fontSize = (12.5f * scale).sp, lineHeight = (17f * scale).sp),
    labelLarge = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.SemiBold, fontSize = (14f * scale).sp, lineHeight = (18f * scale).sp),
    labelMedium = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Medium, fontSize = (12f * scale).sp, lineHeight = (16f * scale).sp),
    labelSmall = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Medium, fontSize = (11f * scale).sp, lineHeight = (14f * scale).sp)
)

@Composable
fun ChatVibeTheme(
    customization: ChatCustomizationPrefs,
    content: @Composable () -> Unit
) {
    val style = resolveChatVibeStyle(customization)
    val t = style.themeSpec
    val isDarkBg = style.background.luminance() < 0.35f
    val colorScheme = if (isDarkBg) {
        darkColorScheme(
            primary = t.primary,
            onPrimary = contrastingContentColor(t.primary),
            secondary = t.secondary,
            onSecondary = contrastingContentColor(t.secondary),
            background = style.background,
            onBackground = if (t.isDark) t.onBackground else Color(0xFFF3F4FF),
            surface = t.surface,
            onSurface = if (t.isDark) t.onBackground else Color(0xFFF3F4FF),
            surfaceVariant = t.surfaceVariant,
            onSurfaceVariant = if (t.isDark) t.onSurfaceVariant else Color(0xFFB3B8D4),
            outlineVariant = t.accentOutline,
            error = Color(0xFFFF6B7A)
        )
    } else {
        lightColorScheme(
            primary = t.primary,
            onPrimary = contrastingContentColor(t.primary),
            secondary = t.secondary,
            onSecondary = contrastingContentColor(t.secondary),
            background = style.background,
            onBackground = if (!t.isDark) t.onBackground else Color(0xFF15182B),
            surface = t.surface,
            onSurface = if (!t.isDark) t.onBackground else Color(0xFF15182B),
            surfaceVariant = t.surfaceVariant,
            onSurfaceVariant = if (!t.isDark) t.onSurfaceVariant else Color(0xFF5A627D),
            outlineVariant = t.accentOutline,
            error = Color(0xFFDC2626)
        )
    }

    val typography = buildChatVibeTypography(style.fontFamily, style.fontSizeScale)

    CompositionLocalProvider(LocalChatVibeStyle provides style) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content
        )
    }
}
