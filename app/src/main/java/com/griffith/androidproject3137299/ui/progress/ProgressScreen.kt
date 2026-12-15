package com.griffith.androidproject3137299.ui.progress

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.griffith.androidproject3137299.ui.components.SectionLabel
import com.griffith.androidproject3137299.ui.progress.components.HabitWeekRow
import com.griffith.androidproject3137299.ui.progress.components.StatCard
import com.griffith.androidproject3137299.ui.progress.components.WeeklyCompletionCard
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.material3.AlertDialog
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.style.TextAlign

private fun daysText(n: Int) = if (n == 1) "1 day" else "$n days"

@Composable
fun ProgressScreen(vm: ProgressViewModel = viewModel()) {
    val state by vm.state.collectAsState()
    ProgressContent(state, onDelete = { vm.delete(it) })
}

// Weekly overview: completion chart, streaks and each habit's week.
// ProgressScreen gets the real data from ProgressViewModel; ProgressContent only draws it.
@Composable
fun ProgressContent(state: ProgressUiState, onDelete: (Int) -> Unit) {
    // The habit the user long pressed, waiting for confirmation (null = no dialog)
    var habitToDelete by remember { mutableStateOf<HabitWeek?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Progress",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Small steps. Real momentum.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item { WeeklyCompletionCard(state) }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    value = daysText(state.currentStreak),
                    label = "Current streak",
                    icon = Icons.Outlined.LocalFireDepartment,
                    highlighted = true,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    value = daysText(state.bestStreak),
                    label = "Best streak",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(verticalAlignment = Alignment.Bottom) {
                SectionLabel("Habit history")
                Spacer(Modifier.weight(1f))
                Text(
                    text = "This week",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (state.habits.isEmpty()) {
            item {
                Text(
                    text = "No habits yet. Add one on the Home screen and your week will show up here.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(state.habits, key = { it.id }) { habit ->
                HabitWeekRow(habit, onLongPress = { habitToDelete = habit })
            }
            item {
                Text(
                    text = "Hold to delete a habit",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
    // Same confirmation as on Home, so deleting is never an accident
    habitToDelete?.let { habit ->
        AlertDialog(
            onDismissRequest = { habitToDelete = null },
            title = { Text("Delete habit?") },
            text = { Text("\"${habit.name}\" and its history will be removed permanently.") },
            confirmButton = {
                TextButton(onClick = {
                    onDelete(habit.id)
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
