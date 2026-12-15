package com.griffith.androidproject3137299.ui.progress

// Monday first, same order as the habit days (0 = Monday)
val weekLetters = listOf("M", "T", "W", "T", "F", "S", "S")

// What happened with one habit on one day of the week
enum class DayStatus { Done, Missed, Today, Upcoming, Off }   // Off = not scheduled that day

// One habit and its 7 days this week
data class HabitWeek(
    val id: Int,
    val name: String,
    val time: String,
    val days: List<DayStatus>
)

// Everything the Progress screen shows
data class ProgressUiState(
    val weekLabel: String,
    val todayIndex: Int,          // 0 = Monday
    val currentStreak: Int,
    val bestStreak: Int,
    val habits: List<HabitWeek>
) {
    // For each day: how many habits were done, out of how many were scheduled
    val dayTotals: List<Pair<Int, Int>>
        get() = (0..6).map { i ->
            val scheduled = habits.filter { it.days[i] != DayStatus.Off }
            scheduled.count { it.days[i] == DayStatus.Done } to scheduled.size
        }

    // Totals from Monday up to today
    val doneSoFar: Int get() = dayTotals.take(todayIndex + 1).sumOf { it.first }
    val dueSoFar: Int get() = dayTotals.take(todayIndex + 1).sumOf { it.second }
    val percentSoFar: Int get() = if (dueSoFar == 0) 0 else doneSoFar * 100 / dueSoFar
}

// Sample data for previews and testing the layout without a database
val sampleProgress = ProgressUiState(
    weekLabel = "Week of 7 Dec",
    todayIndex = 3,
    currentStreak = 2,
    bestStreak = 12,
    habits = listOf(
        HabitWeek(
            1,
            "Read for 15 minutes", "08:00",
            listOf(DayStatus.Done, DayStatus.Done, DayStatus.Done, DayStatus.Done,
                DayStatus.Upcoming, DayStatus.Upcoming, DayStatus.Upcoming)
        ),
        HabitWeek(
            2,
            "Walk 8000 steps", "",
            listOf(DayStatus.Done, DayStatus.Done, DayStatus.Missed, DayStatus.Today,
                DayStatus.Upcoming, DayStatus.Upcoming, DayStatus.Upcoming)
        ),
        HabitWeek(
            3,
            "Go to the gym", "18:30",
            listOf(DayStatus.Done, DayStatus.Off, DayStatus.Done, DayStatus.Today,
                DayStatus.Off, DayStatus.Upcoming, DayStatus.Off)
        )
    )
)
