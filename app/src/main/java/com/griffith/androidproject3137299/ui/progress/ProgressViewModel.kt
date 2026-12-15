package com.griffith.androidproject3137299.ui.progress

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.griffith.androidproject3137299.auth.SessionManager
import com.griffith.androidproject3137299.data.AppDatabase
import com.griffith.androidproject3137299.data.HabitEntity
import com.griffith.androidproject3137299.data.HabitLogEntity
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter

// Builds this week's progress from the habits table and the habit_logs history.
// Updates live: ticking a habit on Home changes the chart here straight away.
class ProgressViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.get(application)
    private val prefs = application.getSharedPreferences("Settings", Context.MODE_PRIVATE)
    private val monday = LocalDate.now().with(DayOfWeek.MONDAY)

    // Logged in user. Declared before state, because state uses them straight away.
    private val userId = SessionManager(application).userId
    private val streakKey = "streak $userId"
    private val bestStreakKey = "best streak $userId"
    private val lastPerfectDayKey = "last perfect day $userId"

    // Emits whenever this user's streak values change in SharedPreferences,
    // so the streak cards update as soon as Home records a perfect day
    private val streakChanges = callbackFlow {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key == streakKey || key == bestStreakKey || key == lastPerfectDayKey) trySend(Unit)
        }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        trySend(Unit)   // first value, so combine can start straight away
        awaitClose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }

    // combine: whenever the habits, the logs or the streak change, the state is rebuilt
    val state: StateFlow<ProgressUiState> =
        combine(
            db.habitDao().getAll(userId),
            db.habitLogDao().getLogsSince(monday.toString()),
            streakChanges
        ) { habits, logs, _ ->
            buildState(habits, logs)
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            buildState(emptyList(), emptyList())
        )

    // Deletes a habit; its logs go too (CASCADE), and Home updates automatically
    fun delete(habitId: Int) {
        viewModelScope.launch { db.habitDao().deleteById(habitId) }
    }

    private fun buildState(habits: List<HabitEntity>, logs: List<HabitLogEntity>): ProgressUiState {
        val today = LocalDate.now()
        val todayIndex = today.dayOfWeek.value - 1          // Monday = 0
        val done = logs.map { it.habitId to it.date }.toSet()

        // One row per habit that has already started
        val weeks = habits
            .filter { it.startDate <= today.toString() }
            .map { habit ->
                val scheduled = habit.days.split(",").mapNotNull { it.toIntOrNull() }.toSet()
                val days = (0..6).map { i ->
                    val date = monday.plusDays(i.toLong()).toString()
                    when {
                        i !in scheduled || date < habit.startDate -> DayStatus.Off
                        (habit.id to date) in done -> DayStatus.Done
                        i == todayIndex -> DayStatus.Today
                        i < todayIndex -> DayStatus.Missed
                        else -> DayStatus.Upcoming
                    }
                }
                HabitWeek(habit.id, habit.name, habit.reminderTime ?: "", days)
            }

        // Same streak rule as Home: broken if the last perfect day was before yesterday
        val streak = prefs.getInt(streakKey, 0)
        val lastPerfect = prefs.getString(lastPerfectDayKey, null)
        val current = if (lastPerfect == today.toString() ||
            lastPerfect == today.minusDays(1).toString()) streak else 0

        return ProgressUiState(
            weekLabel = "Week of " + monday.format(DateTimeFormatter.ofPattern("d MMM")),
            todayIndex = todayIndex,
            currentStreak = current,
            bestStreak = maxOf(prefs.getInt(bestStreakKey, 0), current),
            habits = weeks
        )
    }
}