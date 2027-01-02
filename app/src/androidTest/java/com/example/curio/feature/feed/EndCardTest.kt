package com.example.curio.feature.feed

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.curio.R
import com.example.curio.domain.EndCardTeaser
import com.example.curio.domain.GrowthStage
import com.example.curio.ui.theme.CurioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class EndCardTest {
    @get:Rule
    val rule = createComposeRule()

    private val ctx = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun saysTheDayIsOverAndOpensProgress() {
        var opened = 0
        val teaser = EndCardTeaser(leavesToday = 6, stageChangedToday = false, stageNow = GrowthStage.SPROUT, next = null)
        rule.setContent {
            CurioTheme { EndCard(teaser = teaser, topicTitleOf = { it }, onOpenProgress = { opened++ }) }
        }
        rule.onNodeWithText(ctx.getString(R.string.end_card_title)).assertIsDisplayed()
        rule.onNodeWithText(ctx.resources.getQuantityString(R.plurals.teaser_leaves_today, 6, 6)).assertIsDisplayed()
        rule.onNodeWithText(ctx.getString(R.string.day_complete_open_progress)).performClick()
        assertEquals(1, opened)
    }
}
