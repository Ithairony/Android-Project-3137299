package com.griffith.androidproject3137299.ui.addhabit.components

import android.app.DatePickerDialog
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.format.DateTimeFormatter

// CHANGED: the formatter moved here, only this row uses it
private val dateFormatter = DateTimeFormatter.ofPattern("d MMMM yyyy")

// Shows when the habit starts and opens a date picker when tapped
@Composable
fun StartDateRow(
    startDate: LocalDate,
    onStartDateChange: (LocalDate) -> Unit
) {
    // CHANGED: the component gets its own context
    val context = LocalContext.current

    Row(
        modifier = Modifier
            .clickable {
                val dialog = DatePickerDialog(
                    context,
                    { _, year, month, day ->
                        // DatePickerDialog counts months from 0, LocalDate from 1
                        // CHANGED: send the new date back instead of setting it here
                        onStartDateChange(LocalDate.of(year, month + 1, day))
                    },
                    startDate.year,
                    startDate.monthValue - 1,
                    startDate.dayOfMonth
                )
                // A habit can't start in the past
                dialog.datePicker.minDate = System.currentTimeMillis()
                dialog.show()
            }
            .padding(top = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Outlined.CalendarMonth,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = if (startDate == LocalDate.now()) "Starts today · ${startDate.format(dateFormatter)}"
            else "Starts on ${startDate.format(dateFormatter)}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.width(4.dp))
        Icon(
            imageVector = Icons.Filled.KeyboardArrowDown,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp)
        )
    }
}