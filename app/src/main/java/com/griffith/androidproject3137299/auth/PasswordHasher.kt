package com.griffith.androidproject3137299.auth

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

// Passwords are never saved as text. Each user gets a random salt, and the password
// is run through PBKDF2 (a deliberately slow hash) 100,000 times. Even if someone
// copied the database, they couldn't read the passwords, and identical passwords
// still produce different hashes because the salts are different.
object PasswordHasher {

    private const val ITERATIONS = 100_000
    private const val KEY_LENGTH_BITS = 256

    fun newSalt(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return Base64.getEncoder().encodeToString(bytes)
    }

    fun hash(password: String, salt: String): String {
        val spec = PBEKeySpec(password.toCharArray(), Base64.getDecoder().decode(salt), ITERATIONS, KEY_LENGTH_BITS)
        val bytes = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        spec.clearPassword()
        return Base64.getEncoder().encodeToString(bytes)
    }

    // Hashes the typed password with the user's salt and compares it with the saved hash.
    // MessageDigest.isEqual takes the same time whether the first or last character differs,
    // so the comparison doesn't leak hints about the hash.
    fun verify(password: String, salt: String, expectedHash: String): Boolean =
        MessageDigest.isEqual(hash(password, salt).toByteArray(), expectedHash.toByteArray())
}