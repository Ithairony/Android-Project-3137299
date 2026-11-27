package com.griffith.androidproject3137299.ui.home

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.DirectionsWalk
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.AddTask
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import com.griffith.androidproject3137299.data.AppDatabase
import com.griffith.androidproject3137299.data.HabitEntity
import com.griffith.androidproject3137299.notifications.notifyHabitCompleted
import com.griffith.androidproject3137299.openProfile
import com.griffith.androidproject3137299.sensors.distanceInMetres
import com.griffith.androidproject3137299.sensors.rememberLocation
import com.griffith.androidproject3137299.sensors.rememberStepCount
import com.griffith.androidproject3137299.ui.components.SectionLabel
import com.griffith.androidproject3137299.ui.components.StreakCard
import kotlinx.coroutines.launch
import java.time.LocalDate

// Declaring a fake Habit just for design purposes
data class Habit(
    val id: Int,
    val name: String,
    val description: String,
    val time: String,
    val isDone: Boolean,
    val stepGoal: Int? = null,        // Only set for step based habits
    // Only set for location based habits
    val latitude: Double? = null,
    val longitude: Double? = null,
    val radius: Int = 100             // Metres from the location that count as "arrived"
)

@Composable
fun HabitRow(habit: Habit, steps: Int?, location: Location?, onToggle: () -> Unit, onLongPress: () -> Unit) {
    // Tap toggles the habit, long press asks to delete it
    OutlinedCard(
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))   // keeps the ripple inside the rounded corners
            .combinedClickable(
                onClick = onToggle,
                onLongClick = onLongPress
            )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Check circle: filled with a tick when done, just an outline when not
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
                    .background(
                        color = if (habit.isDone) MaterialTheme.colorScheme.primary
                        else Color.Transparent
                    ), contentAlignment = Alignment.Center
            ) {
                // If a habit is done it adds a check Icon
                if (habit.isDone) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = "Done",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = habit.name,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = habit.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                // Live progress, only for habits with a step goal
                if (habit.stepGoal != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.DirectionsWalk,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "${steps ?: 0} / ${habit.stepGoal} steps",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                // Live distance, only for habits with a location ( ***ONLY FOR DEMO*** I don't want this displayed on the habit )
                // Tells the user this habit ticks itself using GPS
                if (habit.latitude != null && habit.longitude != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.Place,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Ticks when you arrive",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
            // Reminder time in a small chip, only if the habit has one
            if (habit.time.isNotBlank()) {
                // Reminder time in a small chip
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = habit.time,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

// CTA to add habit if habits list is empty
@Composable
fun EmptyHabits() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Icon in a soft circle
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.AddTask,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(36.dp)
            )
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = "No habits yet",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Tap + to add your first habit",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun HomeScreen(onAddHabit: () -> Unit) {
    val context = LocalContext.current

    // Database access
    val dao = remember { AppDatabase.get(context).habitDao() }
    val scope = rememberCoroutineScope()

    // Today, as text for the database and as a weekday index (Monday = 0)
    val today = LocalDate.now()
    val todayText = today.toString()
    val todayIndex = today.dayOfWeek.value - 1

    // Every habit in the table; updates automatically when the table changes
    val allHabits by remember { dao.getAll() }.collectAsState(initial = emptyList())

    // Only habits that have started and are scheduled for today's weekday
    val todayEntities = allHabits.filter { entity ->
        entity.startDate <= todayText && todayIndex.toString() in entity.days.split(",")
    }
    val habits = todayEntities.map { it.toHabit(todayText) }

    // Variable to store remaining tasks
    val remaining = habits.count { !it.isDone }

    // Streak: consecutive days, where every habit due that day was completed
    val prefs = remember { context.getSharedPreferences("Settings", Context.MODE_PRIVATE) }
    val yesterdayText = today.minusDays(1).toString()

    var streak by remember { mutableStateOf(prefs.getInt("streak", 0)) }
    var lastPerfectDay by remember { mutableStateOf(prefs.getString("last perfect day", null)) }

    // If the last perfect day was before yesterday, the streak is broken
    val streakDays = if (lastPerfectDay == todayText || lastPerfectDay == yesterdayText) streak else 0

    // When the last habit of the day is ticked, today counts toward the streak
    val allDoneToday = habits.isNotEmpty() && remaining == 0

    LaunchedEffect(allDoneToday) {
        if (allDoneToday && lastPerfectDay != todayText) {
            // Continue the streak if yesterday was perfect, otherwise start a new one
            streak = if (lastPerfectDay == yesterdayText) streak + 1 else 1
            lastPerfectDay = todayText
            prefs.edit {
                putInt("streak", streak)
                putString("last perfect day", todayText)
            }
        }
    }

    // Marks a habit done or not done today, and saves it
    fun setDone(habitId: Int, done: Boolean) {
        val entity = todayEntities.find { it.id == habitId } ?: return
        scope.launch {
            dao.update(entity.copy(lastCompletedDate = if (done) todayText else null))
        }
    }

    // The habit the user long pressed, waiting for confirmation (null = no dialog)
    var habitToDelete by remember { mutableStateOf<Habit?>(null) }

    fun deleteHabit(habitId: Int) {
        val entity = allHabits.find { it.id == habitId } ?: return
        scope.launch { dao.delete(entity) }
    }

    // Number of habits completed today
    val done = habits.count { it.isDone }

    // Checks if a permission has already been granted
    fun isGranted(permission: String) =
        ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED

    var hasStepPermission by remember { mutableStateOf(isGranted(Manifest.permission.ACTIVITY_RECOGNITION)) }
    var hasLocationPermission by remember { mutableStateOf(isGranted(Manifest.permission.ACCESS_FINE_LOCATION)) }

    // One launcher that can ask for several permissions in a single dialog flow
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        results[Manifest.permission.ACTIVITY_RECOGNITION]?.let { hasStepPermission = it }
        results[Manifest.permission.ACCESS_FINE_LOCATION]?.let { hasLocationPermission = it }
    }

    // Which sensors do the current habits need?
    val hasStepHabit = habits.any { it.stepGoal != null }
    val hasLocationHabit = habits.any { it.latitude != null && it.longitude != null }

    // Ask only for the permissions that are actually needed
    LaunchedEffect(hasStepHabit, hasLocationHabit) {
        val needed = buildList {
            if (hasStepHabit && !hasStepPermission) add(Manifest.permission.ACTIVITY_RECOGNITION)
            if (hasLocationHabit && !hasLocationPermission) {
                add(Manifest.permission.ACCESS_FINE_LOCATION)
                add(Manifest.permission.ACCESS_COARSE_LOCATION)
            }
            // Sensor habits send a notification when they complete themselves
            if ((hasStepHabit || hasLocationHabit) && !isGranted(Manifest.permission.POST_NOTIFICATIONS)) {
                add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        if (needed.isNotEmpty()) permissionLauncher.launch(needed.toTypedArray())
    }

    // Listen to the sensor only when it's useful
    val steps = rememberStepCount(enabled = hasStepPermission && hasStepHabit)

    // Every time the step count changes, complete any step habit that reached its goal
    LaunchedEffect(steps) {
        if (steps == null) return@LaunchedEffect
        habits.forEach{ habit ->
            val goal = habit.stepGoal
            if (goal != null && !habit.isDone && steps >= goal) {
                setDone(habit.id, true)
                notifyHabitCompleted(
                    context, habit.id,
                    "\"${habit.name}\" completed",
                    "You reached $goal steps. Nice work!"
                )
            }
        }
    }

    // Listen to GPS only when a location habit exists and permission was given
    val location = rememberLocation(enabled = hasLocationPermission && hasLocationHabit)

    // Every time the position changes, complete any location habit the user has arrived at
    LaunchedEffect(location) {
        val current = location ?: return@LaunchedEffect
        habits.forEach { habit ->
            val lat = habit.latitude
            val lng = habit.longitude
            if (lat != null && lng != null && !habit.isDone &&
                distanceInMetres(current, lat, lng) <= habit.radius
            ) {
                setDone(habit.id, true)
                notifyHabitCompleted(
                    context, habit.id,
                    "\"${habit.name}\" completed",
                    "You've arrived. Nice work!"
                )
            }
        }
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        // One scrolling list for the whole screen: header first, then the habits
        LazyColumn(
            modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(
                start = 16.dp, end = 16.dp, top = 16.dp, bottom = 88.dp
            ), verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Today",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = when {
                                habits.isEmpty() -> "No habits yet, add your first one"
                                remaining == 0 -> "All done for today!"
                                remaining == 1 -> "1 habit to complete"
                                else -> "$remaining habits to complete"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    // Round container to store user Initials
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .clickable { openProfile(context, "Igor Thairony") }
                            .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                        contentAlignment = Alignment.Center) {
                        Text(
                            text = "IT",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

            }

            item {
                StreakCard(
                    days = streakDays, onShare = {
                        // Implicit intent: share the current streak
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(
                                Intent.EXTRA_TEXT, "I'm on a $streakDays day habit streak!"
                            )
                        }
                        context.startActivity(
                            Intent.createChooser(
                                shareIntent, "Share your streak"
                            )
                        )
                    })
            }

            if (habits.isEmpty()) {
                // Display the call to action
                item { EmptyHabits() }
            } else {
                // Item for the progress bar on top as depending on the amount of habits it stays out of the screen
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Progress",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { habits.count { it.isDone } / habits.size.toFloat() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                        )

                        // Share button only appears once every habit is done
                        if (remaining == 0) {
                            TextButton(
                                onClick = {
                                    // Implicit intent: Android shows every app that can send text
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        // Message to be shown when sharing intent
                                        putExtra(
                                            Intent.EXTRA_TEXT,
                                            "I've completed all ${habits.size} of my habits today!"
                                        )
                                    }
                                    context.startActivity(
                                        Intent.createChooser(
                                            shareIntent, "Share your progress"
                                        )
                                    )
                                }) {
                                Icon(
                                    imageVector = Icons.Outlined.Share,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("Share progress")
                            }
                        }
                    }
                }
                item { SectionLabel("Today's checklist") }
                item {
                    Text(
                        text = "Tap to complete, hold to delete.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                // One HabitRow per habit
                items(habits, key = { it.id }) { habit ->
                    HabitRow(
                        habit = habit,
                        steps = steps,
                        location = location,
                        onToggle = { setDone(habit.id, !habit.isDone) },
                        onLongPress = { habitToDelete = habit }
                    )
                }
            }
        }

        FloatingActionButton(
            onClick = onAddHabit,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(14.dp)
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Add habit")
        }

        // Confirmation before deleting, only shown after a long press
        habitToDelete?.let { habit ->
            AlertDialog(
                onDismissRequest = { habitToDelete = null },
                title = { Text("Delete habit?") },
                text = { Text("\"${habit.name}\" will be removed permanently.") },
                confirmButton = {
                    TextButton(onClick = {
                        deleteHabit(habit.id)
                        habitToDelete = null
                    }) {
                        Text("Delete", color = MaterialTheme.colorScheme.error)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { habitToDelete = null }) { Text("Cancel") }
                }
            )
        }
    }
}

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