package com.ferhatcangeyik.eggtimer

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver

private const val PREFS_NAME = "EggTimerPrefs"
private const val KEY_LEVEL = "timer_level"
private const val KEY_METHOD = "timer_method"
private const val KEY_SIZE = "timer_size"
private const val KEY_START_TEMP = "timer_start_temp"
private const val KEY_TOTAL = "timer_total"
private const val KEY_END_AT = "timer_end_at"
private const val KEY_REMAINING = "timer_remaining"
private const val KEY_SILENCED = "timer_silenced"

private const val KEY_LAST_LEVEL = "last_level"
private const val KEY_LAST_METHOD = "last_method"
private const val KEY_LAST_SIZE = "last_size"
private const val KEY_LAST_START_TEMP = "last_start_temp"

/** Alarmın kendi kendine susmadan önce çalacağı süre. */
const val ALARM_RING_MS = 2 * 60 * 1000L

// Bitmiş bir oturum bu süreden sonra geri yüklenmez: ertesi sabah uygulamayı
// açınca "Yumurta hazır!" ekranı çıkmasın. Susturulmuşsa kullanıcı zaten
// görmüştür, daha erken unutulur.
private const val STALE_AFTER_MS = 6 * 60 * 60 * 1000L
private const val SILENCED_STALE_AFTER_MS = 10 * 60 * 1000L

/** Pişirme seçimlerinin tamamı. */
data class CookingChoice(
    val level: EggLevel,
    val method: CookingMethod,
    val size: EggSize,
    val startTemp: EggStartTemp
) {
    val totalSeconds: Int get() = cookingSeconds(level, method, size, startTemp)
}

/** Ekran döndürülünce ya da tema değişince seçimin kaybolmaması için. */
val CookingChoiceSaver: Saver<CookingChoice, Any> = listSaver(
    save = { listOf(it.level, it.method, it.size, it.startTemp) },
    restore = {
        CookingChoice(
            it[0] as EggLevel,
            it[1] as CookingMethod,
            it[2] as EggSize,
            it[3] as EggStartTemp
        )
    }
)

enum class TimerPhase { RUNNING, PAUSED, RINGING, DONE }

/**
 * Başlatılmış bir zamanlayıcı.
 *
 * Geri sayan bir sayaç değil, bir **bitiş anıdır**: [endAt] epoch milisaniye
 * olarak saklanır ve durum her zaman saatten hesaplanır. Böylece uygulama arka
 * plana alınsa ya da kapatılsa bile kalan süre doğru kalır.
 *
 * Duraklatılmış zamanlayıcıda [endAt] sıfırdır ve kalan süre [pausedSeconds]
 * içinde tutulur.
 */
data class TimerSession(
    val choice: CookingChoice,
    val totalSeconds: Int,
    val endAt: Long,
    val pausedSeconds: Int = 0,
    val silenced: Boolean = false
) {
    fun phase(now: Long): TimerPhase = when {
        endAt == 0L -> TimerPhase.PAUSED
        now < endAt -> TimerPhase.RUNNING
        !silenced && now - endAt < ALARM_RING_MS -> TimerPhase.RINGING
        else -> TimerPhase.DONE
    }

    /** Kalan süre; yukarı yuvarlanır ki süre bitmeden "0:00" görünmesin. */
    fun remainingSeconds(now: Long): Int = when {
        endAt == 0L -> pausedSeconds
        now >= endAt -> 0
        else -> ((endAt - now + 999L) / 1000L).toInt().coerceAtMost(totalSeconds)
    }

    fun paused(now: Long): TimerSession = copy(endAt = 0L, pausedSeconds = remainingSeconds(now))

    fun resumed(now: Long): TimerSession = copy(endAt = now + pausedSeconds * 1000L, pausedSeconds = 0)

    fun isStale(now: Long): Boolean = endAt > 0L &&
        now - endAt > if (silenced) SILENCED_STALE_AFTER_MS else STALE_AFTER_MS

    companion object {
        fun start(
            choice: CookingChoice,
            now: Long,
            totalSeconds: Int = choice.totalSeconds
        ) = TimerSession(choice, totalSeconds, endAt = now + totalSeconds * 1000L)
    }
}

