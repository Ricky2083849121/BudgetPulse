package com.example.budgetpulse

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.budgetpulse.domain.model.Transaction
import com.example.budgetpulse.domain.model.TransactionType
import com.example.budgetpulse.ui.components.BudgetActions
import com.example.budgetpulse.ui.components.TransactionForm
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * UI tests for "Delete transaction" on the Edit screen.
 * A transaction must only be deleted after the user confirms.
 * No real database is used: delete just records the id it was given.
 */
@RunWith(AndroidJUnit4::class)
class DeleteConfirmationUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val deletedIds = mutableListOf<Long>()

    private val sample = Transaction(
        id = 42L,
        title = "Lunch",
        amount = 12.5,
        type = TransactionType.EXPENSE,
        category = "Food",
        date = 1_700_000_000_000L
    )

    private val noActions = BudgetActions({}, {}, {}, {}, {}, {})

    private fun showEditForm() {
        deletedIds.clear()
        composeRule.setContent {
            // 400dp wide = the phone layout, whatever emulator is used.
            Box(Modifier.width(400.dp).fillMaxHeight()) {
                TransactionForm(
                    heading = "Edit transaction",
                    onBack = {},
                    actions = noActions,
                    onSave = {},
                    initial = sample,
                    onDelete = { id -> deletedIds.add(id) }
                )
            }
        }
    }

    private fun tapDelete() {
        composeRule.onNodeWithTag("delete_transaction").performScrollTo().performClick()
    }

    @Test
    fun tappingDelete_asksForConfirmation_andDoesNotDeleteYet() {
        showEditForm()

        tapDelete()

        composeRule.onNodeWithText("Delete this transaction?").assertIsDisplayed()
        composeRule.onNodeWithText("\"Lunch\" will be removed. This can't be undone.").assertIsDisplayed()
        assertTrue(deletedIds.isEmpty())
    }

    @Test
    fun cancel_keepsTheTransaction() {
        showEditForm()
        tapDelete()

        composeRule.onNodeWithTag("cancel_delete").performClick()

        composeRule.waitForIdle()
        composeRule.onNodeWithText("Delete this transaction?").assertDoesNotExist()
        assertTrue(deletedIds.isEmpty())
    }

    @Test
    fun confirm_deletesTheRightTransaction() {
        showEditForm()
        tapDelete()

        composeRule.onNodeWithTag("confirm_delete").performClick()

        composeRule.waitUntil(5_000) { deletedIds.isNotEmpty() }
        assertEquals(listOf(42L), deletedIds.toList())
        composeRule.onNodeWithText("Delete this transaction?").assertDoesNotExist()
    }
}
