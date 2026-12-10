package com.griffith.androidproject3137299.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitLogDao {

    // IGNORE: ticking a habit that is already logged today does nothing instead of crashing
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(log: HabitLogEntity)

    @Query("DELETE FROM habit_logs WHERE habitId = :habitId AND date = :date")
    suspend fun delete(habitId: Int, date: String)

    // All logs from a date onwards (for example, since Monday), updating live
    @Query("SELECT * FROM habit_logs WHERE date >= :fromDate")
    fun getLogsSince(fromDate: String): Flow<List<HabitLogEntity>>
}