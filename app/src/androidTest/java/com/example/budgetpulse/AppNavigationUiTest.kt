package com.example.budgetpulse

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.budgetpulse.navigation.AppNavigation
import com.example.budgetpulse.ui.theme.BudgetPulseTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * UI tests for the whole app's navigation: which screen opens first
 * (login state), the tabs, and log out.
 *
 * These use the app's real saved data on the emulator: each test makes a new
 * test account and the tests end logged out. That can log you out of the app there.
 */
@RunWith(AndroidJUnit4::class)
class AppNavigationUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val authStore
        get() = ApplicationProvider.getApplicationContext<BudgetPulseApp>().container.authStore

    // Text that only one screen has.
    private val loginScreen = "Sign in to take control of your finances"
    private val dashboardScreen = "Your financial overview"
    private val historyScreen = "View and manage your activity"
    private val analyticsScreen = "Understand where your money goes"
    private val insightsScreen = "Exchange information and simple money habits"
    private val settingsScreen = "Make BudgetPulse feel like yours"

    @After
    fun tearDown() = runBlocking { authStore.logout() }

    private fun logInTestUser() = runBlocking {
        authStore.register("UI Tester", "ui${System.nanoTime()}@test.com", "secret1")
    }

    private fun showApp() {
        composeRule.setContent {
            BudgetPulseTheme(darkTheme = true) {
                // 400dp wide = the phone layout (bottom tabs), whatever emulator is used.
                Box(Modifier.width(400.dp).fillMaxHeight()) { AppNavigation() }
            }
        }
    }

    private fun waitForText(text: String) {
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithText(text, substring = true).fetchSemanticsNodes().isNotEmpty()
        }
    }

    /** The tab bar is the last thing on the screen, so we take the last match. */
    private fun openTab(label: String) {
        composeRule.onAllNodesWithText(label).onLast().performClick()
    }

    @Test
    fun loggedOutUser_opensOnTheLoginScreen() {
        runBlocking { authStore.logout() }

        showApp()

        waitForText(loginScreen)
        composeRule.onNodeWithText(loginScreen).assertIsDisplayed()
    }

    @Test
    fun loggedInUser_opensStraightOnTheDashboard() {
        logInTestUser()

        showApp()

        waitForText(dashboardScreen)
        composeRule.onNodeWithText(loginScreen).assertDoesNotExist()
    }

    @Test
    fun bottomTabs_reachEveryScreen() {
        logInTestUser()
        showApp()
        waitForText(dashboardScreen)

        openTab("History")
        waitForText(historyScreen)

        openTab("Analytics")
        waitForText(analyticsScreen)

        openTab("Insights")
        waitForText(insightsScreen)

        openTab("Settings")
        waitForText(settingsScreen)

        openTab("Dashboard")
        waitForText(dashboardScreen)
    }

    @Test
    fun logOut_returnsToLoginAndForgetsTheLogin() {
        logInTestUser()
        showApp()
        waitForText(dashboardScreen)
        openTab("Settings")
        waitForText(settingsScreen)

        composeRule.onNodeWithText("Log out").performScrollTo().performClick()

        waitForText(loginScreen)
        composeRule.onNodeWithText(settingsScreen).assertDoesNotExist()
        composeRule.waitUntil(5_000) { !runBlocking { authStore.authState.first().loggedIn } }
        assertFalse(runBlocking { authStore.authState.first().loggedIn })
    }
}
