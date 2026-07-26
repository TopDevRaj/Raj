package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.flashlight.BeamColor
import com.example.flashlight.FlashlightController
import com.example.flashlight.LightMode
import com.example.ui.components.ControlsPanel
import com.example.ui.components.ScreenTorchOverlay
import com.example.ui.components.SubscriptionModal
import com.example.ui.components.TopBarHeader
import com.example.ui.components.Torch3DCanvas
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.GoldVipGlow
import com.example.ui.theme.GoldVipPrimary
import com.example.ui.theme.GoldVipSecondary
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceVariant
import com.example.ui.theme.ScamtorciiProTheme
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

class MainActivity : ComponentActivity() {

    private lateinit var flashlightController: FlashlightController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        flashlightController = FlashlightController(applicationContext)

        setContent {
            ScamtorciiProTheme {
                ScamtorciiMainApp(
                    controller = flashlightController,
                    setKeepScreenOn = { keepOn ->
                        if (keepOn) {
                            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                        } else {
                            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                        }
                    }
                )
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        flashlightController.setTorchState(false)
        flashlightController.unregisterReceiver()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScamtorciiMainApp(
    controller: FlashlightController,
    setKeepScreenOn: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val isTorchOn by controller.isTorchOn.collectAsState()
    val lightMode by controller.lightMode.collectAsState()
    val strobeFreqHz by controller.strobeFrequency.collectAsState()
    val beamColor by controller.beamColor.collectAsState()
    val brightness by controller.brightnessLevel.collectAsState()
    val batteryStatus by controller.batteryStatus.collectAsState()

    var isSubscribed by remember { mutableStateOf(false) }
    var isPaywallVisible by remember { mutableStateOf(false) }

    // Camera Permission Launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            controller.setTorchState(true)
        } else {
            Toast.makeText(context, "Camera permission optional. Screen light enabled!", Toast.LENGTH_LONG).show()
            controller.setLightMode(LightMode.SCREEN_ONLY)
            controller.setTorchState(true)
        }
    }

    // MANDATORY REQUIREMENT: Auto Light-On on Application Launch!
    LaunchedEffect(Unit) {
        val hasCamPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED

        if (!hasCamPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        } else {
            controller.setTorchState(true)
        }
    }

    // Keep screen awake when torch is active
    LaunchedEffect(isTorchOn) {
        setKeepScreenOn(isTorchOn)
    }

    // Handler when user taps to toggle flashlight OFF/ON
    val handleToggleTorch = {
        if (isTorchOn) {
            // User is trying to turn OFF the flashlight!
            if (!isSubscribed) {
                // Trigger ₹599 Subscription Modal Paywall as requested!
                controller.triggerHapticClick()
                isPaywallVisible = true
                Toast.makeText(context, "VIP Membership Plan (₹599) Required!", Toast.LENGTH_LONG).show()
            } else {
                // Subscribed: Turn OFF torch freely
                controller.setTorchState(false)
            }
        } else {
            // Turning ON
            controller.setTorchState(true)
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = ObsidianBackground,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top Header Bar
                TopBarHeader(
                    isSubscribed = isSubscribed,
                    batteryStatus = batteryStatus,
                    onVipBadgeClick = { isPaywallVisible = true }
                )

                Spacer(modifier = Modifier.height(8.dp))

                // VIP Pass Alert Box if unsubscribed
                if (!isSubscribed) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = ObsidianSurfaceVariant),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .border(
                                width = 1.dp,
                                brush = Brush.horizontalGradient(
                                    listOf(GoldVipSecondary, GoldVipPrimary)
                                ),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable { isPaywallVisible = true }
                            .testTag("paywall_banner_card")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(GoldVipGlow)
                                        .padding(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = "Lock",
                                        tint = GoldVipPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "LIGHT LOCK ACTIVE (Pay ₹599 to OFF)",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "Tap to unlock torch OFF & Turbo features",
                                        fontSize = 11.sp,
                                        color = TextSecondary
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(GoldVipPrimary)
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "₹599 VIP",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = ObsidianBackground
                                )
                            }
                        }
                    }
                } else {
                    // Subscribed Success Banner
                    Card(
                        colors = CardDefaults.cardColors(containerColor = ObsidianSurfaceVariant),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .border(1.dp, CyberCyan, RoundedCornerShape(16.dp))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Verified,
                                contentDescription = "VIP Active",
                                tint = CyberCyan,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "VIP PRO Subscribed! Full Flashlight OFF Control Active",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = CyberCyan
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // 3D Metallic Flashlight Render
                Torch3DCanvas(
                    isTorchOn = isTorchOn,
                    beamColor = beamColor,
                    brightness = brightness,
                    isSubscribed = isSubscribed,
                    onToggleClick = handleToggleTorch
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Main Master Power Button
                MasterPowerButton(
                    isTorchOn = isTorchOn,
                    isSubscribed = isSubscribed,
                    onToggleClick = handleToggleTorch
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Interactive Controls Panel
                ControlsPanel(
                    lightMode = lightMode,
                    strobeFreqHz = strobeFreqHz,
                    brightness = brightness,
                    beamColor = beamColor,
                    isSubscribed = isSubscribed,
                    onModeSelect = { controller.setLightMode(it) },
                    onStrobeFreqChange = { controller.setStrobeFrequency(it) },
                    onBrightnessChange = { controller.setBrightnessLevel(it) },
                    onBeamColorSelect = { controller.setBeamColor(it) },
                    onOpenPaywall = { isPaywallVisible = true }
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Developer Credit & Package Info Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = ObsidianSurfaceVariant),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .border(1.dp, GoldVipGlow, RoundedCornerShape(16.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "DEVELOPER",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextMuted
                            )
                            Text(
                                text = "𓃠Ｒ𝔸𝐉𓃠",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = GoldVipPrimary
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "PACKAGE NAME",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextMuted
                            )
                            Text(
                                text = "com.raj.wowlol",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = CyberCyan
                            )
                        }
                    }
                }
            }

            // Screen Torch Overlay
            ScreenTorchOverlay(
                isVisible = isTorchOn && lightMode == LightMode.SCREEN_ONLY,
                beamColor = beamColor,
                brightness = brightness,
                onDismiss = { controller.setLightMode(LightMode.NORMAL) }
            )

            // High Converting ₹599 Subscription Modal Paywall Sheet
            SubscriptionModal(
                isVisible = isPaywallVisible,
                onDismiss = { isPaywallVisible = false },
                onSubscribeSuccess = {
                    isSubscribed = true
                    isPaywallVisible = false
                    Toast.makeText(context, "🎉 ₹599 VIP Subscribed! OFF Switch Unlocked!", Toast.LENGTH_LONG).show()
                }
            )
        }
    }
}

