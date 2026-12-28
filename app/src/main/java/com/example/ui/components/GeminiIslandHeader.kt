package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.billing.UserTier
import com.example.ui.theme.BasicTierContainer
import com.example.ui.theme.BasicTierInk
import com.example.ui.theme.CloudyDarkSurface
import com.example.ui.theme.CloudySurfaceBorder
import com.example.ui.theme.CloudyTextPrimary
import com.example.ui.theme.CloudyTextSecondary
import com.example.ui.theme.GeminiBlueContainer
import com.example.ui.theme.GeminiBlueDark
import com.example.ui.theme.GeminiBlueLight
import com.example.ui.theme.ProGoldContainer
import com.example.ui.theme.ProGoldInk

@Composable
fun GeminiIslandHeader(
    currentTier: UserTier,
    isCloudSynced: Boolean = true,
    isTempProActive: Boolean = false,
    onPaywallClick: () -> Unit = {},
    onCloudClick: () -> Unit = {}
) {
    val breathe by rememberInfiniteTransition(label = "cute_breathe").animateFloat(
        initialValue = 0.96f,
        targetValue = 1.03f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathe"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Soft matte pastel rounded-squircle emblem (zero harsh glow)
        Box(
            modifier = Modifier
                .size(44.dp)
                .scale(breathe)
                .clip(RoundedCornerShape(16.dp))
                .background(GeminiBlueContainer)
                .border(1.dp, CloudySurfaceBorder, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_gemini_island),
                contentDescription = "Go App Icon",
                tint = Color.Unspecified,
                modifier = Modifier.size(30.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Go",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = CloudyTextPrimary,
                    letterSpacing = (-0.3).sp
                )
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(GeminiBlueDark.copy(alpha = 0.7f))
                )
            }
            Text(
                text = "your cozy video studio",
                fontSize = 12.sp,
                color = CloudyTextSecondary,
                fontWeight = FontWeight.Normal
            )
        }

        // Cute matte pill badge for Plans
        val (bgColor, inkColor, badgeText, badgeIcon) = when {
            isTempProActive -> Quad(ProGoldContainer, ProGoldInk, "Standard", Icons.Rounded.AutoAwesome)
            currentTier == UserTier.FULL_PRO -> Quad(ProGoldContainer, ProGoldInk, "Standard", Icons.Rounded.WorkspacePremium)
            currentTier == UserTier.BASIC_PREMIUM -> Quad(BasicTierContainer, BasicTierInk, "Basic", Icons.Rounded.Favorite)
            else -> Quad(CloudyDarkSurface, GeminiBlueLight, "Plans", Icons.Rounded.WorkspacePremium)
        }

        Row(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("tier_upgrade_badge")
                .clip(RoundedCornerShape(50))
                .background(bgColor)
                .border(1.dp, CloudySurfaceBorder, RoundedCornerShape(50))
                .clickable { onPaywallClick() }
                .padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = badgeIcon,
                contentDescription = null,
                tint = inkColor,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = badgeText,
                color = inkColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.width(4.dp))

        IconButton(
            onClick = onCloudClick,
            modifier = Modifier
                .clip(CircleShape)
                .testTag("cloud_sync_header_button")
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(CloudyDarkSurface)
                    .border(1.dp, CloudySurfaceBorder, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isCloudSynced) Icons.Rounded.CloudDone else Icons.Rounded.CloudQueue,
                    contentDescription = "Cloud Sync",
                    tint = if (isCloudSynced) BasicTierInk else CloudyTextSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

private data class Quad<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)
