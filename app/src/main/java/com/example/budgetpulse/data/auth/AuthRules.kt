package com.example.budgetpulse.data.auth

import java.security.MessageDigest
import java.security.SecureRandom

/**
 * The rules for accounts: what is a valid email or password,
 * and how a password is scrambled (hashed) before it is saved.
 * No Android code here, so it is easy to unit test.
 */
object AuthRules {
    const val MIN_PASSWORD_LENGTH = 6

    private val EMAIL_PATTERN = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")

    /** "  Ann@Mail.COM " and "ann@mail.com" are the same account. */
    fun normalizeEmail(email: String): String = email.trim().lowercase()

    // Each check returns an error message, or null when everything is fine.
    fun validateName(name: String): String? =
        if (name.isBlank()) "Enter your name." else null

    fun validateEmail(email: String): String? =
        if (EMAIL_PATTERN.matches(normalizeEmail(email))) null else "Enter a valid email address."

    fun validatePassword(password: String): String? =
        if (password.length >= MIN_PASSWORD_LENGTH) null
        else "Password must be at least $MIN_PASSWORD_LENGTH characters."

    /** A random value mixed into the password, so equal passwords look different. */
    fun newSalt(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return bytes.toHex()
    }

    fun hashPassword(password: String, salt: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest((salt + password).toByteArray(Charsets.UTF_8))
        return digest.toHex()
    }

    fun matches(password: String, salt: String, expectedHash: String): Boolean =
        MessageDigest.isEqual(
            hashPassword(password, salt).toByteArray(),
            expectedHash.toByteArray()
        )

    private fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }
}
