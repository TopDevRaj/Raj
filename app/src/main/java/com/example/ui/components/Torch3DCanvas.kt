package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.flashlight.BeamColor
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.EmergencyRed
import com.example.ui.theme.GoldVipGlow
import com.example.ui.theme.GoldVipPrimary
import com.example.ui.theme.GoldVipSecondary
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.ObsidianSurfaceVariant

@Composable
fun Torch3DCanvas(
    isTorchOn: Boolean,
    beamColor: BeamColor,
    brightness: Float,
    isSubscribed: Boolean,
    onToggleClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Pulse animation for active beam rays
    val infiniteTransition = rememberInfiniteTransition(label = "BeamGlow")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.65f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "GlowAlpha"
    )

    val beamExpansion by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "BeamWidth"
    )

    // Smooth button press animation
    val switchOffset = remember { Animatable(if (isTorchOn) 0f else 28f) }
    LaunchedEffect(isTorchOn) {
        switchOffset.animateTo(
            targetValue = if (isTorchOn) 0f else 28f,
            animationSpec = tween(durationMillis = 250, easing = FastOutSlowInEasing)
        )
    }

    val selectedColorHex = Color(beamColor.hexColor)
    val activeGlowColor = selectedColorHex.copy(alpha = 0.35f * brightness * pulseAlpha)
    val coreBeamColor = selectedColorHex.copy(alpha = 0.9f * brightness)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(380.dp)
            .testTag("torch_3d_canvas_box"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(380.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onToggleClick
                )
                .testTag("torch_canvas_interactive")
        ) {
            val width = size.width
            val height = size.height

            val torchCenterX = width / 2f
            val torchTopY = height * 0.42f
            val headWidth = width * 0.38f
            val neckWidth = width * 0.24f
            val handleWidth = width * 0.22f
            val handleHeight = height * 0.45f
            val headHeight = height * 0.14f

            // --- 1. DRAW LIGHT BEAM (WHEN ON) ---
            if (isTorchOn) {
                val beamTopWidth = width * 0.85f * beamExpansion
                val beamTopY = 10f
                val headTopY = torchTopY

                val beamPath = Path().apply {
                    moveTo(torchCenterX - headWidth / 2f + 10f, headTopY)
                    lineTo(torchCenterX - beamTopWidth / 2f, beamTopY)
                    lineTo(torchCenterX + beamTopWidth / 2f, beamTopY)
                    lineTo(torchCenterX + headWidth / 2f - 10f, headTopY)
                    close()
                }

                // Outer ambient glow
                drawPath(
                    path = beamPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            selectedColorHex.copy(alpha = 0.85f * brightness * pulseAlpha),
                            selectedColorHex.copy(alpha = 0.45f * brightness),
                            Color.Transparent
                        ),
                        startY = beamTopY,
                        endY = headTopY
                    )
                )

                // Inner intense light beam cone
                val coreBeamPath = Path().apply {
                    moveTo(torchCenterX - headWidth * 0.3f, headTopY)
                    lineTo(torchCenterX - beamTopWidth * 0.35f, beamTopY)
                    lineTo(torchCenterX + beamTopWidth * 0.35f, beamTopY)
                    lineTo(torchCenterX + headWidth * 0.3f, headTopY)
                    close()
                }

                drawPath(
                    path = coreBeamPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.95f * brightness),
                            coreBeamColor,
                            Color.Transparent
                        ),
                        startY = beamTopY,
                        endY = headTopY
                    )
                )

                // Lens Spotlight Flare Ring
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White,
                            selectedColorHex,
                            Color.Transparent
                        ),
                        center = Offset(torchCenterX, headTopY + 5f),
                        radius = headWidth * 0.5f
                    ),
                    radius = headWidth * 0.5f,
                    center = Offset(torchCenterX, headTopY + 5f)
                )
            }

            // --- 2. DRAW 3D FLASHLIGHT CYLINDRICAL BODY ---

            // Handle Casing (Cylinder Body)
            val handleLeft = torchCenterX - handleWidth / 2f
            val handleTop = torchTopY + headHeight + 15f

            // Handle metallic gradient
            val metallicHandleBrush = Brush.horizontalGradient(
                colors = listOf(
                    Color(0xFF1E2230),
                    Color(0xFF3B4158),
                    Color(0xFF5A6384),
                    Color(0xFF232736),
                    Color(0xFF12141D)
                ),
                startX = handleLeft,
                endX = handleLeft + handleWidth
            )

            // Handle Base Shadow
            drawRoundRect(
                color = Color.Black.copy(alpha = 0.6f),
                topLeft = Offset(handleLeft - 4f, handleTop - 2f),
                size = Size(handleWidth + 8f, handleHeight + 8f),
                cornerRadius = CornerRadius(24f, 24f)
            )

            // Main Metallic Handle
            drawRoundRect(
                brush = metallicHandleBrush,
                topLeft = Offset(handleLeft, handleTop),
                size = Size(handleWidth, handleHeight),
                cornerRadius = CornerRadius(20f, 20f)
            )

            // Tactical Rubber Grip Knurling Lines
            val gripStartY = handleTop + handleHeight * 0.35f
            val gripLineCount = 7
            val gripSpacing = 16f
            for (i in 0 until gripLineCount) {
                val y = gripStartY + (i * gripSpacing)
                drawLine(
                    color = Color(0xFF0D0E14),
                    start = Offset(handleLeft + 12f, y),
                    end = Offset(handleLeft + handleWidth - 12f, y),
                    strokeWidth = 3f
                )
                drawLine(
                    color = Color(0xFF6E789B).copy(alpha = 0.4f),
                    start = Offset(handleLeft + 12f, y + 2f),
                    end = Offset(handleLeft + handleWidth - 12f, y + 2f),
                    strokeWidth = 1.5f
                )
            }

            // Head Bevel & Bezel Transition
            val headLeft = torchCenterX - headWidth / 2f
            val headPath = Path().apply {
                moveTo(torchCenterX - headWidth / 2f, torchTopY)
                lineTo(torchCenterX + headWidth / 2f, torchTopY)
                lineTo(torchCenterX + neckWidth / 2f, torchTopY + headHeight)
                lineTo(torchCenterX - neckWidth / 2f, torchTopY + headHeight)
                close()
            }

            val metallicHeadBrush = Brush.horizontalGradient(
                colors = listOf(
                    Color(0xFF282D3F),
                    Color(0xFF4C5578),
                    Color(0xFF717EA8),
                    Color(0xFF333950),
                    Color(0xFF1B1E2B)
                ),
                startX = headLeft,
                endX = headLeft + headWidth
            )

            drawPath(
                path = headPath,
                brush = metallicHeadBrush
            )

            // Gold Ring Accent on Head
            val goldRingY = torchTopY + headHeight * 0.45f
            val ringPath = Path().apply {
                moveTo(torchCenterX - headWidth * 0.42f, goldRingY)
                lineTo(torchCenterX + headWidth * 0.42f, goldRingY)
                lineTo(torchCenterX + headWidth * 0.41f, goldRingY + 12f)
                lineTo(torchCenterX - headWidth * 0.41f, goldRingY + 12f)
                close()
            }
            drawPath(
                path = ringPath,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        GoldVipSecondary,
                        GoldVipPrimary,
                        Color.White,
                        GoldVipPrimary,
                        GoldVipSecondary
                    )
                )
            )

            // Glass Lens Rim top
            drawOval(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color(0xFF5A6384),
                        Color.White,
                        Color(0xFF5A6384)
                    )
                ),
                topLeft = Offset(torchCenterX - headWidth / 2f, torchTopY - 6f),
                size = Size(headWidth, 14f)
            )

            // Glass Lens Bulb
            val bulbColor = if (isTorchOn) Color.White else Color(0xFF2A2D3A)
            drawOval(
                color = bulbColor,
                topLeft = Offset(torchCenterX - headWidth * 0.35f, torchTopY - 4f),
                size = Size(headWidth * 0.7f, 10f)
            )

            // --- 3. DRAW 3D TACTILE POWER SWITCH BUTTON ---
            val switchTrackWidth = handleWidth * 0.45f
            val switchTrackHeight = 62f
            val switchTrackLeft = torchCenterX - switchTrackWidth / 2f
            val switchTrackTop = handleTop + 30f

            // Switch Housing Bezel (Inset Shadow)
            drawRoundRect(
                color = Color(0xFF0A0B10),
                topLeft = Offset(switchTrackLeft - 3f, switchTrackTop - 3f),
                size = Size(switchTrackWidth + 6f, switchTrackHeight + 6f),
                cornerRadius = CornerRadius(16f, 16f)
            )

            // Inner Switch Track
            drawRoundRect(
                color = Color(0xFF161822),
                topLeft = Offset(switchTrackLeft, switchTrackTop),
                size = Size(switchTrackWidth, switchTrackHeight),
                cornerRadius = CornerRadius(14f, 14f)
            )

            // Sliding Knob 3D Button
            val knobHeight = 30f
            val knobTopY = switchTrackTop + 2f + switchOffset.value

            val knobColor = if (isTorchOn) {
                Brush.verticalGradient(listOf(Color(0xFFFF5252), EmergencyRed))
            } else {
                Brush.verticalGradient(listOf(Color(0xFF4A5168), Color(0xFF222634)))
            }

            // Knob Glow when ON
            if (isTorchOn) {
                drawRoundRect(
                    color = EmergencyRed.copy(alpha = 0.4f),
                    topLeft = Offset(switchTrackLeft - 2f, knobTopY - 2f),
                    size = Size(switchTrackWidth + 4f, knobHeight + 4f),
                    cornerRadius = CornerRadius(12f, 12f)
                )
            }

            // 3D Knob Body
            drawRoundRect(
                brush = knobColor,
                topLeft = Offset(switchTrackLeft + 2f, knobTopY),
                size = Size(switchTrackWidth - 4f, knobHeight),
                cornerRadius = CornerRadius(10f, 10f)
            )

            // Switch Indicator Light Dot
            val dotColor = if (isTorchOn) Color.White else Color(0xFF8A90A6)
            drawCircle(
                color = dotColor,
                radius = 5f,
                center = Offset(torchCenterX, knobTopY + knobHeight / 2f)
            )
        }
    }
}
