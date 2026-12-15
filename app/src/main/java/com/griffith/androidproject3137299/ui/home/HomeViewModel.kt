package com.griffith.androidproject3137299.ui.home

import android.app.Application
import android.content.Context
import android.location.Location
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.edit
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.griffith.androidproject3137299.auth.SessionManager
import com.griffith.androidproject3137299.data.AppDatabase
import com.griffith.androidproject3137299.data.HabitEntity
import com.griffith.androidproject3137299.data.HabitLogEntity
import com.griffith.androidproject3137299.notifications.notifyHabitCompleted
import com.griffith.androidproject3137299.sensors.distanceInMetres
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

// What the home screen shows for each habit
data class Habit(
    val id: Int,
    val name: String,
    val description: String,
    val time: String,
    val isDone: Boolean,
    val stepGoal: Int? = null,        // Only set for step based habits
    val latitude: Double? = null,     // Only set for location based habits
    val longitude: Double? = null,
    val radius: Int = 100             // Metres from the location that count as "arrived"
)

// Turns a database row into what the home screen displays.
// A habit is "done" if it was last completed today.
fun HabitEntity.toHabit(today: String) = Habit(
    id = id,
    name = name,
    description = description,
    time = reminderTime ?: "",
    isDone = lastCompletedDate == today,
    stepGoal = stepGoal,
    latitude = latitude,
    longitude = longitude,
    radius = radius
)

// Holds today's habits and the streak, and decides when sensor habits are complete.
// The screen only draws this state and passes sensor values in.
// AndroidViewModel gives us the Application, needed for Room, SharedPreferences and notifications.
class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.get(application).habitDao()
    private val userId = SessionManager(application).userId
    private val logDao = AppDatabase.get(application).habitLogDao()
    private val prefs = application.getSharedPreferences("Settings", Context.MODE_PRIVATE)

    // Streak values are saved separately for each account (same keys as ProgressViewModel)
    private val streakKey = "streak $userId"
    private val bestStreakKey = "best streak $userId"
    private val lastPerfectDayKey = "last perfect day $userId"

    // Functions instead of values, so they always return the real current date
    private fun todayText() = LocalDate.now().toString()
    private fun yesterdayText() = LocalDate.now().minusDays(1).toString()

    // Today's habits: already started and scheduled for today's weekday.
    // Updates automatically whenever the habits table changes.
    val habits: StateFlow<List<Habit>> = dao.getAll(userId)
        .map { entities ->
            val today = LocalDate.now()
            val todayIndex = (today.dayOfWeek.value - 1).toString()   // Monday = 0
            entities
                .filter { it.startDate <= today.toString() && todayIndex in it.days.split(",") }
                .map { it.toHabit(today.toString()) }
        }
        // Turns the Flow into a StateFlow, which always has a current value.
        // Keeps listening 5 seconds after the screen leaves, so rotation doesn't restart the query.
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Streak: consecutive days where every habit due that day was completed
    private var streak by mutableStateOf(prefs.getInt(streakKey, 0))
    private var lastPerfectDay by mutableStateOf(prefs.getString(lastPerfectDayKey, null))

    // If the last perfect day was before yesterday, the streak is broken
    val streakDays: Int
        get() = if (lastPerfectDay == todayText() || lastPerfectDay == yesterdayText()) streak else 0

    init {
        // Whenever the list changes, check if today just became a perfect day
        viewModelScope.launch {
            habits.collect { list ->
                if (list.isNotEmpty() && list.all { it.isDone }) recordPerfectDay()
            }
        }
    }

    // Counts today toward the streak, only once per day
    private fun recordPerfectDay() {
        val today = todayText()
        if (lastPerfectDay == today) return
        // Continue the streak if yesterday was perfect, otherwise start a new one
        streak = if (lastPerfectDay == yesterdayText()) streak + 1 else 1
        lastPerfectDay = today
        // Best streak only ever goes up
        val best = maxOf(prefs.getInt(bestStreakKey, 0), streak)
        prefs.edit {
            putInt(streakKey, streak)
            putString(lastPerfectDayKey, today)
            putInt(bestStreakKey, best)
        }
    }

    // Marks a habit done or not done today, and keeps the history in habit_logs
    fun setDone(habitId: Int, done: Boolean) {
        val today = todayText()
        viewModelScope.launch {
            dao.setLastCompleted(habitId, if (done) today else null)
            if (done) logDao.insert(HabitLogEntity(habitId, today))
            else logDao.delete(habitId, today)
        }
    }

    // Removes a habit permanently
    fun delete(habitId: Int) {
        viewModelScope.launch { dao.deleteById(habitId) }
    }

    // Called by the screen when the step count changes
    fun onStepsChanged(steps: Int) {
        habits.value.forEach { habit ->
            val goal = habit.stepGoal
            if (goal != null && !habit.isDone && steps >= goal) {
                complete(habit, "You reached $goal steps. Nice work!")
            }
        }
    }

    // Called by the screen when the GPS position changes
    fun onLocationChanged(location: Location) {
        habits.value.forEach { habit ->
            val lat = habit.latitude
            val lng = habit.longitude
            if (lat != null && lng != null && !habit.isDone &&
                distanceInMetres(location, lat, lng) <= habit.radius
            ) {
                complete(habit, "You've arrived. Nice work!")
            }
        }
    }

    // Ticks a sensor habit and tells the user with a notification
    private fun complete(habit: Habit, message: String) {
        setDone(habit.id, true)
        notifyHabitCompleted(getApplication(), habit.id, "\"${habit.name}\" completed", message)
    }
}