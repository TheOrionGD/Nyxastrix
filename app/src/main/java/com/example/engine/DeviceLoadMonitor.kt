package com.example.engine

import android.app.ActivityManager
import android.content.ComponentCallbacks2
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.os.PowerManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Categorization of device system load / thermal / memory stress.
 */
enum class DeviceLoadLevel {
    NOMINAL,  // Normal operation; full blur intensity and effects enabled
    MODERATE, // Moderate load or power save; reduce blur radius by 50%
    HIGH      // Heavy load, low memory, or thermal throttle; disable blur entirely
}

/**
 * Monitor for device load, memory trimming, and battery saver states.
 * Dynamically adjusts blur and heavy shader computations to safeguard frame rates.
 */
class DeviceLoadMonitor private constructor(context: Context) {

    private val appContext = context.applicationContext
    private val activityManager = appContext.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
    private val powerManager = appContext.getSystemService(Context.POWER_SERVICE) as? PowerManager

    private val _loadLevel = MutableStateFlow(computeCurrentLoad())
    val loadLevel: StateFlow<DeviceLoadLevel> = _loadLevel.asStateFlow()

    private val memoryCallbacks = object : ComponentCallbacks2 {
        override fun onTrimMemory(level: Int) {
            when (level) {
                ComponentCallbacks2.TRIM_MEMORY_RUNNING_CRITICAL,
                ComponentCallbacks2.TRIM_MEMORY_COMPLETE,
                ComponentCallbacks2.TRIM_MEMORY_MODERATE -> {
                    _loadLevel.value = DeviceLoadLevel.HIGH
                }
                ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW,
                ComponentCallbacks2.TRIM_MEMORY_BACKGROUND -> {
                    _loadLevel.value = DeviceLoadLevel.MODERATE
                }
                ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN -> {
                    // App backgrounded
                }
                else -> {
                    refreshLoad()
                }
            }
        }

        override fun onConfigurationChanged(newConfig: Configuration) {}

        override fun onLowMemory() {
            _loadLevel.value = DeviceLoadLevel.HIGH
        }
    }

    init {
        appContext.registerComponentCallbacks(memoryCallbacks)
    }

    fun refreshLoad() {
        _loadLevel.value = computeCurrentLoad()
    }

    /**
     * Inspects power saving, low memory, and system memory availability.
     */
    private fun computeCurrentLoad(): DeviceLoadLevel {
        try {
            if (powerManager?.isPowerSaveMode == true) {
                return DeviceLoadLevel.MODERATE
            }

            val memInfo = ActivityManager.MemoryInfo()
            activityManager?.getMemoryInfo(memInfo)

            if (memInfo.lowMemory) {
                return DeviceLoadLevel.HIGH
            }

            // If available memory is under 15% of total, treat as high load
            if (memInfo.totalMem > 0L) {
                val freePercent = (memInfo.availMem.toDouble() / memInfo.totalMem.toDouble()) * 100.0
                if (freePercent < 12.0) {
                    return DeviceLoadLevel.HIGH
                } else if (freePercent < 22.0) {
                    return DeviceLoadLevel.MODERATE
                }
            }
        } catch (_: Exception) {}

        return DeviceLoadLevel.NOMINAL
    }

    companion object {
        @Volatile
        private var INSTANCE: DeviceLoadMonitor? = null

        fun getInstance(context: Context): DeviceLoadMonitor {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: DeviceLoadMonitor(context).also { INSTANCE = it }
            }
        }
    }
}

/**
 * Composable helper to observe device load level in real time.
 */
@Composable
fun rememberDeviceLoadLevel(): State<DeviceLoadLevel> {
    val context = LocalContext.current
    val monitor = remember { DeviceLoadMonitor.getInstance(context) }
    val state = remember { mutableStateOf(monitor.loadLevel.value) }

    DisposableEffect(monitor) {
        monitor.refreshLoad()
        state.value = monitor.loadLevel.value
        onDispose {}
    }

    return state
}
