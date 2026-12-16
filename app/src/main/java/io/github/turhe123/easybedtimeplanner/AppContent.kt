package io.github.turhe123.easybedtimeplanner

import android.text.format.DateFormat
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import java.time.LocalTime

@Composable
fun AppContent(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val is24 = DateFormat.is24HourFormat(context)
    var loaded by rememberSaveable { mutableStateOf(false) }
    var mode by rememberSaveable { mutableStateOf(Mode.WAKE) }
    var wakeTime by rememberSaveable { mutableIntStateOf(-1) }
    var bedTime by rememberSaveable { mutableIntStateOf(-1) }
    var fall by rememberSaveable { mutableIntStateOf(SleepCalc.DEFAULT_FALL) }
    var fallText by rememberSaveable { mutableStateOf(SleepCalc.DEFAULT_FALL.toString()) }
    var fallError by rememberSaveable { mutableStateOf(false) }
    var showPicker by rememberSaveable { mutableStateOf(false) }
    var showInfo by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (!loaded) {
            val s = Store.load(context)
            mode = s.mode; wakeTime = s.wakeTime; bedTime = s.bedTime
            fall = s.fall; fallText = s.fall.toString()
            loaded = true
        }
    }
    fun persist() {
        val s = Saved(mode, wakeTime, bedTime, fall)
        scope.launch { Store.save(context, s) }
    }

    if (showInfo) {
        BackHandler { showInfo = false }
        AboutSleep(onBack = { showInfo = false }, modifier = modifier)
        return
    }

    val time = if (mode == Mode.WAKE) wakeTime else bedTime
    fun setTime(value: Int) {
        if (mode == Mode.WAKE) wakeTime = value else bedTime = value
        persist()
    }

    Column(
        modifier.imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ModeButton("Wake Up At", mode == Mode.WAKE, Modifier.weight(1f)) { mode = Mode.WAKE; persist() }
            ModeButton("Go To Bed At", mode == Mode.BED, Modifier.weight(1f)) { mode = Mode.BED; persist() }
        }
        Text(
            if (mode == Mode.WAKE) "Pick the time you need to wake up. We show when to go to bed."
            else "Pick the time you go to bed. We show when to wake up.",
            style = MaterialTheme.typography.bodyMedium,
        )
        Text(
            if (time < 0) "No time set" else SleepCalc.formatClock(time, is24),
            style = MaterialTheme.typography.displayMedium,
            modifier = Modifier.fillMaxWidth(),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { showPicker = true }, modifier = Modifier.heightIn(min = 48.dp)) { Text("Set Time") }
            if (mode == Mode.BED) {
                OutlinedButton(
                    onClick = { val n = LocalTime.now(); setTime(n.hour * 60 + n.minute) },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) { Text("Now") }
            }
        }
        OutlinedTextField(
            value = fallText,
            onValueChange = {
                fallText = it
                val r = SleepCalc.resolveFall(it, fall)
                fallError = r.error
                if (!r.error) { fall = r.value; persist() }
            },
            label = { Text("Minutes to fall asleep") },
            supportingText = {
                Text(if (fallError) "Enter 0 to 60" else "How long you usually take to doze off. Changes the times below.")
            },
            isError = fallError,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
        )
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Good times", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            TextButton(onClick = { showInfo = true }, modifier = Modifier.heightIn(min = 48.dp)) { Text("How It Works") }
        }
        if (time < 0) {
            Text("Set a time to see results", style = MaterialTheme.typography.bodyLarge)
        } else {
            SleepCalc.results(mode, time, fall).forEach { ResultRow(it, is24) }
        }
    }

    if (showPicker) {
        TimeDialog(
            is24 = is24,
            initial = if (time >= 0) time else if (mode == Mode.WAKE) 7 * 60 else 23 * 60,
            onDismiss = { showPicker = false },
            onPick = { setTime(it); showPicker = false },
        )
    }
}

@Composable
private fun ModeButton(label: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    if (selected) Button(onClick, modifier.heightIn(min = 48.dp)) { Text(label) }
    else OutlinedButton(onClick, modifier.heightIn(min = 48.dp)) { Text(label) }
}

@Composable
private fun ResultRow(row: SleepRow, is24: Boolean) {
    Surface(tonalElevation = 2.dp, shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(SleepCalc.formatClock(row.minuteOfDay, is24), style = MaterialTheme.typography.titleLarge)
                Text(SleepCalc.formatSleep(row.cycles), style = MaterialTheme.typography.bodyMedium)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("${row.cycles} cycles", style = MaterialTheme.typography.labelLarge)
                if (row.recommended) {
                    Text("Recommended", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@Composable
private fun TimeDialog(is24: Boolean, initial: Int, onDismiss: () -> Unit, onPick: (Int) -> Unit) {
    var time by rememberSaveable { mutableIntStateOf(initial) }
    val steps = listOf(60 to "hour", 15 to "min", 1 to "min")
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Choose a time") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(SleepCalc.formatClock(time, is24), style = MaterialTheme.typography.displaySmall)
                Text("Tap the buttons to move the time later or earlier.", style = MaterialTheme.typography.bodySmall)
                steps.forEach { (size, unit) ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { time = SleepCalc.shift(time, -size) },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                        ) { Text("-$size $unit") }
                        OutlinedButton(
                            onClick = { time = SleepCalc.shift(time, size) },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                        ) { Text("+$size $unit") }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onPick(time) }, modifier = Modifier.heightIn(min = 48.dp)) { Text("OK") }
        },
        dismissButton = { TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) { Text("Cancel") } },
    )
}

@Composable
private fun AboutSleep(onBack: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("About Sleep", style = MaterialTheme.typography.headlineSmall)
        Text(
            "Your sleep runs in cycles. One cycle is about 90 minutes. Waking up at the end of a cycle, " +
                "rather than in the middle of one, usually feels easier.",
            style = MaterialTheme.typography.bodyLarge,
        )
        Text(
            "Adults do well with 5 to 6 cycles, which is 7.5 to 9 hours of sleep. " +
                "The times also add the minutes you need to fall asleep, which you can change on the main screen.",
            style = MaterialTheme.typography.bodyLarge,
        )
        Text(
            "This is information only, not medical advice. Everyone sleeps differently. " +
                "Talk to a doctor if you have trouble sleeping.",
            style = MaterialTheme.typography.bodyMedium,
        )
        Button(onClick = onBack, modifier = Modifier.heightIn(min = 48.dp)) { Text("Back to calculator") }
    }
}
