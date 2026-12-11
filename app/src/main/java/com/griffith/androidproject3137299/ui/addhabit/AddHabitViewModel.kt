package com.griffith.androidproject3137299.ui.addhabit

import android.app.Application
import android.location.Location
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.griffith.androidproject3137299.auth.SessionManager
import com.griffith.androidproject3137299.data.AppDatabase
import com.griffith.androidproject3137299.data.HabitEntity
import com.griffith.androidproject3137299.data.HabitType
import com.griffith.androidproject3137299.ui.addhabit.components.ALL_DAYS
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

// Holds the Add Habit form data and saves it to the database.
// The screen only displays this state, so the logic lives in one place
// and the form survives screen rotation.
// AndroidViewModel gives us the Application, which Room needs to open the database.
class AddHabitViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.get(application).habitDao()
    // The logged in user, who will own the new habit
    private val userId = SessionManager(application).userId

    // Form state
    var habitName by mutableStateOf("")
    var habitDescription by mutableStateOf("")
    var habitType by mutableStateOf(HabitType.Regular)
    var stepGoal by mutableStateOf("")
    var savedLocation by mutableStateOf<Location?>(null)
    var everyDay by mutableStateOf(true)
    var selectedDays by mutableStateOf(ALL_DAYS)
    var remindMe by mutableStateOf(true)
    var timeOfReminder by mutableStateOf(LocalTime.of(12, 0))
    var startDate by mutableStateOf(LocalDate.now())
    var isSaving by mutableStateOf(false)
        private set

    // No habit is saved without a name, at least one day, and the data its type needs
    val canSave: Boolean
        get() = !isSaving && habitName.isNotBlank() && selectedDays.isNotEmpty() && when (habitType) {
            HabitType.Regular -> true
            HabitType.Steps -> (stepGoal.toIntOrNull() ?: 0) > 0
            HabitType.Location -> savedLocation != null
        }

    // Builds the row and inserts it. onSaved runs after the insert has finished.
    fun save(onSaved: (habitName: String) -> Unit) {
        isSaving = true // Set is saving to true so no habit is saved twice in a row
        val newHabit = HabitEntity(
            name = habitName.trim(),
            userId = userId,
            description = habitDescription.trim(),
            type = habitType,
            days = selectedDays.sorted().joinToString(","),
            reminderTime = if (remindMe) timeOfReminder.format(DateTimeFormatter.ofPattern("HH:mm")) else null,
            startDate = startDate.toString(),
            stepGoal = if (habitType == HabitType.Steps) stepGoal.toIntOrNull() else null,
            latitude = if (habitType == HabitType.Location) savedLocation?.latitude else null,
            longitude = if (habitType == HabitType.Location) savedLocation?.longitude else null
        )
        // viewModelScope is cancelled automatically when the ViewModel is cleared
        viewModelScope.launch {
            dao.insert(newHabit)
            onSaved(newHabit.name)
        }
    }
}