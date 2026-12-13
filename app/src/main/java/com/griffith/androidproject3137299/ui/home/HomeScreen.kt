package com.griffith.androidproject3137299.ui.home

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import androidx.lifecycle.viewmodel.compose.viewModel
import com.griffith.androidproject3137299.auth.SessionManager
import com.griffith.androidproject3137299.openProfile
import com.griffith.androidproject3137299.sensors.rememberLocation
import com.griffith.androidproject3137299.sensors.rememberStepCount
import com.griffith.androidproject3137299.ui.components.SectionLabel
import com.griffith.androidproject3137299.ui.components.StreakCard
import com.griffith.androidproject3137299.ui.home.components.EmptyHabits
import com.griffith.androidproject3137299.ui.home.components.HabitRow

@Composable
fun HomeScreen(onAddHabit: () -> Unit, vm: HomeViewModel = viewModel()) {
    val context = LocalContext.current

    // Today's habits and the streak come from the ViewModel
    val habits by vm.habits.collectAsState()
    val remaining = habits.count { !it.isDone }
    val streakDays = vm.streakDays

    // Logged in user's name, for the avatar and the profile page
    val userName = remember { SessionManager(context).userName }
    // "Igor Thairony" becomes "IT"
    val initials = userName.split(" ")
        .mapNotNull { it.firstOrNull()?.uppercaseChar() }
        .take(2)
        .joinToString("")

    // The habit the user long pressed, waiting for confirmation (null = no dialog)
    var habitToDelete by remember { mutableStateOf<Habit?>(null) }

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

    // Sensors only run while the app is on screen. When the user leaves the app,
    // the lifecycle drops below RESUMED and both sensors switch off.
    val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    val isVisible = lifecycleState.isAtLeast(Lifecycle.State.RESUMED)
    // Sensors stay in the UI; the ViewModel decides when a habit is complete.
    // Keyed on habits too, so a newly added habit is checked straight away.
    val steps = rememberStepCount(enabled = hasStepPermission && hasStepHabit  && isVisible)
    LaunchedEffect(steps, habits) {
        steps?.let { vm.onStepsChanged(it) }
    }

    val location = rememberLocation(enabled = hasLocationPermission && hasLocationHabit  && isVisible)
    LaunchedEffect(location, habits) {
        location?.let { vm.onLocationChanged(it) }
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
                            .clickable { openProfile(context, userName) }
                            .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                        contentAlignment = Alignment.Center) {
                        Text(
                            text = initials,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

            }

            // Streak card only appears once there's a streak to show
            if (streakDays > 0) {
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
                            text = if (remaining == 0) "Completed" else "Progress",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { (habits.size - remaining) / habits.size.toFloat() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp),
                            color = if (remaining == 0) MaterialTheme.colorScheme.tertiary
                                else MaterialTheme.colorScheme.primary,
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
                        onToggle = { vm.setDone(habit.id, !habit.isDone) },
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
                        vm.delete(habit.id)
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

