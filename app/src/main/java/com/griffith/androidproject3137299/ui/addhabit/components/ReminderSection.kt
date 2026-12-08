package com.griffith.androidproject3137299.ui.addhabit.components

import android.app.TimePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.griffith.androidproject3137299.ui.settings.SettingsGroup
import com.griffith.androidproject3137299.ui.settings.SettingsSwitchRow
import java.time.LocalTime
import java.time.format.DateTimeFormatter

private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

// "Remind me" switch and, when on, a card to pick the reminder time.
// Reuses the Settings screen components so both screens look the same.
@Composable
fun ReminderSection(
    remindMe: Boolean,
    timeOfReminder: LocalTime,
    onRemindMeChange: (Boolean) -> Unit,
    onTimeChange: (LocalTime) -> Unit
) {
    val context = LocalContext.current

    SettingsGroup {
        SettingsSwitchRow(
            icon = Icons.Outlined.Notifications,
            title = "Remind me",
            description = "A nudge to stay on track",
            checked = remindMe,
            onCheckedChange = onRemindMeChange
        )

        if (remindMe) {
            OutlinedCard(
                onClick = {
                    TimePickerDialog(
                        context,
                        // Send the chosen time back to the screen
                        { _, hour, minute -> onTimeChange(LocalTime.of(hour, minute)) },
                        timeOfReminder.hour,
                        timeOfReminder.minute,
                        true // 24 hour clock
                    ).show()
                },
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = "Reminder time",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = timeOfReminder.format(timeFormatter),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Icon(
                        imageVector = Icons.Filled.KeyboardArrowDown,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}