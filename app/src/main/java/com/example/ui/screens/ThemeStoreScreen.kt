package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.BubbleShapeType
import com.example.data.model.ChatCustomizationPrefs
import com.example.data.model.ThemeCategory
import com.example.data.model.WallpaperType
import com.example.ui.components.bubbleShapeFor
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.ChatVibeThemeRegistry
import com.example.ui.theme.ChatVibeThemeSpec
import com.example.ui.theme.resolveChatVibeStyle

@Composable
fun ThemeStoreScreen(
    language: AppLanguage,
    currentPrefs: ChatCustomizationPrefs,
    onBack: () -> Unit,
    onSave: (ChatCustomizationPrefs) -> Unit,
    onReset: () -> Unit
) {
    val strings = LocalStrings.current
    var draft by remember(currentPrefs) { mutableStateOf(currentPrefs) }
    var selectedCategory by remember { mutableStateOf(ThemeCategory.ALL) }

    val filteredThemes = remember(selectedCategory) {
        if (selectedCategory == ThemeCategory.ALL) ChatVibeThemeRegistry.themes
        else ChatVibeThemeRegistry.themes.filter { it.category == selectedCategory }
    }

    val previewStyle = remember(draft) { resolveChatVibeStyle(draft) }

    BackHandler(onBack = onBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("theme_store_back")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(strings.themeStore, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("${ChatVibeThemeRegistry.themes.size} Themes • ${strings.livePreview}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = { onReset(); draft = ChatCustomizationPrefs() }) {
                Icon(Icons.Rounded.Refresh, contentDescription = strings.resetDefault)
            }
        }

        // Live Interactive Theme Preview
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(152.dp)
                .clip(RoundedCornerShape(22.dp))
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(22.dp))
                .then(
                    if (previewStyle.useGradient) {
                        Modifier.background(Brush.verticalGradient(listOf(previewStyle.gradientStart, previewStyle.gradientEnd, previewStyle.background)))
                    } else {
                        Modifier.background(previewStyle.background)
                    }
                )
        ) {
            when (draft.wallpaper) {
                WallpaperType.AURORA -> Image(
                    painter = painterResource(id = R.drawable.img_wallpaper_aurora_1797772211268),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize().alpha(0.55f),
                    contentScale = ContentScale.Crop
                )
                WallpaperType.PASTEL -> Image(
                    painter = painterResource(id = R.drawable.img_wallpaper_pastel_1797772211671),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize().alpha(0.75f),
                    contentScale = ContentScale.Crop
                )
                WallpaperType.LUXURY -> Image(
                    painter = painterResource(id = R.drawable.img_wallpaper_luxury_1797772212662),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize().alpha(0.6f),
                    contentScale = ContentScale.Crop
                )
                else -> Unit
            }
            Column(
                modifier = Modifier.fillMaxSize().padding(14.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Surface(
                    shape = bubbleShapeFor(draft.bubbleShape, false),
                    color = previewStyle.receivedBubble,
                    modifier = Modifier.align(Alignment.Start)
                ) {
                    Text(
                        if (language == AppLanguage.HI) "नमस्ते! नई थीम कैसी है? ✨" else "Hey! How does this vibe look? ✨",
                        color = previewStyle.onReceivedBubble,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                    )
                }
                Spacer(Modifier.height(10.dp))
                Surface(
                    shape = bubbleShapeFor(draft.bubbleShape, true),
                    color = previewStyle.sentBubble,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text(
                        if (language == AppLanguage.HI) "कमाल लग रही है! 💜" else "Looks super clean & smooth! 💜",
                        color = previewStyle.onSentBubble,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Category filter chips
            item {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ThemeCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = cat == selectedCategory,
                            onClick = { selectedCategory = cat },
                            label = { Text(if (language == AppLanguage.HI) cat.labelHi else cat.labelEn) }
                        )
                    }
                }
            }

            // Themes Grid-like rows (2 per row)
            items(filteredThemes.chunked(2)) { pair ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    pair.forEach { spec ->
                        ThemePresetCard(
                            spec = spec,
                            language = language,
                            selected = draft.selectedThemeId == spec.id && !draft.useCustomColors,
                            onClick = {
                                draft = draft.copy(
                                    selectedThemeId = spec.id,
                                    useCustomColors = false
                                )
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }

            // Bubble Shapes
            item {
                Text(strings.bubbleShape, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(BubbleShapeType.entries) { shapeType ->
                        FilterChip(
                            selected = draft.bubbleShape == shapeType,
                            onClick = { draft = draft.copy(bubbleShape = shapeType) },
                            label = { Text(if (language == AppLanguage.HI) shapeType.labelHi else shapeType.labelEn) }
                        )
                    }
                }
            }

            // Wallpapers
            item {
                Text(strings.wallpaper, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(WallpaperType.entries) { wp ->
                        val selected = draft.wallpaper == wp
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .width(84.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable { draft = draft.copy(wallpaper = wp) }
                                .padding(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(72.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(previewStyle.gradientStart),
                                contentAlignment = Alignment.Center
                            ) {
                                when (wp) {
                                    WallpaperType.AURORA -> Image(
                                        painter = painterResource(id = R.drawable.img_wallpaper_aurora_1797772211268),
                                        contentDescription = wp.labelEn,
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                    WallpaperType.PASTEL -> Image(
                                        painter = painterResource(id = R.drawable.img_wallpaper_pastel_1797772211671),
                                        contentDescription = wp.labelEn,
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                    WallpaperType.LUXURY -> Image(
                                        painter = painterResource(id = R.drawable.img_wallpaper_luxury_1797772212662),
                                        contentDescription = wp.labelEn,
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                    else -> Text(
                                        when (wp) {
                                            WallpaperType.SUBTLE_DOTS -> "•••"
                                            WallpaperType.GRID_LINES -> "###"
                                            else -> "Default"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = previewStyle.themeSpec.onBackground
                                    )
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = if (language == AppLanguage.HI) wp.labelHi else wp.labelEn,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Custom Colors & Gradient Section
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(strings.customColors, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Switch(
                                checked = draft.useCustomColors,
                                onCheckedChange = { draft = draft.copy(useCustomColors = it) }
                            )
                        }
                        if (draft.useCustomColors) {
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(strings.useGradient, style = MaterialTheme.typography.bodyMedium)
                                Switch(
                                    checked = draft.useCustomGradient,
                                    onCheckedChange = { draft = draft.copy(useCustomGradient = it) }
                                )
                            }
                            ColorSwatchPickerRow(strings.backgroundHex, draft.customBgColorHex) { hex ->
                                draft = draft.copy(customBgColorHex = hex, customGradientStartHex = hex)
                            }
                            if (draft.useCustomGradient) {
                                ColorSwatchPickerRow("Gradient End", draft.customGradientEndHex) { hex ->
                                    draft = draft.copy(customGradientEndHex = hex)
                                }
                            }
                            ColorSwatchPickerRow(strings.sentBubbleColor, draft.customSentBubbleHex) { hex ->
                                draft = draft.copy(customSentBubbleHex = hex)
                            }
                            ColorSwatchPickerRow(strings.receivedBubbleColor, draft.customReceivedBubbleHex) { hex ->
                                draft = draft.copy(customReceivedBubbleHex = hex)
                            }
                        }
                    }
                }
            }
        }

        // Bottom Save Bar
        Surface(tonalElevation = 4.dp, color = MaterialTheme.colorScheme.surface) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = { onReset(); draft = ChatCustomizationPrefs() },
                    modifier = Modifier.weight(1f).height(50.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(strings.resetDefault)
                }
                Button(
                    onClick = { onSave(draft) },
                    modifier = Modifier.weight(1.4f).height(50.dp).testTag("save_theme_button"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(strings.saveTheme)
                }
            }
        }
    }
}

@Composable
private fun ThemePresetCard(
    spec: ChatVibeThemeSpec,
    language: AppLanguage,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .border(
                width = if (selected) 2.5.dp else 1.dp,
                color = if (selected) spec.primary else MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(18.dp)
            )
            .clickable(onClick = onClick)
            .testTag("theme_card_${spec.id}"),
        shape = RoundedCornerShape(18.dp),
        color = spec.surface
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(62.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Brush.linearGradient(listOf(spec.gradientStart, spec.gradientEnd)))
                    .padding(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 48.dp, height = 16.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(spec.receivedBubble)
                        .align(Alignment.TopStart)
                )
                Box(
                    modifier = Modifier
                        .size(width = 54.dp, height = 16.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(spec.sentBubble)
                        .align(Alignment.BottomEnd)
                )
                if (selected) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(spec.primary)
                            .align(Alignment.TopEnd),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Check, contentDescription = "Selected", tint = Color.White, modifier = Modifier.size(14.dp))
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = if (language == AppLanguage.HI) spec.nameHi else spec.nameEn,
                style = MaterialTheme.typography.titleSmall,
                color = spec.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (language == AppLanguage.HI) spec.category.labelHi else spec.category.labelEn,
                style = MaterialTheme.typography.labelSmall,
                color = spec.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ColorSwatchPickerRow(
    label: String,
    selectedHex: String,
    onPick: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ChatVibeThemeRegistry.customColorSwatches.forEach { hex ->
                val color = ChatVibeThemeRegistry.parseHexColor(hex, Color.Gray)
                val isSelected = selectedHex.equals(hex, ignoreCase = true)
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable { onPick(hex) },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(
                                width = if (isSelected) 3.dp else 1.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.35f),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}
