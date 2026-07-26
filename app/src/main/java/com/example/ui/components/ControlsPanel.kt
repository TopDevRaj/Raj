package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Support
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.flashlight.BeamColor
import com.example.flashlight.LightMode
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.GoldVipPrimary
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceVariant
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ControlsPanel(
    lightMode: LightMode,
    strobeFreqHz: Int,
    brightness: Float,
    beamColor: BeamColor,
    isSubscribed: Boolean,
    onModeSelect: (LightMode) -> Unit,
    onStrobeFreqChange: (Int) -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onBeamColorSelect: (BeamColor) -> Unit,
    onOpenPaywall: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
        shape = RoundedCornerShape(24.dp),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .border(1.dp, ObsidianSurfaceVariant, RoundedCornerShape(24.dp))
            .testTag("controls_panel_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Mode Selector Row
            Text(
                text = "LIGHT MODE",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = GoldVipPrimary,
                letterSpacing = 0.8.sp
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ModePillButton(
                    title = "BEAM",
                    icon = Icons.Default.FlashOn,
                    isSelected = lightMode == LightMode.NORMAL,
                    isLocked = false,
                    onClick = { onModeSelect(LightMode.NORMAL) },
                    modifier = Modifier.weight(1f)
                )

                ModePillButton(
                    title = "STROBE",
                    icon = Icons.Default.Speed,
                    isSelected = lightMode == LightMode.STROBE,
                    isLocked = !isSubscribed,
                    onClick = {
                        if (!isSubscribed) onOpenPaywall() else onModeSelect(LightMode.STROBE)
                    },
                    modifier = Modifier.weight(1f)
                )

                ModePillButton(
                    title = "SOS",
                    icon = Icons.Default.Support,
                    isSelected = lightMode == LightMode.SOS,
                    isLocked = !isSubscribed,
                    onClick = {
                        if (!isSubscribed) onOpenPaywall() else onModeSelect(LightMode.SOS)
                    },
                    modifier = Modifier.weight(1f)
                )

                ModePillButton(
                    title = "SCREEN",
                    icon = Icons.Default.PhoneAndroid,
                    isSelected = lightMode == LightMode.SCREEN_ONLY,
                    isLocked = false,
                    onClick = { onModeSelect(LightMode.SCREEN_ONLY) },
                    modifier = Modifier.weight(1f)
                )
            }

            // Strobe Frequency Slider (If Strobe Mode selected)
            AnimatedVisibility(visible = lightMode == LightMode.STROBE) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Strobe Speed",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextSecondary
                        )
                        Text(
                            text = "$strobeFreqHz Hz",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = CyberCyan
                        )
                    }

                    Slider(
                        value = strobeFreqHz.toFloat(),
                        onValueChange = {
                            if (!isSubscribed) onOpenPaywall() else onStrobeFreqChange(it.toInt())
                        },
                        valueRange = 1f..20f,
                        colors = SliderDefaults.colors(
                            thumbColor = CyberCyan,
                            activeTrackColor = CyberCyan,
                            inactiveTrackColor = ObsidianSurfaceVariant
                        ),
                        modifier = Modifier.testTag("strobe_slider")
                    )
                }
            }

            // Brightness Adjustment Slider
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.WbSunny,
                            contentDescription = "Brightness",
                            tint = GoldVipPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Beam Brightness",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextSecondary
                        )
                    }
                    Text(
                        text = "${(brightness * 100).toInt()}%",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldVipPrimary
                    )
                }

                Slider(
                    value = brightness,
                    onValueChange = onBrightnessChange,
                    valueRange = 0.1f..1.0f,
                    colors = SliderDefaults.colors(
                        thumbColor = GoldVipPrimary,
                        activeTrackColor = GoldVipPrimary,
                        inactiveTrackColor = ObsidianSurfaceVariant
                    ),
                    modifier = Modifier.testTag("brightness_slider")
                )
            }

            // Beam Color Customizer
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.ColorLens,
                            contentDescription = "Color",
                            tint = Color(beamColor.hexColor),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "3D Beam Color",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextSecondary
                        )
                    }

                    if (!isSubscribed) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable(onClick = onOpenPaywall)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Lock",
                                tint = GoldVipPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "₹599 PRO",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = GoldVipPrimary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(BeamColor.entries.toTypedArray()) { color ->
                        val isSelected = beamColor == color
                        val hex = Color(color.hexColor)

                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(hex)
                                .border(
                                    width = if (isSelected) 3.dp else 1.dp,
                                    color = if (isSelected) GoldVipPrimary else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable {
                                    if (!isSubscribed && color != BeamColor.GOLDEN_SUN) {
                                        onOpenPaywall()
                                    } else {
                                        onBeamColorSelect(color)
                                    }
                                }
                                .testTag("color_pill_${color.name}"),
                            contentAlignment = Alignment.Center
                        ) {
                            if (!isSubscribed && color != BeamColor.GOLDEN_SUN) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "Locked",
                                    tint = Color.Black.copy(alpha = 0.7f),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ModePillButton(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    isLocked: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = if (isSelected) GoldVipPrimary else ObsidianSurfaceVariant
    val textColor = if (isSelected) Color.Black else TextPrimary

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 6.dp)
            .testTag("mode_pill_$title"),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(contentAlignment = Alignment.TopEnd) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = textColor,
                    modifier = Modifier.size(20.dp)
                )
                if (isLocked) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Locked",
                        tint = GoldVipPrimary,
                        modifier = Modifier
                            .size(12.dp)
                            .padding(bottom = 2.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                color = textColor
            )
        }
    }
}
