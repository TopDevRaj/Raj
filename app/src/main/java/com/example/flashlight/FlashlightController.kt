package com.example.flashlight

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.os.BatteryManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class DeviceBatteryStatus(
    val levelPercentage: Int = 85,
    val isCharging: Boolean = false,
    val temperatureCelsius: Float = 31.5f,
    val voltageVolts: Float = 4.1f
)

enum class LightMode {
    NORMAL,
    STROBE,
    SOS,
    SCREEN_ONLY
}

enum class BeamColor(val nameRes: String, val hexColor: Long) {
    ULTRA_WHITE("Ultra White", 0xFFFFFFFF),
    GOLDEN_SUN("Golden VIP", 0xFFFFD700),
    NEON_CYAN("Neon Cyan", 0xFF00E5FF),
    EMERGENCY_RED("Emergency Red", 0xFFFF3B30),
    CYBER_VIOLET("Cyber Violet", 0xFFD050FF)
}

class FlashlightController(private val context: Context) {

    private val cameraManager: CameraManager? =
        context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager

    private var cameraId: String? = null

    private val _isTorchOn = MutableStateFlow(false)
    val isTorchOn: StateFlow<Boolean> = _isTorchOn.asStateFlow()

    private val _lightMode = MutableStateFlow(LightMode.NORMAL)
    val lightMode: StateFlow<LightMode> = _lightMode.asStateFlow()

    private val _strobeFrequency = MutableStateFlow(5) // Hz (1 to 20)
    val strobeFrequency: StateFlow<Int> = _strobeFrequency.asStateFlow()

    private val _beamColor = MutableStateFlow(BeamColor.GOLDEN_SUN)
    val beamColor: StateFlow<BeamColor> = _beamColor.asStateFlow()

    private val _brightnessLevel = MutableStateFlow(1.0f) // 0.1f to 1.0f
    val brightnessLevel: StateFlow<Float> = _brightnessLevel.asStateFlow()

    private val _batteryStatus = MutableStateFlow(DeviceBatteryStatus())
    val batteryStatus: StateFlow<DeviceBatteryStatus> = _batteryStatus.asStateFlow()

    private val _isCameraFlashAvailable = MutableStateFlow(false)
    val isCameraFlashAvailable: StateFlow<Boolean> = _isCameraFlashAvailable.asStateFlow()

