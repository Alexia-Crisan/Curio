package com.example.curio.feature.detail

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.curio.domain.ContentType
import com.example.curio.domain.Discovery
import com.example.curio.domain.Quiz
import com.example.curio.domain.Source
import com.example.curio.ui.theme.CurioTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DetailContentTest {
    @get:Rule
    val rule = createComposeRule()

    private fun card(type: ContentType, body: String? = "Body text", quiz: Quiz? = null) = Discovery(
        id = "d1",
        themeId = "space",
        subcategoryId = "mars",
        type = type,
        title = "Card title",
        body = body,
        quiz = quiz,
        source = Source("NASA", "https://nasa.gov", "Public domain"),
    )

    private fun show(d: Discovery) = rule.setContent {
        CurioTheme {
            DetailContent(
                d = d,
                isSaved = false,
                note = null,
                onToggleSave = {},
                onQuizAnswered = { _, _ -> },
                onSaveNote = {},
            )
        }
    }

    @Test
    fun quizOptionsAreVisible() {
        show(card(ContentType.QUIZ, body = null, quiz = Quiz("Which one?", listOf("First", "Second"), 0, "Because.")))
        listOf("Which one?", "First", "Second").forEach {
            rule.onNodeWithText(it).performScrollTo().assertIsDisplayed()
        }
    }

    @Test
    fun knowledgeShowsTitleAndBodyOnce() {
        show(card(ContentType.KNOWLEDGE))
        rule.onAllNodesWithText("Card title").assertCountEquals(1)
        rule.onAllNodesWithText("Body text").assertCountEquals(1)
    }

    @Test
    fun imageCardShowsItsTitleOnce() {
        show(card(ContentType.IMAGE))
        rule.onAllNodesWithText("Card title").assertCountEquals(1)
        rule.onNodeWithText("Card title").performScrollTo().assertIsDisplayed()
    }
}
