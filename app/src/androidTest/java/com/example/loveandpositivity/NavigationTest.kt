package com.example.loveandpositivity

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test

class NavigationTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    @Test fun bottomBar_navigatesToSettingsAndHistory() {
        rule.onNodeWithContentDescription("Réglages").performClick()
        rule.onNodeWithText("Données et confidentialité").assertExists()
        rule.onNodeWithContentDescription("Historique").performClick()
        rule.onNodeWithText("Historique et suivi").assertExists()
    }
}
