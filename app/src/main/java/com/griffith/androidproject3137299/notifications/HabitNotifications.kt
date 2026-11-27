package com.griffith.androidproject3137299.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import android.Manifest
import com.griffith.androidproject3137299.R

// Every notification belongs to a channel; users can control each channel in Settings
const val HABIT_CHANNEL_ID = "habit_updates"

// Creates the channel once. Safe to call every time the app starts.
fun createHabitChannel(context: Context) {
    val channel = NotificationChannel(
        HABIT_CHANNEL_ID,
        "Habit updates",
        NotificationManager.IMPORTANCE_DEFAULT
    ).apply {
        description = "Tells you when a habit completes itself"
    }
    context.getSystemService(NotificationManager::class.java)
        .createNotificationChannel(channel)
}

// Shows a notification when a step or location habit ticks itself
fun notifyHabitCompleted(context: Context, habitId: Int, title: String, message: String) {
    // Without permission Android would ignore it, so stop early
    if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
        != PackageManager.PERMISSION_GRANTED
    ) return

    val notification = NotificationCompat.Builder(context, HABIT_CHANNEL_ID)
        .setSmallIcon(R.drawable.ic_launcher_foreground)
        .setContentTitle(title)
        .setContentText(message)
        .setAutoCancel(true)        // disappears when tapped
        .build()

    // Using the habit id means each habit has its own notification
    NotificationManagerCompat.from(context).notify(habitId, notification)
}