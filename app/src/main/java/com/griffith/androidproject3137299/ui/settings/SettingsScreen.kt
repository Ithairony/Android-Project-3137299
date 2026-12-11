package com.griffith.androidproject3137299.ui.settings

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import android.provider.Settings
import com.griffith.androidproject3137299.openProfile
import com.griffith.androidproject3137299.ui.components.SectionLabel
import android.app.TimePickerDialog
import androidx.core.content.edit
import com.griffith.androidproject3137299.auth.SessionManager
import java.time.LocalTime


@Composable
fun SettingsScreen(isDarkMode: Boolean, onDarkModeChange: (Boolean) -> Unit) {

    val context = LocalContext.current

    // Same preferences file used for dark mode
    val prefs = remember { context.getSharedPreferences("Settings", Context.MODE_PRIVATE) }

    // The logged in user, shown on the profile card
    val session = remember { SessionManager(context) }

    // Habit reminders switch, saved so it survives closing the app
    var habitReminders by remember { mutableStateOf(prefs.getBoolean("habit reminders", true)) }

    // Quiet hours, 22:00 to 07:00 by default
    var quietStart by remember {
        mutableStateOf(LocalTime.parse(prefs.getString("quiet start", "22:00") ?: "22:00"))
    }
    var quietEnd by remember {
        mutableStateOf(LocalTime.parse(prefs.getString("quiet end", "07:00") ?: "07:00"))
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(10.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Header
        Text(
            text = "Settings",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Your account, your routine",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // Profile Section
        SectionLabel("Profile")
        ProfileCard(
            name = session.userName,
            email = session.userEmail,
            onClick = { openProfile(context, session.userName) }
        )

        // Reminders Section
        // Uses SettingsGroup to group 2 rows in one card
        SectionLabel("Reminders")
        SettingsGroup {
            SettingsSwitchRow(
                icon = Icons.Outlined.Notifications,
                title = "Habit Reminders",
                description = if (habitReminders) "On · Uses each habit's time" else "Off",
                checked = habitReminders,
                onCheckedChange = {
                    habitReminders = it
                    prefs.edit { putBoolean("habit reminders", it) }
                }
            )
            HorizontalDivider()
            SettingsNavRow(
                icon = Icons.Outlined.Bedtime,
                title = "Quiet hours",
                description = "$quietStart to $quietEnd",
                onClick = {
                    // First ask when quiet hours start...
                    TimePickerDialog(context, { _, hour, minute ->
                        val start = LocalTime.of(hour, minute)

                        // ...then when they end
                        TimePickerDialog(context, { _, endHour, endMinute ->
                            val end = LocalTime.of(endHour, endMinute)
                            quietStart = start
                            quietEnd = end
                            prefs.edit {
                                putString("quiet start", start.toString())
                                putString("quiet end", end.toString())
                            }
                        }, quietEnd.hour, quietEnd.minute, true).apply {
                            setTitle("Quiet hours end")
                        }.show()

                    }, quietStart.hour, quietStart.minute, true).apply {
                        setTitle("Quiet hours start")
                    }.show()
                }
            )
            HorizontalDivider()
            SettingsNavRow(
                icon = Icons.Outlined.Tune,
                title = "Notification settings",
                description = "Manage how reminders appear",
                onClick = {
                    // Implicit intent: asks Android to open its notification settings for this app
                    val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                        putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                    }
                    context.startActivity(intent)
                }
            )
        }

        // Appearance Section to choose between Dark and Light mode
        SectionLabel("Appearance")
        SettingsGroup {
            SettingsSwitchRow(
                icon = if (isDarkMode) Icons.Outlined.DarkMode else Icons.Outlined.LightMode,
                title = "Dark mode",
                description = if (isDarkMode) "On" else "Off",
                checked = isDarkMode,
                onCheckedChange = onDarkModeChange
            )
        }
    }
}

// A card that groups several setting rows.
// The rows are passed as content, so it's used like a Column:
// SettingsGroup { SettingsSwitchRow(...); SettingsNavRow(...) }
@Composable
fun SettingsGroup(content: @Composable ColumnScope.() -> Unit) {
    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        )
    ) {
        content()
    }
}

@Composable
fun SettingsSwitchRow(
    icon: ImageVector,
    title: String,
    description: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 15.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ){
        SettingsRowLabel(icon, title, description, Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
fun SettingsNavRow(
    icon: ImageVector,
    title: String,
    description: String? = null,
    onClick: () -> Unit,
) {
   Row(
       modifier = Modifier
           .clickable(onClick = onClick)
           .padding(horizontal = 15.dp, vertical = 10.dp)
           .fillMaxWidth(),
       verticalAlignment = Alignment.CenterVertically
   ) {
       SettingsRowLabel(icon, title, description, Modifier.weight(1f))
       Icon(
           imageVector = Icons.Filled.KeyboardArrowDown,
           contentDescription = (null),
           tint = MaterialTheme.colorScheme.onSurfaceVariant
       )
   }
}

// Icon + title + optional description. Shared by both row types.
@Composable
private fun SettingsRowLabel(
    icon: ImageVector,
    title: String,
    description: String?,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.width(16.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold
            )
            if (description != null) {
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun ProfileCard(name: String, email: String, onClick: () -> Unit) {

    // Declaring a variable to store user initials ( Igor Thairony -> IT )
    val initials = name
        .split(" ")
        .mapNotNull { it.firstOrNull()?.uppercaseChar() }
        .take(2)
        .joinToString("")

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Row(
            modifier = Modifier
                .padding(15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Round container to store user Initials
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initials,
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = email,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }

}
