package com.griffith.androidproject3137299.auth

import android.content.Context
import androidx.core.content.edit

// Remembers who is logged in, so the user only logs in once.
// The session stays until they press Log out.
class SessionManager(context: Context) {

    private val prefs = context.getSharedPreferences("Settings", Context.MODE_PRIVATE)

    // -1 means nobody is logged in
    val userId: Int
        get() = prefs.getInt(KEY_USER_ID, -1)

    val isLoggedIn: Boolean
        get() = userId != -1

    val userName: String
        get() = prefs.getString(KEY_USER_NAME, "") ?: ""

    val userEmail: String
        get() = prefs.getString(KEY_USER_EMAIL, "") ?: ""

    fun logIn(userId: Int, name: String, email: String) = prefs.edit {
        putInt(KEY_USER_ID, userId)
        putString(KEY_USER_NAME, name)
        putString(KEY_USER_EMAIL, email)
    }

    fun logOut() = prefs.edit {
        remove(KEY_USER_ID)
        remove(KEY_USER_NAME)
        remove(KEY_USER_EMAIL)
    }

    private companion object {
        const val KEY_USER_ID = "logged in user id"
        const val KEY_USER_NAME = "logged in user name"
        const val KEY_USER_EMAIL = "logged in user email"
    }
}