    private var strobeJob: Job? = null
    private var sosJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Default)

    private val vibrator: Vibrator? by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vibratorManager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(cntx: Context?, intent: Intent?) {
            intent?.let {
                val level = it.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
                val scale = it.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
                val pct = if (level >= 0 && scale > 0) (level * 100) / scale else 85

                val status = it.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
                val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                        status == BatteryManager.BATTERY_STATUS_FULL

                val temp10ths = it.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 315)
                val tempC = temp10ths / 10.0f

                val voltage = it.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 4100) / 1000.0f

                _batteryStatus.value = DeviceBatteryStatus(
                    levelPercentage = pct,
                    isCharging = isCharging,
                    temperatureCelsius = tempC,
                    voltageVolts = voltage
                )
            }
        }
    }

    init {
        findCameraWithFlash()
        registerBatteryReceiver()
    }

    private fun findCameraWithFlash() {
        try {
            val list = cameraManager?.cameraIdList ?: emptyArray()
            // 1. First priority: Back camera with Flash
            for (id in list) {
                val characteristics = cameraManager?.getCameraCharacteristics(id) ?: continue
                val hasFlash = characteristics.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
                val facing = characteristics.get(CameraCharacteristics.LENS_FACING)
                if (hasFlash && facing == CameraCharacteristics.LENS_FACING_BACK) {
                    cameraId = id
                    _isCameraFlashAvailable.value = true
                    return
                }
            }
            // 2. Second priority: Any camera with Flash
            for (id in list) {
                val characteristics = cameraManager?.getCameraCharacteristics(id) ?: continue
                val hasFlash = characteristics.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
                if (hasFlash) {
                    cameraId = id
                    _isCameraFlashAvailable.value = true
                    return
                }
            }
            // 3. Fallback: First camera ID available
            if (list.isNotEmpty()) {
                cameraId = list[0]
            }
        } catch (e: Exception) {
            Log.e("FlashlightController", "Error finding camera flash", e)
            _isCameraFlashAvailable.value = false
        }
    }

    private fun registerBatteryReceiver() {
        try {
            val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
            context.registerReceiver(batteryReceiver, filter)
        } catch (e: Exception) {
            Log.e("FlashlightController", "Error registering battery receiver", e)
        }
    }

    fun unregisterReceiver() {
        try {
            context.unregisterReceiver(batteryReceiver)
        } catch (e: Exception) {
            // ignore
        }
    }

    fun triggerHapticClick() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(35, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(35)
            }
        } catch (e: Exception) {
            Log.e("FlashlightController", "Vibration failed", e)
        }
    }

    fun setTorchState(enabled: Boolean) {
        triggerHapticClick()
        _isTorchOn.value = enabled
        if (!enabled) {
            stopStrobeAndSos()
            applyHardwareTorch(false)
        } else {
            when (_lightMode.value) {
                LightMode.NORMAL, LightMode.SCREEN_ONLY -> applyHardwareTorch(true)
                LightMode.STROBE -> startStrobe()
                LightMode.SOS -> startSos()
            }
        }
    }

    fun setLightMode(mode: LightMode) {
        triggerHapticClick()
        _lightMode.value = mode
        if (_isTorchOn.value) {
            stopStrobeAndSos()
            when (mode) {
                LightMode.NORMAL, LightMode.SCREEN_ONLY -> applyHardwareTorch(true)
                LightMode.STROBE -> startStrobe()
                LightMode.SOS -> startSos()
            }
        }
    }

    fun setStrobeFrequency(freqHz: Int) {
        _strobeFrequency.value = freqHz.coerceIn(1, 20)
        if (_isTorchOn.value && _lightMode.value == LightMode.STROBE) {
            startStrobe()
        }
    }

    fun setBeamColor(color: BeamColor) {
        triggerHapticClick()
        _beamColor.value = color
    }

    fun setBrightnessLevel(level: Float) {
        _brightnessLevel.value = level.coerceIn(0.1f, 1.0f)
    }

    private fun applyHardwareTorch(on: Boolean) {
        val id = cameraId
        if (id != null && cameraManager != null && _isCameraFlashAvailable.value) {
            try {
                cameraManager.setTorchMode(id, on)
            } catch (e: Exception) {
                Log.e("FlashlightController", "Failed to set torch mode: $on", e)
            }
        }
    }

    private fun stopStrobeAndSos() {
        strobeJob?.cancel()
        strobeJob = null
        sosJob?.cancel()
        sosJob = null
    }

    private fun startStrobe() {
        stopStrobeAndSos()
        strobeJob = scope.launch {
            var state = false
            while (_isTorchOn.value && _lightMode.value == LightMode.STROBE) {
                state = !state
                applyHardwareTorch(state)
                val delayMs = (1000 / _strobeFrequency.value.coerceAtLeast(1)).toLong() / 2
                delay(delayMs.coerceAtLeast(20))
            }
            applyHardwareTorch(_isTorchOn.value)
        }
    }

    private fun startSos() {
        stopStrobeAndSos()
        sosJob = scope.launch {
            // Morse code ... --- ...
            val dot = 150L
            val dash = 450L
            val gap = 150L
            val letterGap = 500L
            val wordGap = 1500L

            val pattern = listOf(
                dot, dot, dot, // S
                dash, dash, dash, // O
                dot, dot, dot // S
            )

            while (_isTorchOn.value && _lightMode.value == LightMode.SOS) {
                for (i in pattern.indices) {
                    if (!_isTorchOn.value || _lightMode.value != LightMode.SOS) break
                    val duration = pattern[i]
                    applyHardwareTorch(true)
                    delay(duration)
                    applyHardwareTorch(false)
                    delay(gap)

                    if (i == 2 || i == 5) {
                        delay(letterGap)
                    }
                }
                delay(wordGap)
            }
            applyHardwareTorch(_isTorchOn.value)
        }
    }
}
