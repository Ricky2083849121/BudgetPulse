package com.example.budgetpulse

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.budgetpulse.ui.screens.LoginScreen
import com.example.budgetpulse.ui.screens.SignUpScreen
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Simple Compose UI tests for the login and registration screens.
 * No real user accounts or saved transactions are changed by these tests.
 */
@RunWith(AndroidJUnit4::class)
class AuthScreenUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun loginScreen_canOpenSignUpScreen() {
        composeRule.setContent {
            var showSignUp by remember { mutableStateOf(false) }
            if (showSignUp) {
                SignUpScreen(
                    onCreateAccount = { _, _, _ -> },
                    onBackToLogin = { showSignUp = false }
                )
            } else {
                LoginScreen(
                    onLogin = { _, _ -> },
                    onSignUp = { showSignUp = true }
                )
            }
        }

        composeRule.onNodeWithText("Sign in to take control of your finances")
            .assertIsDisplayed()
        composeRule.onNodeWithText("Create account").performScrollTo().performClick()
        composeRule.onNodeWithText("Start your journey to better money habits")
            .assertIsDisplayed()
    }

    @Test
    fun signUpScreen_canReturnToLoginScreen() {
        composeRule.setContent {
            var showSignUp by remember { mutableStateOf(true) }
            if (showSignUp) {
                SignUpScreen(
                    onCreateAccount = { _, _, _ -> },
                    onBackToLogin = { showSignUp = false }
                )
            } else {
                LoginScreen(
                    onLogin = { _, _ -> },
                    onSignUp = { showSignUp = true }
                )
            }
        }

        composeRule.onNodeWithText("Start your journey to better money habits")
            .assertIsDisplayed()
        // There are two "Login" controls: the tab and the bottom link.
        composeRule.onAllNodesWithText("Login")[0].performClick()
        composeRule.onNodeWithText("Sign in to take control of your finances")
            .assertIsDisplayed()
    }

    @Test
    fun loginButton_onlyWorksAfterEnteringEmailAndPassword() {
        var submittedEmail = ""
        var submittedPassword = ""
        composeRule.setContent {
            LoginScreen(
                onLogin = { email, password ->
                    submittedEmail = email
                    submittedPassword = password
                },
                onSignUp = {}
            )
        }

        // The first "Login" is the tab; the second is the main button.
        composeRule.onAllNodesWithText("Login")[1].assertIsNotEnabled()
        composeRule.onAllNodes(hasSetTextAction())[0]
            .performTextInput("student@example.com")
        composeRule.onAllNodes(hasSetTextAction())[1]
            .performTextInput("Pass1234")
        composeRule.onAllNodesWithText("Login")[1]
            .assertIsEnabled()
            .performScrollTo()
            .performClick()

        composeRule.runOnIdle {
            assertEquals("student@example.com", submittedEmail)
            assertEquals("Pass1234", submittedPassword)
        }
    }

    @Test
    fun signUpButton_isDisabledWhenPasswordsDoNotMatch() {
        composeRule.setContent {
            SignUpScreen(
                onCreateAccount = { _, _, _ -> },
                onBackToLogin = {}
            )
        }

        val fields = composeRule.onAllNodes(hasSetTextAction())
        fields[0].performTextInput("Test User")
        fields[1].performTextInput("test@example.com")
        fields[2].performTextInput("Pass1234")
        fields[3].performTextInput("Another1234")

        // The screen scrolls, and on a small emulator the message sits below the fold.
        composeRule.onNodeWithText("Passwords don't match")
            .performScrollTo()
            .assertIsDisplayed()
        // The first "Sign Up" is the tab; the second is the main button.
        composeRule.onAllNodesWithText("Sign Up")[1].assertIsNotEnabled()
    }
}
