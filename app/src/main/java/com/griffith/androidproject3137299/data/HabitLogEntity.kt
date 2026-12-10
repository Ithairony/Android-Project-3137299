package com.griffith.androidproject3137299.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

// One row = one habit completed on one day. This is the history the Progress screen reads.
// The pair (habitId, date) is the primary key, so a habit can only be logged once per day.
// The foreign key deletes a habit's logs automatically when the habit is deleted (CASCADE).
@Entity(
    tableName = "habit_logs",
    primaryKeys = ["habitId", "date"],
    foreignKeys = [
        ForeignKey(
            entity = HabitEntity::class,
            parentColumns = ["id"],
            childColumns = ["habitId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("habitId")]
)


data class HabitLogEntity(
    val habitId: Int,
    val date: String,   // "2026-12-10"
)