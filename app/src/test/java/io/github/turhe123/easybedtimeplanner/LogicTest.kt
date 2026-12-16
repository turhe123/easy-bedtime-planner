package io.github.turhe123.easybedtimeplanner

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LogicTest {
    private fun t(h: Int, m: Int) = h * 60 + m

    @Test fun wake_mode_six_cycles_default() {
        val rows = SleepCalc.results(Mode.WAKE, t(7, 30), 15)
        assertEquals(listOf(6, 5, 4, 3), rows.map { it.cycles })
        assertEquals(t(22, 15), rows[0].minuteOfDay)
        assertEquals(t(23, 45), rows[1].minuteOfDay)
    }

    @Test fun wake_mode_longer_fall_asleep_means_earlier_bedtime() {
        assertEquals(t(22, 0), SleepCalc.results(Mode.WAKE, t(7, 30), 30)[0].minuteOfDay)
    }

    @Test fun bed_mode_five_cycles() {
        val rows = SleepCalc.results(Mode.BED, t(23, 0), 15)
        assertEquals(t(6, 45), rows[1].minuteOfDay)
        assertEquals(450, rows[1].sleepMinutes)
    }

    @Test fun times_wrap_past_midnight() {
        assertEquals(t(8, 15), SleepCalc.results(Mode.BED, t(23, 0), 15)[0].minuteOfDay)
        assertEquals(t(18, 45), SleepCalc.results(Mode.WAKE, t(0, 0), 45)[3].minuteOfDay)
    }

    @Test fun huge_or_negative_anchor_is_normalised() {
        val rows = SleepCalc.results(Mode.BED, -60, 0)
        assertEquals(t(23, 0) + 540 - 1440, rows[0].minuteOfDay)
        assertTrue(SleepCalc.results(Mode.WAKE, Int.MAX_VALUE, 15).all { it.minuteOfDay in 0 until 1440 })
    }

    @Test fun recommended_only_for_five_and_six() {
        val rows = SleepCalc.results(Mode.WAKE, 0, 15)
        assertEquals(listOf(true, true, false, false), rows.map { it.recommended })
    }

    @Test fun format_clock_12_and_24() {
        assertEquals("10:15 PM", SleepCalc.formatClock(t(22, 15), false))
        assertEquals("12:05 AM", SleepCalc.formatClock(t(0, 5), false))
        assertEquals("12:00 PM", SleepCalc.formatClock(t(12, 0), false))
        assertEquals("22:15", SleepCalc.formatClock(t(22, 15), true))
        assertEquals("06:45", SleepCalc.formatClock(t(6, 45), true))
    }

    @Test fun format_sleep() {
        assertEquals("7.5 hours of sleep", SleepCalc.formatSleep(5))
        assertEquals("9 hours of sleep", SleepCalc.formatSleep(6))
        assertEquals("4.5 hours of sleep", SleepCalc.formatSleep(3))
    }

    @Test fun fall_asleep_valid_values() {
        assertEquals(FallResult(30, false), SleepCalc.resolveFall("30", 15))
        assertEquals(FallResult(0, false), SleepCalc.resolveFall("0", 15))
        assertEquals(FallResult(60, false), SleepCalc.resolveFall(" 60 ", 15))
    }

    @Test fun fall_asleep_blank_counts_as_default() {
        assertEquals(FallResult(15, false), SleepCalc.resolveFall("", 40))
        assertEquals(FallResult(15, false), SleepCalc.resolveFall("   ", 40))
    }

    @Test fun fall_asleep_invalid_keeps_previous_and_flags_error() {
        for (bad in listOf("90", "61", "-5", "abc", "1.5", "99999999999999999999", "1e1")) {
            assertEquals(bad, FallResult(40, true), SleepCalc.resolveFall(bad, 40))
        }
    }

    @Test fun shift_moves_time_and_wraps() {
        assertEquals(t(7, 30), SleepCalc.shift(t(7, 0), 30))
        assertEquals(t(23, 59), SleepCalc.shift(t(0, 0), -1))
        assertEquals(t(0, 14), SleepCalc.shift(t(23, 59), 15))
        assertEquals(t(6, 0), SleepCalc.shift(t(7, 0), -60))
    }

    @Test fun shift_handles_huge_and_negative_input() {
        assertTrue(SleepCalc.shift(Int.MAX_VALUE, Int.MAX_VALUE) in 0 until 1440)
        assertTrue(SleepCalc.shift(Int.MIN_VALUE, -1) in 0 until 1440)
        assertEquals(t(7, 0), SleepCalc.shift(t(7, 0), 1440 * 3))
    }
}
