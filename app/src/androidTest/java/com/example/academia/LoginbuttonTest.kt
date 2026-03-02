package com.example.academia.view

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SimpleLoginClickTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<SplashActivity>()

    @Test
    fun clickLoginButton_onlyClick_noNavigationCheck() {
        // Wait until login button appears
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule
                .onAllNodesWithTag("LoginButton")
                .fetchSemanticsNodes().isNotEmpty()
        }

        // Assert it's visible
        composeRule.onNodeWithTag("LoginButton")
            .assertIsDisplayed()
            .assertHasClickAction()

        // Just click it
        composeRule.onNodeWithTag("LoginButton")
            .performClick()
    }
}