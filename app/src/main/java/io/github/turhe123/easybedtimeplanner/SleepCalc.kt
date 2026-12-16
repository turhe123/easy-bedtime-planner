package io.github.turhe123.easybedtimeplanner

enum class Mode { WAKE, BED }

data class SleepRow(val cycles: Int, val minuteOfDay: Int, val sleepMinutes: Int) {
    val recommended: Boolean get() = cycles >= 5
}

data class FallResult(val value: Int, val error: Boolean)

object SleepCalc {
    const val CYCLE_MINUTES = 90
    const val DEFAULT_FALL = 15
    const val MAX_FALL = 60
    private const val DAY = 1440
    private val CYCLE_COUNTS = listOf(6, 5, 4, 3)

    fun results(mode: Mode, anchor: Int, fall: Int): List<SleepRow> = CYCLE_COUNTS.map { c ->
        val sleep = c * CYCLE_MINUTES
        val raw = if (mode == Mode.WAKE) anchor.toLong() - sleep - fall else anchor.toLong() + sleep + fall
        SleepRow(c, Math.floorMod(raw, DAY.toLong()).toInt(), sleep)
    }

    fun formatClock(minuteOfDay: Int, is24: Boolean): String {
        val m = Math.floorMod(minuteOfDay, DAY)
        val h = m / 60
        val mm = (m % 60).toString().padStart(2, '0')
        if (is24) return h.toString().padStart(2, '0') + ":" + mm
        val h12 = if (h % 12 == 0) 12 else h % 12
        return "$h12:$mm " + if (h < 12) "AM" else "PM"
    }

    fun formatSleep(cycles: Int): String {
        val half = cycles * 3 // hours * 2
        val hours = if (half % 2 == 0) (half / 2).toString() else "${half / 2}.5"
        return "$hours hours of sleep"
    }

    fun resolveFall(text: String, previous: Int): FallResult {
        val t = text.trim()
        if (t.isEmpty()) return FallResult(DEFAULT_FALL, false)
        val n = if (t.all { it in '0'..'9' }) t.toIntOrNull() else null
        return if (n != null && n in 0..MAX_FALL) FallResult(n, false) else FallResult(previous, true)
    }

    /** Moves a time of day by [delta] minutes, wrapping past midnight. */
    fun shift(minuteOfDay: Int, delta: Int): Int =
        Math.floorMod(minuteOfDay.toLong() + delta.toLong(), DAY.toLong()).toInt()
}
