package com.griffith.androidproject3137299.sensors

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorManager
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.griffith.androidproject3137299.auth.SessionManager
import com.griffith.androidproject3137299.data.AppDatabase
import com.griffith.androidproject3137299.data.HabitLogEntity
import com.griffith.androidproject3137299.notifications.notifyHabitCompleted
import kotlinx.coroutines.withTimeoutOrNull
import java.time.LocalDate
import java.util.concurrent.TimeUnit

// Runs in the background about every 15 minutes, even when MOTI is closed.
// Android wakes the app, it reads the step counter once, ticks any step habit
// that reached its goal, sends a notification, and goes back to sleep.
// No sensor listener runs in between, so it barely uses battery.
class StepCheckWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val context = applicationContext

        // Nobody logged in: nothing to check
        val userId = SessionManager(context).userId
        if (userId == -1) return Result.success()

        // No permission, or no step sensor (like the emulator): nothing to read
        val granted = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACTIVITY_RECOGNITION
        ) == PackageManager.PERMISSION_GRANTED
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val sensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
        if (!granted || sensor == null) return Result.success()

        val total = withTimeoutOrNull(5_000L) { StepTracker.readOnce(sensorManager, sensor) }
            ?: return Result.success()
        val prefs = context.getSharedPreferences("Settings", Context.MODE_PRIVATE)
        val steps = StepTracker.stepsToday(prefs, total)

        val db = AppDatabase.get(context)
        val today = LocalDate.now()
        val todayText = today.toString()
        val todayIndex = (today.dayOfWeek.value - 1).toString()   // Monday = 0

        // Step habits due today, started, not done yet, and goal reached
        db.habitDao().getAllNow(userId)
            .filter { it.startDate <= todayText && todayIndex in it.days.split(",") }
            .filter { it.lastCompletedDate != todayText }
            .forEach { habit ->
                val goal = habit.stepGoal ?: return@forEach
                if (steps >= goal) {
                    db.habitDao().setLastCompleted(habit.id, todayText)
                    db.habitLogDao().insert(HabitLogEntity(habit.id, todayText))
                    notifyHabitCompleted(
                        context, habit.id,
                        "\"${habit.name}\" completed",
                        "You reached $goal steps. Nice work!"
                    )
                }
            }
        return Result.success()
    }
}

// Schedules the check every 15 minutes (the minimum Android allows).
// KEEP means calling this again on every app start doesn't create duplicates.
fun scheduleStepChecks(context: Context) {
    val request = PeriodicWorkRequestBuilder<StepCheckWorker>(15, TimeUnit.MINUTES).build()
    WorkManager.getInstance(context).enqueueUniquePeriodicWork(
        "step check",
        ExistingPeriodicWorkPolicy.KEEP,
        request
    )
}