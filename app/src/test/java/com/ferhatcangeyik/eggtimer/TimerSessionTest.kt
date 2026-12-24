package com.ferhatcangeyik.eggtimer

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TimerSessionTest {

    private val startedAt = 1_000_000L
    private val choice = CookingChoice(
        EggLevel.SOFT, CookingMethod.BOILING_WATER, EggSize.MEDIUM, EggStartTemp.FRIDGE
    )
    private val session = TimerSession.start(choice, startedAt)
    private val endAt = startedAt + 5 * 60_000L

    @Test
    fun countsDownFromTheWallClock() {
        assertEquals(TimerPhase.RUNNING, session.phase(startedAt))
        assertEquals(300, session.remainingSeconds(startedAt))
        // Uygulama bu arada kapalı kalmış olsa da sonuç değişmez
        assertEquals(60, session.remainingSeconds(endAt - 60_000))
    }

    @Test
    fun displayNeverShowsZeroBeforeTheTimerEnds() {
        assertEquals(1, session.remainingSeconds(endAt - 1))
        assertEquals(TimerPhase.RUNNING, session.phase(endAt - 1))
        assertEquals(0, session.remainingSeconds(endAt))
        assertEquals(TimerPhase.RINGING, session.phase(endAt))
    }

    @Test
    fun pausedTimeDoesNotCount() {
        val paused = session.paused(startedAt + 100_000)
        assertEquals(TimerPhase.PAUSED, paused.phase(startedAt + 100_000))
        assertEquals(200, paused.remainingSeconds(endAt + 999_999))

        val resumedAt = endAt + 999_999
        val resumed = paused.resumed(resumedAt)
        assertEquals(TimerPhase.RUNNING, resumed.phase(resumedAt))
        assertEquals(200, resumed.remainingSeconds(resumedAt))
        // Halka duraklatmadan önceki yerinden sürmeli
        assertEquals(300, resumed.totalSeconds)
    }

    @Test
    fun ringsUntilSilencedOrTimedOut() {
        assertEquals(TimerPhase.RINGING, session.phase(endAt + ALARM_RING_MS - 1))
        assertEquals(TimerPhase.DONE, session.phase(endAt + ALARM_RING_MS))
        assertEquals(TimerPhase.DONE, session.copy(silenced = true).phase(endAt + 1))
    }

    @Test
    fun oldFinishedTimersAreForgotten() {
        val hour = 60 * 60_000L
        assertFalse(session.isStale(endAt + hour))
        assertTrue(session.isStale(endAt + 7 * hour))
        assertTrue(session.copy(silenced = true).isStale(endAt + hour))
        // Duraklatılmış zamanlayıcı kullanıcı dönene kadar bekler
        assertFalse(session.paused(startedAt + 1).isStale(endAt + 100 * hour))
    }
}
