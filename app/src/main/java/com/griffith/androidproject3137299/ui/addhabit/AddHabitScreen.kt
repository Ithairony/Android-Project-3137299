package com.griffith.androidproject3137299.ui.addhabit

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.griffith.androidproject3137299.data.HabitType
import com.griffith.androidproject3137299.ui.addhabit.components.FieldLabel
import com.griffith.androidproject3137299.ui.addhabit.components.FrequencySelector
import com.griffith.androidproject3137299.ui.addhabit.components.HabitTypeDropdown
import com.griffith.androidproject3137299.ui.addhabit.components.LocationPicker
import com.griffith.androidproject3137299.ui.addhabit.components.ReminderSection
import com.griffith.androidproject3137299.ui.addhabit.components.StartDateRow
import com.griffith.androidproject3137299.ui.addhabit.components.StepGoalField

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddHabitScreen(onBack: () -> Unit, vm: AddHabitViewModel = viewModel()) {

    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 24.dp)
            .verticalScroll(rememberScrollState()) // Makes sure the form is scrollable on small screens
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    tint = MaterialTheme.colorScheme.primary,
                    contentDescription = "Go back to previous page"
                )
            }
            Column {
                Text(
                    text = "Add Habit",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Make time for a small daily win.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

        }
        // Form
        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Habit name
            FieldLabel("Habit name")
            OutlinedTextField(
                value = vm.habitName,
                onValueChange = { vm.habitName = it },
                placeholder = { Text("e.g. Study") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            // Description of habit
            FieldLabel("Description")
            OutlinedTextField(
                value = vm.habitDescription,
                onValueChange = { vm.habitDescription = it },
                placeholder = { Text("e.g. Study for exam") },
                minLines = 1,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            // Category of habit
            HabitTypeDropdown(
                habitType = vm.habitType,
                onHabitTypeChange = { vm.habitType = it }
            )
            // Extra field for step habits
            if (vm.habitType == HabitType.Steps) {
                StepGoalField(
                    stepGoal = vm.stepGoal,
                    onStepGoalChange = { vm.stepGoal = it }
                )
            }

            // Extra field for location habits
            if (vm.habitType == HabitType.Location) {
                LocationPicker(
                    savedLocation = vm.savedLocation,
                    onLocationChange = { vm.savedLocation = it }
                )
            }

            // Frequency of habit
            FrequencySelector(
                everyDay = vm.everyDay,
                selectedDays = vm.selectedDays,
                onEveryDayChange = { vm.everyDay = it },
                onSelectedDaysChange = { vm.selectedDays = it }
            )

            Spacer(Modifier.height(8.dp))

            // Reminder
            ReminderSection(
                remindMe = vm.remindMe,
                timeOfReminder = vm.timeOfReminder,
                onRemindMeChange = { vm.remindMe = it },
                onTimeChange = { vm.timeOfReminder = it }
            )

            // Habit start date
            StartDateRow(
                startDate = vm.startDate,
                onStartDateChange = { vm.startDate = it }
            )

            Spacer(Modifier.height(16.dp))

            // Save button
            Button(
                onClick = {
                    vm.save { name ->
                        Toast.makeText(context, "Habit \"$name\" saved", Toast.LENGTH_SHORT).show()
                        onBack()   // go back only after the save has finished
                    }
                },
                enabled = vm.canSave,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text(text = "SAVE HABIT", fontWeight = FontWeight.SemiBold)
            }
            Text(
                text = "You can delete a habit anytime by holding it.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

