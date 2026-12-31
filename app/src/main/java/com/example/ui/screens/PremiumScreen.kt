package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.AddToHomeScreen
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.PremiumCatalog
import com.example.data.model.PremiumPlan
import com.example.data.model.PremiumSettings
import com.example.ui.components.ChatVibeBrandLogo
import com.example.ui.components.CustomShortcutHelper
import com.example.ui.components.PremiumGoldBrush

@Composable
fun PremiumScreen(
    premium: PremiumSettings,
    appName: String,
    userName: String,
    onBack: () -> Unit,
    onActivatePlan: (PremiumPlan) -> Unit,
    onCancelPremium: () -> Unit,
    onPickCustomBrandIcon: (Uri) -> Unit,
    onResetCustomBrandIcon: () -> Unit,
    onToggleGoldBadge: (Boolean) -> Unit,
    onToggleGoldRing: (Boolean) -> Unit,
    onToggleHdAudioBoost: (Boolean) -> Unit,
    onToggleStealthPrivacy: (Boolean) -> Unit,
    onOpenThemeStore: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    var selectedPlanId by remember(premium.planId) {
        mutableStateOf(premium.planId.ifBlank { "popular_79" })
    }
    val selectedPlan = remember(selectedPlanId) { PremiumCatalog.byId(selectedPlanId) }

    val iconPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onPickCustomBrandIcon(uri)
        }
    }

    BackHandler(onBack = onBack)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1A1204),
                        Color(0xFF110F18),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("premium_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
                Text(
                    text = "ChatVibe Premium",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    modifier = Modifier.weight(1f)
                )
                if (premium.isActive) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color(0xFFFFB300).copy(alpha = 0.22f)
                    ) {
                        Text(
                            text = "ACTIVE",
                            color = Color(0xFFFFD54F),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Hero Banner
                item {
                    Surface(
                        shape = RoundedCornerShape(26.dp),
                        color = Color.Transparent,
                        border = BorderStroke(1.5.dp, PremiumGoldBrush),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(
                                            Color(0xFF3E2908),
                                            Color(0xFF23182A),
                                            Color(0xFF171321)
                                        )
                                    )
                                )
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(58.dp)
                                    .clip(CircleShape)
                                    .background(PremiumGoldBrush),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.WorkspacePremium,
                                    contentDescription = "VIP Crown",
                                    tint = Color(0xFF2B1B00),
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                            Text(
                                text = "Sasta & Sabse Best Indian VIP",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color(0xFFFFD54F),
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "₹59/month se shuru • Apni pehchan banao",
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "ChatVibe ke samne apna photo lagao, Gold Verified Badge pao, Golden Story Ring, VIP Themes & Stealth Privacy unlock karo.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.8f),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                // Live Header Photo Preview Card
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AddAPhoto,
                                    contentDescription = null,
                                    tint = Color(0xFFFFB300)
                                )
                                Text(
                                    text = "Custom ChatVibe Header Icon",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            // Live preview box showing photo right next to "ChatVibe"
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    ChatVibeBrandLogo(
                                        title = appName,
                                        premium = premium.copy(isActive = true),
                                        iconSize = 38.dp
                                    )
                                    Spacer(Modifier.weight(1f))
                                    Text(
                                        text = "Live Preview",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = {
                                        if (premium.isActive) {
                                            iconPicker.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        } else {
                                            onShowMessage("Pehle ₹59–₹99/mo Premium activate karein, phir koi bhi photo lagayein!")
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFFFFB300),
                                        contentColor = Color(0xFF231600)
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("premium_pick_brand_photo_button")
                                ) {
                                    Icon(
                                        imageVector = if (premium.isActive) Icons.Rounded.AddAPhoto else Icons.Rounded.Lock,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = if (premium.hasCustomIcon) "Change Photo" else "Lagao Apna Photo",
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (premium.hasCustomIcon) {
                                    OutlinedButton(
                                        onClick = onResetCustomBrandIcon,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("premium_reset_brand_photo_button")
                                    ) {
                                        Icon(Icons.Rounded.Refresh, contentDescription = "Reset icon", modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Reset")
                                    }
                                }
                            }

                            if (premium.isActive && premium.hasCustomIcon) {
                                OutlinedButton(
                                    onClick = {
                                        CustomShortcutHelper.pinCustomIconShortcut(
                                            context = context,
                                            label = appName,
                                            imagePath = premium.customBrandIconPath
                                        ) { _, msg ->
                                            onShowMessage(msg)
                                        }
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("premium_pin_home_icon_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AddToHomeScreen,
                                        contentDescription = null,
                                        tint = Color(0xFFFFB300),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text("Home Screen par Lagao (Bahar Icon)", fontWeight = FontWeight.Bold)
                                }
                                Text(
                                    text = "Note: Android security rules ke karan main app-drawer icon ko gallery photo se auto-replace nahi kiya ja sakta. Upar wale button se aapka custom photo real Home-Screen shortcut icon bankar bahar lag jayega, aur app splash + header mein bhi dikhega!",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Active controls when Premium is unlocked
                if (premium.isActive) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Your Active VIP Perks ($userName)",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                PremiumPerkToggleRow(
                                    icon = Icons.Rounded.Verified,
                                    title = "Gold Verified Badge",
                                    subtitle = "Header aur profile naam ke samne Gold tick",
                                    checked = premium.showGoldBadge,
                                    onCheckedChange = onToggleGoldBadge
                                )
                                PremiumPerkToggleRow(
                                    icon = Icons.Rounded.AutoAwesome,
                                    title = "Golden Avatar & Story Ring",
                                    subtitle = "Aapki DP aur story sabse alag chamkegi",
                                    checked = premium.showGoldRing,
                                    onCheckedChange = onToggleGoldRing
                                )
                                PremiumPerkToggleRow(
                                    icon = Icons.Rounded.GraphicEq,
                                    title = "HD Audio & Priority Reels",
                                    subtitle = "Best clarity song preview aur faster refresh",
                                    checked = premium.hdAudioBoost,
                                    onCheckedChange = onToggleHdAudioBoost
                                )
                                PremiumPerkToggleRow(
                                    icon = Icons.Rounded.VisibilityOff,
                                    title = "Stealth Privacy Plus",
                                    subtitle = "1-tap mein Online, Last Seen & Blue Tick hide",
                                    checked = premium.stealthPrivacy,
                                    onCheckedChange = onToggleStealthPrivacy
                                )
                                OutlinedButton(
                                    onClick = onOpenThemeStore,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth().height(48.dp)
                                ) {
                                    Icon(Icons.Rounded.Palette, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Open VIP Theme & Font Store", fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }

                // Affordable Indian Plans
                item {
                    Text(
                        text = "Choose Your Plan (₹59–₹99 / month)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                items(PremiumCatalog.plans, key = { it.id }) { plan ->
                    val isSelected = plan.id == selectedPlanId
                    val isCurrent = premium.isActive && premium.planId == plan.id
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (isSelected) Color(0xFF2F230C) else MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                        border = if (isSelected) {
                            BorderStroke(2.dp, PremiumGoldBrush)
                        } else {
                            BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedPlanId = plan.id }
                            .testTag("premium_plan_${plan.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = plan.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                    val pill = if (isCurrent) "ACTIVE" else plan.badgeText
                                    if (!pill.isNullOrBlank()) {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (isCurrent) Color(0xFF16A34A) else Color(0xFFFFB300)
                                        ) {
                                            Text(
                                                text = pill,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = if (isCurrent) Color.White else Color(0xFF261800),
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = plan.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isSelected) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = plan.effectiveMonthlyLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFFFB300),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "₹${plan.priceRupees}",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isSelected) Color(0xFFFFD54F) else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = plan.periodLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSelected) Color.White.copy(alpha = 0.72f) else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Benefits checklist
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Kyun lein ChatVibe Premium?",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            BenefitLine(Icons.Rounded.AddAPhoto, "ChatVibe logo ke samne apna photo lagao")
                            BenefitLine(Icons.Rounded.Verified, "Naam & header mein Gold Verified VIP badge")
                            BenefitLine(Icons.Rounded.AutoAwesome, "Golden Story Ring & Profile DP glow")
                            BenefitLine(Icons.Rounded.Palette, "Royal VIP Themes, Gradients & Stylish Fonts")
                            BenefitLine(Icons.Rounded.GraphicEq, "Full 45s HD Audio Cut & Fast Reel Shuffle")
                            BenefitLine(Icons.Rounded.Shield, "Stealth Privacy Plus: 1-tap Online/Blue Tick hide")
                            BenefitLine(Icons.Rounded.CheckCircle, "Clean ad-free experience • Cancel anytime")
                        }
                    }
                }

                item {
                    Text(
                        text = "Preview unlock mode: abhi koi payment nahi kat raha hai — sabhi Premium features turant try karein. Live UPI / Google Play Billing launch se pehle connect hoga.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.65f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                if (premium.isActive) {
                    item {
                        TextButton(
                            onClick = onCancelPremium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("premium_cancel_button")
                        ) {
                            Text("Disable Premium Preview", color = Color(0xFFFF8A80))
                        }
                    }
                }

                item { Spacer(Modifier.height(12.dp)) }
            }

            // Sticky CTA Bottom Bar
            Surface(
                color = Color(0xFF14101B).copy(alpha = 0.98f),
                tonalElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column {
                        Text(
                            text = selectedPlan.title,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.72f)
                        )
                        Text(
                            text = "₹${selectedPlan.priceRupees}${selectedPlan.periodLabel}",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color(0xFFFFD54F),
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Button(
                        onClick = { onActivatePlan(selectedPlan) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFFFB300),
                            contentColor = Color(0xFF231600)
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("premium_activate_button")
                    ) {
                        Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (premium.isActive && premium.planId == selectedPlan.id) {
                                "Active Plan"
                            } else if (premium.isActive) {
                                "Switch Plan"
                            } else {
                                "Activate Preview"
                            },
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BenefitLine(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(Color(0xFFFFB300).copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = Color(0xFFFFB300), modifier = Modifier.size(18.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun PremiumPerkToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = Color(0xFFFFB300), modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
