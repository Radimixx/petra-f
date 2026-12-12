package cz.petraf.game

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/** Zvuky (ToneGenerator) a vibrace pro herní události. */
class GameFeedback(context: Context) {

    private val tone: ToneGenerator? = try {
        ToneGenerator(AudioManager.STREAM_MUSIC, 70)
    } catch (e: RuntimeException) {
        null
    }

    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        context.getSystemService(VibratorManager::class.java)?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    fun play(event: GameEvent) {
        when (event) {
            GameEvent.CORRECT -> beep(ToneGenerator.TONE_PROP_BEEP, 60)
            GameEvent.WRONG -> {
                beep(ToneGenerator.TONE_SUP_ERROR, 220)
                vibrate(220)
            }
            GameEvent.COMBO_LOST -> beep(ToneGenerator.TONE_PROP_NACK, 90)
            GameEvent.TARGET_CHANGED -> beep(ToneGenerator.TONE_PROP_ACK, 200)
        }
    }

    private fun beep(toneType: Int, durationMs: Int) {
        try {
            tone?.startTone(toneType, durationMs)
        } catch (e: RuntimeException) {
            // Zvuk není kritický – hra pokračuje i bez něj.
        }
    }

    private fun vibrate(durationMs: Long) {
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        try {
            v.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
        } catch (e: RuntimeException) {
            // Některá zařízení vibraci blokují – ignorujeme.
        }
    }

    fun release() {
        tone?.release()
    }
}
