package com.example.budgetpulse

import com.example.budgetpulse.data.auth.AuthRules
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Tests the account rules. They are plain Kotlin, so no phone is needed. */
class AuthRulesTest {

    @Test
    fun validateEmail_acceptsNormalEmails_andRejectsBadOnes() {
        assertNull(AuthRules.validateEmail("ann@mail.com"))
        assertNull(AuthRules.validateEmail("  Ann@Mail.COM  "))
        assertNotNull(AuthRules.validateEmail("ann"))
        assertNotNull(AuthRules.validateEmail("ann@mail"))
        assertNotNull(AuthRules.validateEmail("an n@mail.com"))
    }

    @Test
    fun validatePassword_needsAtLeastSixCharacters() {
        assertNotNull(AuthRules.validatePassword("12345"))
        assertNull(AuthRules.validatePassword("123456"))
    }

    @Test
    fun validateName_rejectsBlankNames() {
        assertNotNull(AuthRules.validateName("   "))
        assertNull(AuthRules.validateName("Ann"))
    }

    @Test
    fun normalizeEmail_trimsAndLowercases() {
        assertEquals("ann@mail.com", AuthRules.normalizeEmail("  Ann@Mail.COM "))
    }

    @Test
    fun hashPassword_isNotThePassword_andIsRepeatable() {
        val salt = AuthRules.newSalt()

        val first = AuthRules.hashPassword("secret1", salt)
        val second = AuthRules.hashPassword("secret1", salt)

        assertNotEquals("secret1", first)
        assertEquals(first, second)
    }

    @Test
    fun hashPassword_changesWithTheSalt() {
        val a = AuthRules.hashPassword("secret1", "salt-a")
        val b = AuthRules.hashPassword("secret1", "salt-b")

        assertNotEquals(a, b)
    }

    @Test
    fun matches_trueForRightPassword_falseForWrongOne() {
        val salt = AuthRules.newSalt()
        val hash = AuthRules.hashPassword("secret1", salt)

        assertTrue(AuthRules.matches("secret1", salt, hash))
        assertFalse(AuthRules.matches("secret2", salt, hash))
    }
}
