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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.BatteryStd
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.flashlight.DeviceBatteryStatus
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.GoldVipGlow
import com.example.ui.theme.GoldVipPrimary
import com.example.ui.theme.GoldVipSecondary
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.ObsidianSurfaceVariant
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun TopBarHeader(
    isSubscribed: Boolean,
    batteryStatus: DeviceBatteryStatus,
    onVipBadgeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("top_bar_header"),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // App Title & Status Indicator
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            listOf(GoldVipSecondary, GoldVipPrimary)
                        )
                    )
                    .padding(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.FlashOn,
                    contentDescription = "Torch Icon",
                    tint = ObsidianBackground,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column {
                Text(
                    text = "SCAMTORCII PRO",
                    fontWeight = FontWeight.Black,
                    fontSize = 17.sp,
                    color = TextPrimary,
                    letterSpacing = 0.8.sp
                )
                Text(
                    text = "DEV: 𓃠Ｒ𝔸𝐉𓃠",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = GoldVipPrimary
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (isSubscribed) CyberCyan else GoldVipPrimary)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isSubscribed) "PRO VIP UNLOCKED" else "3D AUTO-LIGHT ON",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isSubscribed) CyberCyan else GoldVipPrimary
                    )
                }
            }
        }

        // Battery Status & VIP Badge Button
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Battery & Temp Pill
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(ObsidianSurfaceVariant)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (batteryStatus.isCharging) Icons.Default.BatteryChargingFull else Icons.Default.BatteryStd,
                    contentDescription = "Battery",
                    tint = if (batteryStatus.levelPercentage < 20) Color(0xFFFF3B30) else CyberCyan,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "${batteryStatus.levelPercentage}%",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.Default.Thermostat,
                    contentDescription = "Temp",
                    tint = TextMuted,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "${batteryStatus.temperatureCelsius.toInt()}°C",
                    fontSize = 11.sp,
                    color = TextSecondary
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            // VIP Badge / Upgrade button
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        if (isSubscribed) {
                            Brush.horizontalGradient(listOf(CyberCyan, Color(0xFF00B0FF)))
                        } else {
                            Brush.horizontalGradient(listOf(GoldVipSecondary, GoldVipPrimary))
                        }
                    )
                    .clickable(onClick = onVipBadgeClick)
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .testTag("vip_badge_button"),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (isSubscribed) Icons.Default.WorkspacePremium else Icons.Default.Lock,
                        contentDescription = "VIP Badge",
                        tint = ObsidianBackground,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isSubscribed) "VIP PASS" else "₹599 PRO",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = ObsidianBackground
                    )
                }
            }
        }
    }
}
