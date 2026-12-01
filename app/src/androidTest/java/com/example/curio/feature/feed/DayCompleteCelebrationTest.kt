package com.example.curio.feature.feed

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import com.example.curio.R
import com.example.curio.ui.theme.CurioTheme

class DayCompleteCelebrationTest {
    @get:Rule
    val rule = createComposeRule()

    private val ctx = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun celebrationShowsTopicAndStreakAndTriggersCallbacks() {
        var progressCalled = false
        var dismissCalled = false
        rule.setContent {
            CurioTheme {
                DayCompleteCelebration(
                    topicTitle = "Marte",
                    streak = 3,
                    onOpenProgress = { progressCalled = true },
                    onDismiss = { dismissCalled = true },
                )
            }
        }
        rule.onNodeWithText(ctx.getString(R.string.day_complete_title)).assertIsDisplayed()
        rule.onNodeWithText(ctx.getString(R.string.day_complete_body, "Marte")).assertIsDisplayed()
        rule.onNodeWithText(ctx.resources.getQuantityString(R.plurals.day_streak, 3, 3)).assertIsDisplayed()

        rule.onNodeWithText(ctx.getString(R.string.day_complete_open_progress)).performClick()
        assertTrue(progressCalled)

        rule.setContent {
            CurioTheme {
                DayCompleteCelebration(
                    topicTitle = "Marte",
                    streak = 1,
                    onOpenProgress = {},
                    onDismiss = { dismissCalled = true },
                )
            }
        }
        rule.onNodeWithText(ctx.getString(R.string.day_complete_continue)).performClick()
        assertTrue(dismissCalled)
    }
}
