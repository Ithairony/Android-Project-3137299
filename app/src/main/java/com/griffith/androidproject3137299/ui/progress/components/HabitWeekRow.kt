package com.griffith.androidproject3137299.ui.progress.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.griffith.androidproject3137299.ui.progress.DayStatus
import com.griffith.androidproject3137299.ui.progress.HabitWeek
import com.griffith.androidproject3137299.ui.progress.weekLetters

// One habit with a circle for each day of the week. Holding the card asks to delete it.
@Composable
fun HabitWeekRow(habit: HabitWeek, onLongPress: () -> Unit) {
    OutlinedCard(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))   // keeps the ripple inside the rounded corners
            .combinedClickable(
                onClick = {},
                onLongClick = onLongPress
            )
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = habit.name,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                if (habit.time.isNotBlank()) {
                    Text(
                        text = habit.time,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                habit.days.forEachIndexed { i, status ->
                    DayDot(letter = weekLetters[i], status = status)
                }
            }
        }
    }
}

// Done = filled with a tick, Missed = red cross, Today = outlined,
// Upcoming = grey, Off = faded letter (not scheduled that day)
@Composable
private fun DayDot(letter: String, status: DayStatus) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(
                when (status) {
                    DayStatus.Done -> colors.primary
                    DayStatus.Missed -> colors.errorContainer
                    DayStatus.Upcoming -> colors.surfaceContainerHighest
                    DayStatus.Today, DayStatus.Off -> Color.Transparent
                }
            )
            .then(
                if (status == DayStatus.Today) Modifier.border(1.5.dp, colors.primary, CircleShape)
                else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        when (status) {
            DayStatus.Done -> Icon(
                Icons.Filled.Check, contentDescription = "Done",
                tint = colors.onPrimary, modifier = Modifier.size(18.dp)
            )
            DayStatus.Missed -> Icon(
                Icons.Filled.Close, contentDescription = "Missed",
                tint = colors.onErrorContainer, modifier = Modifier.size(16.dp)
            )
            else -> Text(
                text = letter,
                style = MaterialTheme.typography.labelMedium,
                color = when (status) {
                    DayStatus.Today -> colors.primary
                    DayStatus.Off -> colors.onSurfaceVariant.copy(alpha = 0.3f)
                    else -> colors.onSurfaceVariant
                }
            )
        }
    }
}