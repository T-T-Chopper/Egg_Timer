package com.ferhatcangeyik.eggtimer

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.delay

/**
 * Uygulama ekrandayken çalan alarm: çağıran coroutine iptal edilene kadar öter
 * ve titreşir, iptal edilince ikisini de bırakır.
 */
suspend fun ringAlarm(context: Context) {
    val vibrator = context.defaultVibrator()
    // Bazı cihazlar ses kaynağı veremeyebilir; o zaman yalnızca titreşir
    val tone = runCatching { ToneGenerator(AudioManager.STREAM_ALARM, ToneGenerator.MAX_VOLUME) }
        .getOrNull()
    try {
        vibrator?.vibrateRepeatedly()
        while (true) {
            tone?.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 600)
            delay(1000)
        }
    } finally {
        vibrator?.cancel()
        tone?.release()
    }
}

/** Alarm sayılmayan ses ve titreşimi telefon pil tasarrufunda ya da sessizdeyken yok sayabilir. */
fun alarmAudioAttributes(): AudioAttributes = AudioAttributes.Builder()
    .setUsage(AudioAttributes.USAGE_ALARM)
    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
    .build()

@Suppress("DEPRECATION")
private fun Vibrator.vibrateRepeatedly() {
    val pattern = longArrayOf(0, 800, 300)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        vibrate(VibrationEffect.createWaveform(pattern, 0), alarmAudioAttributes())
    } else {
        vibrate(pattern, 0, alarmAudioAttributes())
    }
}

private fun Context.defaultVibrator(): Vibrator? =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        getSystemService(VibratorManager::class.java)?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }
