package com.example.academia.view

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AuthNavigationInstrumentedTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<SplashActivity>()

    @Test
    fun navigateFromLoginToRegistration_fillForm_andClickSignupButton() {

        // Wait for Login screen to appear
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule
                .onAllNodesWithTag("go_to_signup")
                .fetchSemanticsNodes().isNotEmpty()
        }

        // Assert signup link is visible and click it
        composeRule.onNodeWithTag("go_to_signup")
            .assertIsDisplayed()
            .performClick()

        // Wait for Registration screen to load
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule
                .onAllNodesWithTag("reg_username_field")
                .fetchSemanticsNodes().isNotEmpty()
        }

        // Fill username
        composeRule.onNodeWithTag("reg_username_field")
            .assertIsDisplayed()
            .performTextInput("TestUser")

        // Fill email
        composeRule.onNodeWithTag("reg_email_field")
            .assertIsDisplayed()
            .performTextInput("testuser@gmail.com")

        // Fill password
        composeRule.onNodeWithTag("reg_password_field")
            .assertIsDisplayed()
            .performTextInput("Test@123")

        // Fill re-enter password
        composeRule.onNodeWithTag("reg_reenter_field")
            .assertIsDisplayed()
            .performTextInput("Test@123")

        // Click signup button
        composeRule.onNodeWithTag("reg_signup_button")
            .assertIsDisplayed()
            .assertHasClickAction()
            .performClick()
    }
}