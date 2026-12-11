package com.griffith.androidproject3137299.sensors

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.edit
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeoutOrNull

// How often the step count is read while the app is open.
// The hardware keeps counting in between, so no steps are lost.
private const val STEP_READ_INTERVAL_MS = 30_000L

// Returns today's steps, or null before the first reading.
// Every 30 seconds the sensor is switched on, read once and switched off again.
// Nothing runs while enabled is false (no step habit, no permission, app not visible).
@Composable
fun rememberStepCount(enabled: Boolean): Int? {
    val context = LocalContext.current
    val sensorManager = remember { context.getSystemService(Context.SENSOR_SERVICE) as SensorManager }
    val stepSensor = remember { sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER) }
    // Stores today's baseline so the count survives closing the app
    val prefs = remember { context.getSharedPreferences("Settings", Context.MODE_PRIVATE) }

    var steps by remember { mutableStateOf<Int?>(null) }

    // The effect only exists while enabled is true; when it turns false, the loop is cancelled
    if (enabled) {
        if (stepSensor != null) {
            LaunchedEffect(Unit) {
                while (true) {
                    // Wait at most 5 seconds for a reading, then try again next round
                    val total = withTimeoutOrNull(5_000L) { StepTracker.readOnce(sensorManager, stepSensor) }
                    if (total != null) steps = StepTracker.stepsToday(prefs, total)
                    delay(STEP_READ_INTERVAL_MS)
                }
            }
        } else {
            // Emulator has no step sensor, so we simulate one. The fake "hardware total" is
            // saved and keeps growing, then goes through the same baseline logic as the real
            // sensor, so the count survives leaving the screen and restarting the app.
            LaunchedEffect(Unit) {
                while (true) {
                    val total = prefs.getInt("simulated step total", 0) + 1
                    prefs.edit { putInt("simulated step total", total) }
                    steps = StepTracker.stepsToday(prefs, total)
                    delay(1000)   // one fake step every second
                }
            }
        }
    }
    return steps
}