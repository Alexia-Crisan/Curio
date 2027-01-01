package com.example.curio.ui

import com.example.curio.domain.ContentType
import com.example.curio.domain.Discovery
import com.example.curio.domain.DiscoveryEn
import com.example.curio.domain.Quiz
import com.example.curio.domain.QuizText
import com.example.curio.domain.Source
import com.example.curio.domain.Theme
import com.example.curio.domain.Topic
import org.junit.Assert.assertEquals
import org.junit.Test

class ContentTextTest {
    private val source = Source("NASA", "https://nasa.gov", "Public domain")

    @Test
    fun testThemeTitleForLang() {
        val theme = Theme(id = "space", title = "Spatiu", topics = emptyList(), titleEn = "Space")
        assertEquals("Spatiu", theme.titleFor(AppLanguage.RO))
        assertEquals("Space", theme.titleFor(AppLanguage.EN))

        val themeFallback = Theme(id = "space", title = "Spatiu", topics = emptyList(), titleEn = null)
        assertEquals("Spatiu", themeFallback.titleFor(AppLanguage.EN))
    }

    @Test
    fun testTopicTitleForLang() {
        val topic = Topic(id = "a", themeId = "space", title = "Planete", titleEn = "Planets")
        assertEquals("Planete", topic.titleFor(AppLanguage.RO))
        assertEquals("Planets", topic.titleFor(AppLanguage.EN))

        val topicFallback = Topic(id = "a", themeId = "space", title = "Planete", titleEn = "   ")
        assertEquals("Planete", topicFallback.titleFor(AppLanguage.EN))
    }

    @Test
    fun testDiscoveryTextForLangAndFallback() {
        val discovery = Discovery(
            id = "d1",
            themeId = "space",
            subcategoryId = "a",
            type = ContentType.FACT,
            title = "Titlu RO",
            body = "Body RO",
            mediaAlt = "Alt RO",
            quiz = Quiz("Q RO", listOf("A", "B"), 1, "Exp RO"),
            source = source,
            en = DiscoveryEn(
                title = "Title EN",
                body = "Body EN",
                mediaAlt = "Alt EN",
                quiz = QuizText("Q EN", listOf("Opt1", "Opt2"), "Exp EN")
            )
        )

        // RO
        assertEquals("Titlu RO", discovery.titleFor(AppLanguage.RO))
        assertEquals("Body RO", discovery.bodyFor(AppLanguage.RO))
        assertEquals("Alt RO", discovery.mediaAltFor(AppLanguage.RO))
        assertEquals("Q RO", discovery.quizFor(AppLanguage.RO)?.question)
        assertEquals(1, discovery.quizFor(AppLanguage.RO)?.correctIndex)

        // EN
        assertEquals("Title EN", discovery.titleFor(AppLanguage.EN))
        assertEquals("Body EN", discovery.bodyFor(AppLanguage.EN))
        assertEquals("Alt EN", discovery.mediaAltFor(AppLanguage.EN))
        val enQuiz = discovery.quizFor(AppLanguage.EN)
        assertEquals("Q EN", enQuiz?.question)
        assertEquals(listOf("Opt1", "Opt2"), enQuiz?.options)
        assertEquals("Exp EN", enQuiz?.explanation)
        assertEquals(1, enQuiz?.correctIndex) // correctIndex kept from Romanian quiz

        // Fallback when EN fields are missing/blank
        val discoveryFallback = Discovery(
            id = "d2",
            themeId = "space",
            subcategoryId = "a",
            type = ContentType.FACT,
            title = "Titlu RO",
            body = "Body RO",
            mediaAlt = "Alt RO",
            quiz = Quiz("Q RO", listOf("A", "B"), 0, "Exp RO"),
            source = source,
            en = DiscoveryEn(
                title = "   ",
                body = null,
                mediaAlt = "",
                quiz = null,
            )
        )
        assertEquals("Titlu RO", discoveryFallback.titleFor(AppLanguage.EN))
        assertEquals("Body RO", discoveryFallback.bodyFor(AppLanguage.EN))
        assertEquals("Alt RO", discoveryFallback.mediaAltFor(AppLanguage.EN))
        assertEquals("Q RO", discoveryFallback.quizFor(AppLanguage.EN)?.question)
        assertEquals(0, discoveryFallback.quizFor(AppLanguage.EN)?.correctIndex)
    }
}
