package com.griffith.androidproject3137299.auth

import android.app.Application
import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.griffith.androidproject3137299.data.AppDatabase
import com.griffith.androidproject3137299.data.UserEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Register and login logic. The screen only shows the fields, the error and the loading state.
class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val userDao = AppDatabase.get(application).userDao()
    private val session = SessionManager(application)

    var error by mutableStateOf<String?>(null)
        private set
    var isLoading by mutableStateOf(false)
        private set

    fun clearError() {
        error = null
    }

    fun register(name: String, email: String, password: String, onSuccess: () -> Unit) {
        val cleanName = name.trim()
        val cleanEmail = email.trim().lowercase()

        error = when {
            cleanName.isBlank() -> "Please enter your name."
            !Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches() -> "Please enter a valid email."
            password.length < 6 -> "Password must have at least 6 characters."
            else -> null
        }
        if (error != null) return

        isLoading = true
        viewModelScope.launch {
            if (userDao.findByEmail(cleanEmail) != null) {
                error = "An account with this email already exists."
            } else {
                val salt = PasswordHasher.newSalt()
                // Hashing is slow on purpose, so it runs off the main thread
                val hash = withContext(Dispatchers.Default) { PasswordHasher.hash(password, salt) }
                val id = userDao.insert(
                    UserEntity(name = cleanName, email = cleanEmail, passwordHash = hash, salt = salt)
                )
                session.logIn(id.toInt(), cleanName, cleanEmail)
                onSuccess()
            }
            isLoading = false
        }
    }

    fun login(email: String, password: String, onSuccess: () -> Unit) {
        val cleanEmail = email.trim().lowercase()
        if (cleanEmail.isBlank() || password.isEmpty()) {
            error = "Please enter your email and password."
            return
        }

        isLoading = true
        viewModelScope.launch {
            val user = userDao.findByEmail(cleanEmail)
            val correct = user != null && withContext(Dispatchers.Default) {
                PasswordHasher.verify(password, user.salt, user.passwordHash)
            }
            if (user != null && correct) {
                session.logIn(user.id, user.name, user.email)
                onSuccess()
            } else {
                // Same message for a wrong email or a wrong password,
                // so nobody can find out which emails have accounts
                error = "Email or password is incorrect."
            }
            isLoading = false
        }
    }
}