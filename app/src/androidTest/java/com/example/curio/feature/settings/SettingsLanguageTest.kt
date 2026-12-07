package com.example.curio.feature.settings

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.curio.MainActivity
import com.example.curio.ui.AppLanguage
import com.example.curio.ui.apply
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SettingsLanguageTest {
    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    @After
    fun tearDown() {
        apply(AppLanguage.RO)
    }

    @Test
    fun switchLanguageChangesTitle() {
        rule.onNodeWithText("Setări").performClick()
        rule.waitForIdle()

        rule.onNodeWithText("English").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("Settings").assertExists()

        rule.onNodeWithText("Română").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("Setări").assertExists()
    }
}
