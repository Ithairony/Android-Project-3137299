package com.griffith.androidproject3137299.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

// One row in the "habits" table
@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val description: String,
    // Owner of this habit, so each account only sees its own habits
    @ColumnInfo(defaultValue = "0")
    val userId: Int = 0,
    val type: HabitType,                    // Regular, Steps or Location (stored as text)
    val days: String,                       // selected weekdays, e.g. "0,1,2,3,4,5,6"
    val reminderTime: String?,              // "08:00", or null if no reminder
    val startDate: String,                  // "2026-11-27"
    val stepGoal: Int? = null,              // only for Steps habits
    val latitude: Double? = null,           // only for Location habits
    val longitude: Double? = null,
    val radius: Int = 100,
    val lastCompletedDate: String? = null   // the last day it was ticked
    //No isDone since lastCompletedDate stores the day it was last ticked
    // lastCompletedDate == today   --> every habit automatically becomes undone at midnight, without any code resetting it.
)