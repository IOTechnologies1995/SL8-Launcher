package com.example.ui.components

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.HapticFeedbackConstants
import android.view.View
import com.example.model.KeyboardHapticLevel
import java.util.concurrent.Executors

enum class Sl8HapticStrength {
    KEY_TAP,
    KEY_ACTION,
    UNLOCK_SURGE
}

/**
 * Provides heightened, crisp tactile feedback off the main UI thread using VibrationEffect amplitudes
 * so rapid multi-thumb typing stays instantaneous without Binder IPC stalls.
 */
class Sl8HapticEngine private constructor(context: Context) {

    private val appContext = context.applicationContext

    private val vibrator: Vibrator? = runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }.getOrNull()

    private val hasHwVibrator: Boolean = runCatching { vibrator?.hasVibrator() == true }.getOrDefault(false)

    fun trigger(
        strength: Sl8HapticStrength,
        fallbackView: View? = null,
        level: KeyboardHapticLevel = KeyboardHapticLevel.CRISP
    ) {
        val vib = vibrator
        if (hasHwVibrator && vib != null) {
            executor.execute {
                runCatching {
                    val (baseDuration, baseAmp) = when (strength) {
                        Sl8HapticStrength.KEY_TAP -> 20L to 225
                        Sl8HapticStrength.KEY_ACTION -> 28L to 255
                        Sl8HapticStrength.UNLOCK_SURGE -> 44L to 255
                    }
                    val (durationMs, amplitude) = when (level) {
                        KeyboardHapticLevel.SOFT -> (baseDuration * 0.65f).toLong().coerceAtLeast(10L) to (baseAmp * 0.6f).toInt().coerceIn(40, 255)
                        KeyboardHapticLevel.CRISP -> baseDuration to baseAmp
                        KeyboardHapticLevel.SURGE -> (baseDuration * 1.4f).toLong().coerceAtMost(60L) to 255
                    }
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        vib.vibrate(VibrationEffect.createOneShot(durationMs, amplitude))
                    } else {
                        @Suppress("DEPRECATION")
                        vib.vibrate(durationMs)
                    }
                }
            }
            return
        }

        if (fallbackView != null) {
            runCatching {
                val constant = when (strength) {
                    Sl8HapticStrength.KEY_TAP -> HapticFeedbackConstants.KEYBOARD_TAP
                    Sl8HapticStrength.KEY_ACTION,
                    Sl8HapticStrength.UNLOCK_SURGE -> HapticFeedbackConstants.LONG_PRESS
                }
                fallbackView.performHapticFeedback(constant)
            }
        }
    }

    companion object {
        private val executor = Executors.newSingleThreadExecutor()

        @Volatile
        private var instance: Sl8HapticEngine? = null

        fun getInstance(context: Context): Sl8HapticEngine {
            return instance ?: synchronized(this) {
                instance ?: Sl8HapticEngine(context).also { instance = it }
            }
        }
    }
}