fun eggTimerPreferences(context: Context): SharedPreferences =
    context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

/** [TimerSession] ve son kullanılan seçim için SharedPreferences sarmalayıcısı. */
class TimerStore(context: Context) {

    private val prefs = eggTimerPreferences(context)

    fun load(now: Long = System.currentTimeMillis()): TimerSession? {
        val level = enumOrNull<EggLevel>(prefs.getString(KEY_LEVEL, null)) ?: return null
        val method = enumOrNull<CookingMethod>(prefs.getString(KEY_METHOD, null)) ?: return null
        val choice = CookingChoice(
            level = level,
            method = method,
            size = enumOrNull<EggSize>(prefs.getString(KEY_SIZE, null)) ?: EggSize.MEDIUM,
            startTemp = enumOrNull<EggStartTemp>(prefs.getString(KEY_START_TEMP, null))
                ?: EggStartTemp.FRIDGE
        )
        val session = TimerSession(
            choice = choice,
            totalSeconds = prefs.getInt(KEY_TOTAL, choice.totalSeconds),
            endAt = prefs.getLong(KEY_END_AT, 0L),
            pausedSeconds = prefs.getInt(KEY_REMAINING, 0),
            silenced = prefs.getBoolean(KEY_SILENCED, false)
        )
        if (session.isStale(now)) {
            clear()
            return null
        }
        return session
    }

    fun save(session: TimerSession) {
        prefs.edit()
            .putString(KEY_LEVEL, session.choice.level.name)
            .putString(KEY_METHOD, session.choice.method.name)
            .putString(KEY_SIZE, session.choice.size.name)
            .putString(KEY_START_TEMP, session.choice.startTemp.name)
            .putInt(KEY_TOTAL, session.totalSeconds)
            .putLong(KEY_END_AT, session.endAt)
            .putInt(KEY_REMAINING, session.pausedSeconds)
            .putBoolean(KEY_SILENCED, session.silenced)
            .apply()
    }

    fun clear() {
        prefs.edit()
            .remove(KEY_LEVEL)
            .remove(KEY_METHOD)
            .remove(KEY_SIZE)
            .remove(KEY_START_TEMP)
            .remove(KEY_TOTAL)
            .remove(KEY_END_AT)
            .remove(KEY_REMAINING)
            .remove(KEY_SILENCED)
            .apply()
    }

    /** Bir sonraki açılışta hazır gelsin diye son kullanılan seçimi saklar. */
    fun saveLastChoice(choice: CookingChoice) {
        prefs.edit()
            .putString(KEY_LAST_LEVEL, choice.level.name)
            .putString(KEY_LAST_METHOD, choice.method.name)
            .putString(KEY_LAST_SIZE, choice.size.name)
            .putString(KEY_LAST_START_TEMP, choice.startTemp.name)
            .apply()
    }

    fun lastChoice(): CookingChoice = CookingChoice(
        level = enumOrNull<EggLevel>(prefs.getString(KEY_LAST_LEVEL, null)) ?: EggLevel.SOFT,
        method = enumOrNull<CookingMethod>(prefs.getString(KEY_LAST_METHOD, null))
            ?: CookingMethod.BOILING_WATER,
        size = enumOrNull<EggSize>(prefs.getString(KEY_LAST_SIZE, null)) ?: EggSize.MEDIUM,
        startTemp = enumOrNull<EggStartTemp>(prefs.getString(KEY_LAST_START_TEMP, null))
            ?: EggStartTemp.FRIDGE
    )
}

private inline fun <reified T : Enum<T>> enumOrNull(name: String?): T? =
    name?.let { saved -> enumValues<T>().firstOrNull { it.name == saved } }
