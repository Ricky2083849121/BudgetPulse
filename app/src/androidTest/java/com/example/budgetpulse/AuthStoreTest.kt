package com.example.budgetpulse

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.budgetpulse.data.auth.AuthResult
import com.example.budgetpulse.data.auth.AuthStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Checks that accounts and the login flag are really saved with DataStore.
 * Note: this runs on the real emulator data, so it can log you out of the app there.
 */
@RunWith(AndroidJUnit4::class)
class AuthStoreTest {

    private lateinit var store: AuthStore

    // A new email each time, so old test data cannot get in the way.
    private fun newEmail() = "user${System.nanoTime()}@test.com"

    @Before
    fun setUp() {
        store = AuthStore(ApplicationProvider.getApplicationContext(), log = {})
    }

    @Test
    fun register_savesTheAccount_andLogsIn() = runBlocking {
        val email = newEmail()

        val result = store.register("Ann", email, "secret1")

        val state = store.authState.first()
        assertEquals(AuthResult.Success, result)
        assertTrue(state.loggedIn)
        assertEquals(email, state.email)
        assertEquals("Ann", state.name)
    }

    @Test
    fun logout_clearsTheLoginFlag() = runBlocking {
        store.register("Ann", newEmail(), "secret1")

        store.logout()

        assertFalse(store.authState.first().loggedIn)
    }

    @Test
    fun login_withTheRightPassword_works() = runBlocking {
        val email = newEmail()
        store.register("Ann", email, "secret1")
        store.logout()

        val result = store.login(email, "secret1")

        assertEquals(AuthResult.Success, result)
        assertTrue(store.authState.first().loggedIn)
    }

    @Test
    fun login_withTheWrongPassword_fails() = runBlocking {
        val email = newEmail()
        store.register("Ann", email, "secret1")
        store.logout()

        val result = store.login(email, "not-the-password")

        assertTrue(result is AuthResult.Failure)
        assertFalse(store.authState.first().loggedIn)
    }

    @Test
    fun register_sameEmailTwice_isRejected() = runBlocking {
        val email = newEmail()
        store.register("Ann", email, "secret1")

        val second = store.register("Bob", email, "another1")

        assertTrue(second is AuthResult.Failure)
    }
}
