package com.griffith.androidproject3137299.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitDao {
    // These functions have no body because HabitDao (Data Access Object) is an interface.
    // The annotations tell Room what each one does, and Room generates the real code when the app builds

    // Only the logged in user's habits, ordered by reminder time
    @Query("SELECT * FROM habits WHERE userId = :userId ORDER BY reminderTime")
    fun getAll(userId: Int): Flow<List<HabitEntity>>

    // Same habits, but read once instead of as a live Flow.
    // Used by the background StepCheckWorker, which only needs the current list.
    @Query("SELECT * FROM habits WHERE userId = :userId")
    suspend fun getAllNow(userId: Int): List<HabitEntity>

    // Marks a habit done (date) or not done (null) without loading the whole row
    @Query("UPDATE habits SET lastCompletedDate = :date WHERE id = :id")
    suspend fun setLastCompleted(id: Int, date: String?)

    @Query("DELETE FROM habits WHERE id = :id")
    suspend fun deleteById(id: Int)


    @Insert
    suspend fun insert(habit: HabitEntity)

    @Update
    suspend fun update(habit: HabitEntity)

    @Delete
    suspend fun delete(habit: HabitEntity)
}