package com.example.budgetpulse.data.local.db

import java.util.UUID

/**
 * A stable database file name for each account.
 * Different accounts get different local transaction lists.
 */
fun accountDatabaseNameFor(email: String): String {
    val normalized = email.trim().lowercase()
    require(normalized.isNotEmpty()) { "An account name is required" }
    val id = UUID.nameUUIDFromBytes(normalized.toByteArray(Charsets.UTF_8))
    return "budgetpulse-user-$id.db"
}
