package com.raihan.compass

import android.annotation.SuppressLint
import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/** Low-latency tick / accent / north sounds plus haptic pulses. */
class FeedbackManager(context: Context) {

    private val pool: SoundPool = SoundPool.Builder()
        .setMaxStreams(4)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()

    private val tickId = pool.load(context, R.raw.tick, 1)
    private val accentId = pool.load(context, R.raw.accent, 1)
    private val northId = pool.load(context, R.raw.north, 1)

    private val vibrator: Vibrator? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }

    /** Normal mechanical tick. */
    fun tick(sound: Boolean, haptic: Boolean) {
        if (sound) pool.play(tickId, 0.5f, 0.5f, 1, 0, 1f)
        if (haptic) buzz(TICK, 8L, 60)
    }

    /** East / South / West snap. */
    fun accent(sound: Boolean, haptic: Boolean) {
        if (sound) pool.play(accentId, 0.8f, 0.8f, 1, 0, 1f)
        if (haptic) buzz(CLICK, 20L, 140)
    }

    /** North (0 degrees) snap: strongest sound and haptic. */
    fun north(sound: Boolean, haptic: Boolean) {
        if (sound) pool.play(northId, 1f, 1f, 1, 0, 1f)
        if (haptic) buzz(HEAVY_CLICK, 40L, 255)
    }

    @SuppressLint("InlinedApi")
    private fun buzz(predefined: Int, fallbackMs: Long, fallbackAmp: Int) {
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        val effect = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            VibrationEffect.createPredefined(predefined)
        } else {
            VibrationEffect.createOneShot(fallbackMs, fallbackAmp)
        }
        v.vibrate(effect)
    }

    fun release() {
        pool.release()
    }

    private companion object {
        // Same values as VibrationEffect.EFFECT_TICK / EFFECT_CLICK / EFFECT_HEAVY_CLICK
        const val TICK = 2
        const val CLICK = 0
        const val HEAVY_CLICK = 5
    }
}
