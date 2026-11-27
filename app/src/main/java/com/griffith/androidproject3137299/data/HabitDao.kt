package com.griffith.androidproject3137299.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitDao {

    // All habits, ordered by reminder time. Flow means the screen
    // updates automatically whenever the table changes.
    @Query("SELECT * FROM habits ORDER BY reminderTime")
    fun getAll(): Flow<List<HabitEntity>>

    @Insert
    suspend fun insert(habit: HabitEntity)

    @Update
    suspend fun update(habit: HabitEntity)

    @Delete
    suspend fun delete(habit: HabitEntity)
}