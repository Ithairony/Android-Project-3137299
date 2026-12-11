package com.griffith.androidproject3137299.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [HabitEntity::class, HabitLogEntity::class, UserEntity::class],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun habitDao(): HabitDao
    abstract fun habitLogDao(): HabitLogDao
    abstract fun userDao(): UserDao

    companion object {
        // Only one database instance for the whole app
        @Volatile
        private var instance: AppDatabase? = null

        // Version 1 to 2: adds the habit_logs table without losing existing habits.
        // Habits already completed today are copied in, so today's ticks aren't lost.
        private val MIGRATION_ADD_HABIT_LOGS = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `habit_logs` (" +
                            "`habitId` INTEGER NOT NULL, " +
                            "`date` TEXT NOT NULL, " +
                            "PRIMARY KEY(`habitId`, `date`), " +
                            "FOREIGN KEY(`habitId`) REFERENCES `habits`(`id`) " +
                            "ON UPDATE NO ACTION ON DELETE CASCADE)"
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_habit_logs_habitId` ON `habit_logs` (`habitId`)")
                db.execSQL(
                    "INSERT OR IGNORE INTO habit_logs (habitId, date) " +
                            "SELECT id, lastCompletedDate FROM habits WHERE lastCompletedDate IS NOT NULL"
                )
            }
        }

        // Version 2 to 3: adds the users table for login
        private val MIGRATION_ADD_USERS = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `users` (" +
                            "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                            "`name` TEXT NOT NULL, " +
                            "`email` TEXT NOT NULL, " +
                            "`passwordHash` TEXT NOT NULL, " +
                            "`salt` TEXT NOT NULL)"
                )
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_users_email` ON `users` (`email`)")
            }
        }

        // Version 3 to 4: habits get an owner. Existing habits go to the first account created,
        // so nobody loses the habits they made before login existed.
        private val MIGRATION_HABITS_PER_USER = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE habits ADD COLUMN userId INTEGER NOT NULL DEFAULT 0")
                db.execSQL("UPDATE habits SET userId = COALESCE((SELECT MIN(id) FROM users), 0)")
            }
        }


        fun get(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "moti.db"
                )
                    .addMigrations(MIGRATION_ADD_HABIT_LOGS, MIGRATION_ADD_USERS, MIGRATION_HABITS_PER_USER)
                    .build()
                    .also { instance = it }
            }
    }
}