package com.ivaniolima.sudoku.ui.util

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

enum class HapticPattern {
    TAP,
    INPUT,
    ERROR,
    VICTORY
}

class HapticHelper(context: Context) {

    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        manager?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    fun trigger(pattern: HapticPattern, enabled: Boolean) {
        if (!enabled) return
        val v = vibrator ?: return
        if (!v.hasVibrator()) return

        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val effect = when (pattern) {
                    HapticPattern.TAP ->
                        VibrationEffect.createOneShot(12L, 60)
                    HapticPattern.INPUT ->
                        VibrationEffect.createOneShot(20L, 110)
                    HapticPattern.ERROR ->
                        VibrationEffect.createWaveform(longArrayOf(0, 40, 40, 60), intArrayOf(0, 180, 0, 220), -1)
                    HapticPattern.VICTORY ->
                        VibrationEffect.createWaveform(longArrayOf(0, 35, 50, 35, 50, 80), intArrayOf(0, 140, 0, 180, 0, 255), -1)
                }
                v.vibrate(effect)
            } else {
                @Suppress("DEPRECATION")
                when (pattern) {
                    HapticPattern.TAP -> v.vibrate(12L)
                    HapticPattern.INPUT -> v.vibrate(20L)
                    HapticPattern.ERROR -> v.vibrate(longArrayOf(0, 40, 40, 60), -1)
                    HapticPattern.VICTORY -> v.vibrate(longArrayOf(0, 35, 50, 35, 50, 80), -1)
                }
            }
        }
    }
}
