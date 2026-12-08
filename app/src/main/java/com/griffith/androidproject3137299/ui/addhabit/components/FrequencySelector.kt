package com.griffith.androidproject3137299.ui.addhabit.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp


// 0 = Monday ... 6 = Sunday
val ALL_DAYS = setOf(0, 1, 2, 3, 4, 5, 6)
private val dayLetters = listOf("M", "T", "W", "T", "F", "S", "S")
private val dayNames =
    listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")

// Lets the user choose which days a habit repeats on.
// It stores nothing itself: the screen passes the values in and receives changes through the callbacks.
@Composable
fun FrequencySelector(
    everyDay: Boolean,
    selectedDays: Set<Int>,
    onEveryDayChange: (Boolean) -> Unit,
    onSelectedDaysChange: (Set<Int>) -> Unit
) {
    // Text shown under the days
    val frequencyText = when {
        selectedDays.size == 7 -> "Repeats every day."
        selectedDays.isEmpty() -> "Pick at least one day."
        else -> "Repeats on " + selectedDays.sorted().joinToString(", ") { dayNames[it] } + "."
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        FieldLabel("Frequency")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ChoicePill(
                text = "Every day",
                selected = everyDay,
                onClick = {
                    onEveryDayChange(true)
                    onSelectedDaysChange(ALL_DAYS)
                },
                modifier = Modifier.weight(1f)
            )
            ChoicePill(
                text = "Custom days",
                selected = !everyDay,
                onClick = { onEveryDayChange(false) },
                modifier = Modifier.weight(1f)
            )
        }

        // Day circles, only shown in custom days mode
        if (!everyDay) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                dayLetters.forEachIndexed { index, letter ->
                    val isSelected = index in selectedDays
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .border(1.dp, MaterialTheme.colorScheme.primary, CircleShape)
                            .clickable {
                                // Toggle this day on or off and send the new set back to the screen
                                onSelectedDaysChange(
                                    if (isSelected) selectedDays - index else selectedDays + index
                                )
                            }
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = letter,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                            else MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        Text(
            text = frequencyText,
            style = MaterialTheme.typography.bodySmall,
            color = if (selectedDays.isEmpty()) MaterialTheme.colorScheme.error
            else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}