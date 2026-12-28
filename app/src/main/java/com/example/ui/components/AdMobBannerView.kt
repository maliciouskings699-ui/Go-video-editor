package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.admob.AdMobConfig
import com.example.ui.theme.CloudyDarkSurface
import com.example.ui.theme.CloudySurfaceBorder
import com.example.ui.theme.CloudyTextPrimary
import com.example.ui.theme.CloudyTextTertiary
import com.example.ui.theme.GeminiBlueContainer
import com.example.ui.theme.GeminiBlueLight
import com.example.ui.theme.ProGoldContainer
import com.example.ui.theme.ProGoldInk

@Composable
fun AdMobBannerView(
    adConfig: AdMobConfig,
    onRemoveAdsClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .testTag("admob_banner_view")
            .clip(RoundedCornerShape(18.dp))
            .background(CloudyDarkSurface)
            .border(1.dp, CloudySurfaceBorder, RoundedCornerShape(18.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(ProGoldContainer)
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "AD",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = ProGoldInk
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column {
                    Text(
                        text = "Little sponsor note",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = CloudyTextPrimary
                    )
                    Text(
                        text = "Go ad-free & smoother with Basic or Standard",
                        fontSize = 10.sp,
                        color = CloudyTextTertiary,
                        maxLines = 1
                    )
                }
            }

            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(50))
                    .background(GeminiBlueContainer)
                    .clickable { onRemoveAdsClick() }
                    .padding(horizontal = 11.dp, vertical = 5.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No Ads",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = GeminiBlueLight
                )
            }
        }
    }
}
