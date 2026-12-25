package com.ferhatcangeyik.eggtimer

import android.content.Context
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Ekranların okuduğu tek zamanlayıcı kaynağı.
 *
 * Her değişiklik önce diske yazılır, sistem alarmı da burada kurulup iptal
 * edilir; ekran, disk ve alarm birbirinden kopamaz.
 */
@Stable
class TimerController(context: Context) {

    private val context = context.applicationContext
    private val store = TimerStore(context)

    /** Başlatılmış zamanlayıcı; yoksa seçim ekranı gösterilir. */
    var session by mutableStateOf(store.load())
        private set

    val lastChoice: CookingChoice get() = store.lastChoice()

    fun start(choice: CookingChoice, totalSeconds: Int = choice.totalSeconds) {
        store.saveLastChoice(choice)
        update(TimerSession.start(choice, System.currentTimeMillis(), totalSeconds))
    }

    fun pause() = update(session?.paused(System.currentTimeMillis()))

    fun resume() = update(session?.resumed(System.currentTimeMillis()))

    fun silence() = update(session?.copy(silenced = true))

    fun clear() = update(null)

    /** Uygulama arkadayken bildirimden yapılan susturma vb. burada yakalanır. */
    fun refresh() {
        session = store.load()
    }

    private fun update(next: TimerSession?) {
        session = next
        if (next == null) store.clear() else store.save(next)

        if (next?.phase(System.currentTimeMillis()) == TimerPhase.RUNNING) {
            EggAlarm.schedule(context, next.endAt)
        } else {
            EggAlarm.cancel(context)
        }
    }
}
