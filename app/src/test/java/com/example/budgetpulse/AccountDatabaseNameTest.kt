package com.example.budgetpulse

import com.example.budgetpulse.data.local.db.accountDatabaseNameFor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class AccountDatabaseNameTest {

    @Test
    fun sameEmailAlwaysGetsSameDatabase() {
        assertEquals(
            accountDatabaseNameFor("test@example.com"),
            accountDatabaseNameFor("  TEST@example.com  ")
        )
    }

    @Test
    fun twoAccountsUseDifferentDatabases() {
        assertNotEquals(
            accountDatabaseNameFor("alice@example.com"),
            accountDatabaseNameFor("bob@example.com")
        )
    }

    @Test
    fun originalDatabaseIsLeftUntouched() {
        assertNotEquals("budgetpulse.db", accountDatabaseNameFor("alice@example.com"))
    }
}