@Composable
private fun MasterPowerButton(
    isTorchOn: Boolean,
    isSubscribed: Boolean,
    onToggleClick: () -> Unit
) {
    val buttonBg = if (isTorchOn) {
        Brush.horizontalGradient(listOf(Color(0xFFFF3B30), Color(0xFFFF5252)))
    } else {
        Brush.horizontalGradient(listOf(GoldVipSecondary, GoldVipPrimary))
    }

    val glowColor = if (isTorchOn) Color(0x66FF3B30) else GoldVipGlow

    Card(
        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .border(1.dp, ObsidianSurfaceVariant, RoundedCornerShape(20.dp))
            .clickable(onClick = onToggleClick)
            .testTag("master_power_button_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(glowColor)
                        .padding(12.dp)
                ) {
                    Icon(
                        imageVector = if (isTorchOn) Icons.Default.PowerSettingsNew else Icons.Default.FlashOn,
                        contentDescription = "Power",
                        tint = if (isTorchOn) Color.White else ObsidianBackground,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column {
                    Text(
                        text = if (isTorchOn) "FLASHLIGHT IS ON" else "FLASHLIGHT IS OFF",
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp,
                        color = TextPrimary
                    )
                    Text(
                        text = if (isTorchOn) {
                            if (!isSubscribed) "Tap OFF (Requires ₹599 Plan)" else "Tap to turn OFF flashlight"
                        } else {
                            "Tap to turn ON flashlight"
                        },
                        fontSize = 12.sp,
                        color = if (!isSubscribed && isTorchOn) GoldVipPrimary else TextSecondary
                    )
                }
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(buttonBg)
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (!isSubscribed && isTorchOn) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Lock",
                            tint = ObsidianBackground,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                    Text(
                        text = if (isTorchOn) "OFF" else "ON",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        color = ObsidianBackground
                    )
                }
            }
        }
    }
}
