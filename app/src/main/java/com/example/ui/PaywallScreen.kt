package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.billing.BillingManager
import com.example.billing.BillingState
import com.example.billing.UserTier
import com.example.ui.theme.BasicTierContainer
import com.example.ui.theme.BasicTierGreen
import com.example.ui.theme.BasicTierInk
import com.example.ui.theme.CloudyDarkBg
import com.example.ui.theme.CloudyDarkSurface
import com.example.ui.theme.CloudySurfaceBorder
import com.example.ui.theme.CloudyTextPrimary
import com.example.ui.theme.CloudyTextSecondary
import com.example.ui.theme.CloudyTextTertiary
import com.example.ui.theme.GeminiBlueContainer
import com.example.ui.theme.GeminiBlueDark
import com.example.ui.theme.ProGold
import com.example.ui.theme.ProGoldContainer
import com.example.ui.theme.ProGoldInk

@Composable
fun PaywallScreen(
    billingManager: BillingManager,
    billingState: BillingState,
    onWatchRewardedAdClick: () -> Unit = {},
    onClose: () -> Unit
) {
    var purchaseMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CloudyDarkBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("paywall_screen_root")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onClose,
                modifier = Modifier.testTag("paywall_close_btn")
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
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close",
                        tint = CloudyTextPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Text(
                text = "Plans",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = CloudyTextPrimary
            )

            TextButton(
                onClick = {
                    billingManager.restorePurchases { _, msg -> purchaseMessage = msg }
                },
                modifier = Modifier.testTag("restore_purchases_btn")
            ) {
                Text(text = "Restore", color = GeminiBlueDark, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 16.dp)
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(GeminiBlueContainer)
                            .border(1.dp, CloudySurfaceBorder, RoundedCornerShape(24.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_gemini_island),
                            contentDescription = null,
                            tint = Color.Unspecified,
                            modifier = Modifier.size(46.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "No Ads. Smoother Edits.",
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold,
                        color = CloudyTextPrimary,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "pick a cozy plan for ad-free editing and faster performance",
                        fontSize = 13.sp,
                        color = CloudyTextSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                }
            }

            if (billingState.currentTier != UserTier.FREE) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 14.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(BasicTierContainer)
                            .border(1.dp, BasicTierGreen.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
                            .padding(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Check, contentDescription = null, tint = BasicTierInk)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Active: ${billingState.currentTier.title}",
                                    fontWeight = FontWeight.Bold,
                                    color = CloudyTextPrimary,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = "Ad-free & boosted performance enabled",
                                    color = BasicTierInk,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }

            // Tier 1: Basic Plan (₹19)
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 14.dp)
                        .testTag("basic_tier_card"),
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(containerColor = CloudyDarkSurface),
                    border = BorderStroke(1.dp, BasicTierGreen.copy(alpha = 0.6f)),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(BasicTierContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Favorite,
                                        contentDescription = null,
                                        tint = BasicTierInk,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Basic Plan",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = CloudyTextPrimary
                                    )
                                    Text(
                                        text = "ad-free + smoother timeline",
                                        fontSize = 11.sp,
                                        color = CloudyTextSecondary
                                    )
                                }
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "₹19",
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BasicTierInk
                                )
                                Text(
                                    text = "one-time",
                                    fontSize = 10.sp,
                                    color = CloudyTextSecondary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        PaywallFeatureRow(text = "Removes all banner & export ads", active = true)
                        PaywallFeatureRow(text = "Watermark-free lossless exports", active = true)
                        PaywallFeatureRow(text = "Faster timeline & export performance", active = true)
                        PaywallFeatureRow(text = "Smooth offline speed & trimming", active = true)
                        PaywallFeatureRow(text = "Priority engine, AI tools & cloud backup", active = false)

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = {
                                billingManager.purchaseTier(UserTier.BASIC_PREMIUM) { _, msg ->
                                    purchaseMessage = msg
                                }
                            },
                            enabled = billingState.currentTier != UserTier.BASIC_PREMIUM && billingState.currentTier != UserTier.FULL_PRO,
                            colors = ButtonDefaults.buttonColors(containerColor = BasicTierGreen),
                            shape = RoundedCornerShape(50),
                            elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("buy_basic_tier_btn")
                        ) {
                            Text(
                                text = if (billingState.currentTier == UserTier.BASIC_PREMIUM) "Current Plan" else "Get Basic • ₹19",
                                color = CloudyTextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }

            // Tier 2: Standard Plan (₹49)
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 18.dp)
                        .testTag("pro_tier_card"),
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(containerColor = ProGoldContainer.copy(alpha = 0.55f)),
                    border = BorderStroke(1.5.dp, ProGold.copy(alpha = 0.85f)),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(CloudyDarkSurface),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.WorkspacePremium,
                                        contentDescription = null,
                                        tint = ProGoldInk,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "Standard Plan",
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = CloudyTextPrimary
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50))
                                                .background(ProGold)
                                                .padding(horizontal = 7.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = "BEST",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = CloudyTextPrimary
                                            )
                                        }
                                    }
                                    Text(
                                        text = "zero ads + max speed & AI",
                                        fontSize = 11.sp,
                                        color = ProGoldInk
                                    )
                                }
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "₹49",
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ProGoldInk
                                )
                                Text(
                                    text = "lifetime",
                                    fontSize = 10.sp,
                                    color = CloudyTextSecondary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        PaywallFeatureRow(text = "Everything in Basic (zero ads, no watermark)", active = true)
                        PaywallFeatureRow(text = "Priority rendering & max engine performance", active = true)
                        PaywallFeatureRow(text = "Lossless 4K / 8K pass-through export", active = true)
                        PaywallFeatureRow(text = "Smart Auto-Cut, Quiet Trim & Auto Captions", active = true)
                        PaywallFeatureRow(text = "Cloud backup & multi-device sync", active = true)
                        PaywallFeatureRow(text = "Unlimited layers & cozy matte filters", active = true)

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = {
                                billingManager.purchaseTier(UserTier.FULL_PRO) { _, msg ->
                                    purchaseMessage = msg
                                }
                            },
                            enabled = billingState.currentTier != UserTier.FULL_PRO,
                            colors = ButtonDefaults.buttonColors(containerColor = ProGold),
                            shape = RoundedCornerShape(50),
                            elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("buy_pro_tier_btn")
                        ) {
                            Text(
                                text = if (billingState.currentTier == UserTier.FULL_PRO) "Standard Active" else "Get Standard • ₹49",
                                color = CloudyTextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }

            // Little performance note card
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(CloudyDarkSurface)
                        .border(1.dp, CloudySurfaceBorder, RoundedCornerShape(20.dp))
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Speed,
                        contentDescription = null,
                        tint = GeminiBlueDark,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Both plans remove ads completely and give you faster, smoother video playback and export.",
                        fontSize = 12.sp,
                        color = CloudyTextSecondary
                    )
                }
            }

            purchaseMessage?.let { msg ->
                item {
                    Text(
                        text = msg,
                        color = BasicTierInk,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun PaywallFeatureRow(text: String, active: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (active) Icons.Rounded.Check else Icons.Rounded.Close,
            contentDescription = null,
            tint = if (active) BasicTierInk else CloudyTextTertiary,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = text,
            fontSize = 12.sp,
            color = if (active) CloudyTextPrimary else CloudyTextTertiary
        )
    }
}
