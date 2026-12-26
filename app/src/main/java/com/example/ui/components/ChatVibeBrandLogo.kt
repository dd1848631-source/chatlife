package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.PremiumSettings
import java.io.File

val PremiumGoldBrush: Brush = Brush.linearGradient(
    colors = listOf(Color(0xFFFFD54F), Color(0xFFFF9800), Color(0xFFFFE082))
)

/**
 * Renders the brand icon in front of "ChatVibe". When Premium is active and the user
 * has picked a custom photo, that photo appears inside a golden ring right beside ChatVibe.
 */
@Composable
fun ChatVibeBrandLogo(
    title: String,
    premium: PremiumSettings,
    modifier: Modifier = Modifier,
    iconSize: Dp = 32.dp,
    onClick: (() -> Unit)? = null
) {
    val customFile = remember(premium.customBrandIconPath) {
        premium.customBrandIconPath?.takeIf { it.isNotBlank() }?.let { path ->
            File(path).takeIf { it.exists() && it.length() > 0L }
        }
    }
    val useCustomPhoto = premium.isActive && customFile != null
    val rowModifier = if (onClick != null) {
        modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(end = 6.dp, top = 2.dp, bottom = 2.dp)
    } else {
        modifier
    }

    Row(
        modifier = rowModifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(iconSize)
                .clip(if (useCustomPhoto) CircleShape else RoundedCornerShape(10.dp))
                .then(
                    if (premium.isActive) {
                        Modifier.border(
                            width = 2.dp,
                            brush = PremiumGoldBrush,
                            shape = if (useCustomPhoto) CircleShape else RoundedCornerShape(10.dp)
                        )
                    } else {
                        Modifier
                    }
                )
                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)),
            contentAlignment = Alignment.Center
        ) {
            if (useCustomPhoto && customFile != null) {
                AsyncImage(
                    model = customFile,
                    contentDescription = "Custom ChatVibe icon",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(iconSize - 3.dp)
                        .clip(CircleShape)
                )
            } else {
                Image(
                    painter = painterResource(id = R.drawable.ic_chatvibe_logo_1797772211464),
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(iconSize)
                        .clip(RoundedCornerShape(10.dp))
                )
            }
        }

        Spacer(Modifier.width(9.dp))

        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        if (premium.isActive && premium.showGoldBadge) {
            Spacer(Modifier.width(6.dp))
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color(0xFFFFB300).copy(alpha = 0.22f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WorkspacePremium,
                        contentDescription = "Premium active",
                        tint = Color(0xFFFFB300),
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "VIP",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFFFA000)
                    )
                }
            }
        }
    }
}

@Composable
fun PremiumGoldBadge(
    modifier: Modifier = Modifier,
    size: Dp = 18.dp
) {
    Icon(
        imageVector = Icons.Rounded.Verified,
        contentDescription = "ChatVibe Premium Verified",
        tint = Color(0xFFFFB300),
        modifier = modifier.size(size)
    )
}
