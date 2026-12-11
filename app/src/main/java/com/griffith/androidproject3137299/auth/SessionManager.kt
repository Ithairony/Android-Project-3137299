package com.griffith.androidproject3137299.auth

import android.content.Context
import androidx.core.content.edit

// Remembers who is logged in, so the user only logs in once.
// The session stays until they press Log out.
class SessionManager(context: Context) {

    private val prefs = context.getSharedPreferences("Settings", Context.MODE_PRIVATE)

    val isLoggedIn: Boolean
        get() = prefs.getInt(KEY_USER_ID, -1) != -1

    val userName: String
        get() = prefs.getString(KEY_USER_NAME, "") ?: ""

    fun logIn(userId: Int, name: String) = prefs.edit {
        putInt(KEY_USER_ID, userId)
        putString(KEY_USER_NAME, name)
    }

    fun logOut() = prefs.edit {
        remove(KEY_USER_ID)
        remove(KEY_USER_NAME)
    }

    private companion object {
        const val KEY_USER_ID = "logged in user id"
        const val KEY_USER_NAME = "logged in user name"
    }
}