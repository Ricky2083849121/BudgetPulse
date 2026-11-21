package com.example.budgetpulse.data.auth

import android.content.Context
import android.util.Log
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.authDataStore by preferencesDataStore(name = "auth")

/** Who is logged in right now. */
data class AuthState(
    val loggedIn: Boolean = false,
    val name: String = "",
    val email: String = ""
)

sealed interface AuthResult {
    data object Success : AuthResult
    data class Failure(val message: String) : AuthResult
}

/**
 * Saves local accounts and the "who is logged in" flag with DataStore.
 * Passwords are never saved as plain text, only as a salted hash.
 * We never write emails or passwords to the log.
 */
class AuthStore(
    context: Context,
    private val log: (String) -> Unit = { Log.d(TAG, it) }
) {
    private val store = context.applicationContext.authDataStore

    private val sessionKey = stringPreferencesKey("session_email")
    private fun nameKey(email: String) = stringPreferencesKey("name:$email")
    private fun saltKey(email: String) = stringPreferencesKey("salt:$email")
    private fun hashKey(email: String) = stringPreferencesKey("hash:$email")

    val authState: Flow<AuthState> = store.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { p ->
            val email = p[sessionKey]
            if (email != null && p[hashKey(email)] != null) {
                AuthState(loggedIn = true, name = p[nameKey(email)].orEmpty(), email = email)
            } else {
                AuthState()
            }
        }

    suspend fun register(name: String, email: String, password: String): AuthResult {
        val problem = AuthRules.validateName(name)
            ?: AuthRules.validateEmail(email)
            ?: AuthRules.validatePassword(password)
        if (problem != null) {
            log("Sign up rejected: invalid input")
            return AuthResult.Failure(problem)
        }

        val e = AuthRules.normalizeEmail(email)
        val salt = AuthRules.newSalt()
        var result: AuthResult = AuthResult.Success

        // Check and save inside one edit, so two sign-ups cannot clash.
        store.edit { p ->
            if (p[hashKey(e)] != null) {
                result = AuthResult.Failure("An account with this email already exists. Please log in.")
            } else {
                p[nameKey(e)] = name.trim()
                p[saltKey(e)] = salt
                p[hashKey(e)] = AuthRules.hashPassword(password, salt)
                p[sessionKey] = e
            }
        }
        log(if (result is AuthResult.Success) "Account created, user logged in" else "Sign up rejected: email already used")
        return result
    }

    suspend fun login(email: String, password: String): AuthResult {
        val e = AuthRules.normalizeEmail(email)
        var result: AuthResult = AuthResult.Failure(WRONG_LOGIN)

        store.edit { p ->
            val salt = p[saltKey(e)]
            val hash = p[hashKey(e)]
            if (salt != null && hash != null && AuthRules.matches(password, salt, hash)) {
                p[sessionKey] = e
                result = AuthResult.Success
            }
        }
        log(if (result is AuthResult.Success) "Login success" else "Login failed")
        return result
    }

    suspend fun logout() {
        store.edit { it.remove(sessionKey) }
        log("Logged out")
    }

    private companion object {
        const val TAG = "AuthStore"
        // Same message for a wrong email and a wrong password, on purpose.
        const val WRONG_LOGIN = "Wrong email or password."
    }
}
