package com.ferhatcangeyik.eggtimer

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import android.text.format.DateFormat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import java.util.Date

private const val ALARM_CHANNEL_ID = "egg_timer_alarm"
private const val FINISHED_CHANNEL_ID = "egg_timer_finished"
private const val NOTIFICATION_ID = 1001

private const val REQUEST_ALARM = 42
private const val REQUEST_SHOW_APP = 43
private const val REQUEST_SILENCE = 44
private const val REQUEST_STOP_RINGING = 45

private const val ACTION_RING = "com.ferhatcangeyik.eggtimer.RING"
private const val ACTION_STOP_RINGING = "com.ferhatcangeyik.eggtimer.STOP_RINGING"
private const val ACTION_SILENCE = "com.ferhatcangeyik.eggtimer.SILENCE"

/** Bildirime dokunulduğunda hangi zamanlayıcının susturulacağı ([TimerSession.endAt]). */
const val EXTRA_SILENCE_END_AT = "silence_end_at"

private val VIBRATION_PATTERN = longArrayOf(0, 800, 300)

/**
 * Uygulama açık değilken süre dolduğunda çalan sistem alarmı ve bildirimi.
 *
 * Alarm zamanlayıcı başlar başlamaz kurulur; süre dolduğunda uygulama ekrandaysa
 * uyarıyı ekranın kendisi verir ([appVisible]), değilse buradaki bildirim çalar.
 */
object EggAlarm {

    /** Uygulama şu an ekranda mı? Süreç ölünce kendiliğinden false olur. */
    @Volatile
    var appVisible = false

    // setAlarmClock sistemin gerçek çalar saat mekanizması: Doze modunda ve
    // üreticilerin pil kısıtlamalarında da çalışır, durum çubuğunda alarm
    // simgesi gösterir.
    fun schedule(context: Context, triggerAtMillis: Long) {
        clearNotification(context)
        val manager = context.getSystemService(AlarmManager::class.java) ?: return
        val pending = receiverIntent(context, REQUEST_ALARM, ACTION_RING)

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || manager.canScheduleExactAlarms()) {
            manager.setAlarmClock(
                AlarmManager.AlarmClockInfo(triggerAtMillis, showAppIntent(context)),
                pending
            )
        } else {
            // Tam zamanlı alarm izni yoksa birkaç dakika sapabilir ama yine çalar.
            manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pending)
        }
    }

    fun cancel(context: Context) {
        context.getSystemService(AlarmManager::class.java)
            ?.cancel(receiverIntent(context, REQUEST_ALARM, ACTION_RING))
        clearNotification(context)
    }

    /** Çalan ya da bitmiş bildirimi kaldırır; ses de onunla birlikte susar. */
    fun clearNotification(context: Context) {
        context.getSystemService(AlarmManager::class.java)
            ?.cancel(receiverIntent(context, REQUEST_STOP_RINGING, ACTION_STOP_RINGING))
        NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID)
    }

    /** Susturulana kadar, en fazla [ALARM_RING_MS] boyunca çalan bildirim. */
    fun showRinging(context: Context, session: TimerSession) {
        val strings = localizedStrings(storedLanguage(context))
        ensureAlarmChannels(context, strings)
        val silence = receiverIntent(context, REQUEST_SILENCE, ACTION_SILENCE)

        val notification = finishedNotification(context, ALARM_CHANNEL_ID, session, strings)
            .setContentText(strings.iceBathTip)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVibrate(VIBRATION_PATTERN)
            .setSound(
                RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM),
                android.media.AudioManager.STREAM_ALARM
            )
            .setDeleteIntent(silence)
            .addAction(R.drawable.ic_stat_egg, strings.silence, silence)
            .build()
        // Bildirim sesi normalde bir kez çalar; mutfakta kaçmasın diye tekrarlanır.
        notification.flags = notification.flags or Notification.FLAG_INSISTENT
        notify(context, notification)

        context.getSystemService(AlarmManager::class.java)?.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            System.currentTimeMillis() + ALARM_RING_MS,
            receiverIntent(context, REQUEST_STOP_RINGING, ACTION_STOP_RINGING)
        )
    }

    /** Kimse susturmadıysa ses kesilir ama yumurtanın bittiği bilgisi kalır. */
    fun showFinished(context: Context, session: TimerSession) {
        clearNotification(context)
        val strings = localizedStrings(storedLanguage(context))
        ensureAlarmChannels(context, strings)
        val readyTime = DateFormat.getTimeFormat(context).format(Date(session.endAt))

        notify(
            context,
            finishedNotification(context, FINISHED_CHANNEL_ID, session, strings)
                .setContentText(strings.finishedAt(readyTime))
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .build()
        )
    }

    private fun finishedNotification(
        context: Context,
        channelId: String,
        session: TimerSession,
        strings: LocalizedStrings
    ) = NotificationCompat.Builder(context, channelId)
        .setSmallIcon(R.drawable.ic_stat_egg)
        .setContentTitle(strings.readyTitle)
        .setAutoCancel(true)
        .setContentIntent(showAppIntent(context, silenceEndAt = session.endAt))

    // Bildirim kapalıysa notify sessizce yok sayılır; çalışan zamanlayıcı ekranı
    // bunu kullanıcıya ayrıca söyler.
    @SuppressLint("MissingPermission")
    private fun notify(context: Context, notification: Notification) {
        val manager = NotificationManagerCompat.from(context)
        if (manager.areNotificationsEnabled()) manager.notify(NOTIFICATION_ID, notification)
    }

    private fun showAppIntent(context: Context, silenceEndAt: Long = 0L): PendingIntent =
        PendingIntent.getActivity(
            context,
            if (silenceEndAt == 0L) REQUEST_SHOW_APP else REQUEST_SILENCE,
            Intent(context, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                .putExtra(EXTRA_SILENCE_END_AT, silenceEndAt),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

    private fun receiverIntent(context: Context, requestCode: Int, action: String): PendingIntent =
        PendingIntent.getBroadcast(
            context,
            requestCode,
            Intent(context, AlarmReceiver::class.java).setAction(action),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
}

/** Bildirim kanallarını oluşturur; varsa adlarını seçili dile günceller. */
fun ensureAlarmChannels(context: Context, strings: LocalizedStrings) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
    val manager = context.getSystemService(NotificationManager::class.java) ?: return

    val alarm = NotificationChannel(
        ALARM_CHANNEL_ID,
        strings.alarmChannelName,
        NotificationManager.IMPORTANCE_HIGH
    ).apply {
        enableVibration(true)
        vibrationPattern = VIBRATION_PATTERN
        setSound(
            RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM),
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
    }
    val finished = NotificationChannel(
        FINISHED_CHANNEL_ID,
        strings.finishedChannelName,
        NotificationManager.IMPORTANCE_LOW
    )
    manager.createNotificationChannels(listOf(alarm, finished))
}

/** Sistem alarmını ve bildirim düğmelerini karşılayan alıcı. */
class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val store = TimerStore(context)
        val session = store.load() ?: return
        val phase = session.phase(System.currentTimeMillis())
        if (phase == TimerPhase.RUNNING || phase == TimerPhase.PAUSED) return

        when (intent.action) {
            ACTION_RING ->
                if (!EggAlarm.appVisible && !session.silenced) EggAlarm.showRinging(context, session)

            ACTION_STOP_RINGING -> EggAlarm.showFinished(context, session)

            ACTION_SILENCE -> {
                EggAlarm.clearNotification(context)
                store.clear()
            }
        }
    }
}
