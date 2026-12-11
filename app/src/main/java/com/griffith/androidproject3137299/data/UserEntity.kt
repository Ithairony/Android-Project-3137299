package com.griffith.androidproject3137299.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

// One row per account. The password itself is never stored, only a salted hash.
// The unique index stops two accounts from using the same email.
@Entity(
    tableName = "users",
    indices = [Index(value = ["email"], unique = true)]
)
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val email: String,
    val passwordHash: String,
    val salt: String    // Random value mixed into the password before hashing, so equal passwords get different hashes
)