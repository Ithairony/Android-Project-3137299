package com.griffith.androidproject3137299.sensors

import android.content.SharedPreferences
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.core.content.edit
import kotlinx.coroutines.suspendCancellableCoroutine
import java.time.LocalDate
import kotlin.coroutines.resume

// Step logic shared by the Home screen and the background StepCheckWorker.
// The step counter chip counts on its own all day, even when no app is listening,
// so reading it once in a while is enough to know today's steps.
object StepTracker {

    private const val KEY_DATE = "steps date"
    private const val KEY_BASELINE = "steps baseline"
    private const val KEY_LAST_TOTAL = "steps last total"

    // Switches the sensor on, waits for one value, then switches it off straight away
    suspend fun readOnce(sensorManager: SensorManager, sensor: Sensor): Int =
        suspendCancellableCoroutine { continuation ->
            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    sensorManager.unregisterListener(this)
                    if (continuation.isActive) continuation.resume(event.values[0].toInt())
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
            }
            sensorManager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_NORMAL)
            // Also unregister if the coroutine is cancelled (timeout or app closed)
            continuation.invokeOnCancellation { sensorManager.unregisterListener(listener) }
        }

    // The sensor gives total steps since the phone started, so today's steps are
    // the total minus a baseline. The last total read is saved every time, so on a
    // new day the baseline is where yesterday ended, and steps taken while the app
    // was closed still count.
    fun stepsToday(prefs: SharedPreferences, total: Int): Int {
        val today = LocalDate.now().toString()
        var baseline = prefs.getInt(KEY_BASELINE, -1)
        val savedDate = prefs.getString(KEY_DATE, null)
        val lastTotal = prefs.getInt(KEY_LAST_TOTAL, -1)

        // The counter goes back to 0 when the phone restarts
        val rebooted = lastTotal >= 0 && total < lastTotal

        if (savedDate != today || rebooted || baseline < 0) {
            baseline = when {
                rebooted -> 0                 // count from the restart
                lastTotal >= 0 -> lastTotal   // new day: continue from yesterday's last reading
                else -> total                 // very first reading ever
            }
            prefs.edit {
                putString(KEY_DATE, today)
                putInt(KEY_BASELINE, baseline)
            }
        }
        prefs.edit { putInt(KEY_LAST_TOTAL, total) }
        return total - baseline
    }
}