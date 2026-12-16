package io.github.turhe123.easybedtimeplanner

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

private val Context.dataStore by preferencesDataStore("bedtime_settings")

data class Saved(val mode: Mode, val wakeTime: Int, val bedTime: Int, val fall: Int)

/** Saves the tab, the two chosen times (-1 means not set yet) and the fall-asleep minutes. */
object Store {
    private val MODE = intPreferencesKey("mode")
    private val WAKE = intPreferencesKey("wake_time")
    private val BED = intPreferencesKey("bed_time")
    private val FALL = intPreferencesKey("fall")

    suspend fun load(context: Context): Saved {
        val p = context.dataStore.data.first()
        return Saved(
            mode = if (p[MODE] == 1) Mode.BED else Mode.WAKE,
            wakeTime = p[WAKE]?.takeIf { it in 0 until 1440 } ?: -1,
            bedTime = p[BED]?.takeIf { it in 0 until 1440 } ?: -1,
            fall = p[FALL]?.takeIf { it in 0..SleepCalc.MAX_FALL } ?: SleepCalc.DEFAULT_FALL,
        )
    }

    suspend fun save(context: Context, s: Saved) {
        context.dataStore.edit {
            it[MODE] = if (s.mode == Mode.BED) 1 else 0
            it[WAKE] = s.wakeTime
            it[BED] = s.bedTime
            it[FALL] = s.fall
        }
    }
}
