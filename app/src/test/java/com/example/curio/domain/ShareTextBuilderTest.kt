package com.example.curio.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class ShareTextBuilderTest {

    @Test
    fun extractsFirstTwoSentencesCorrectly() {
        val text = "First sentence. Second sentence. Third sentence."
        val result = ShareTextBuilder.extractFirstTwoSentences(text)
        assertEquals("First sentence. Second sentence.", result)
    }

    @Test
    fun handlesNullAndEmptyBody() {
        assertEquals("", ShareTextBuilder.extractFirstTwoSentences(null))
        assertEquals("", ShareTextBuilder.extractFirstTwoSentences("   "))
    }

    @Test
    fun formatsShareTextWithTitleSentencesUrlAndTagline() {
        val title = "Curio Title"
        val body = "Sentence one. Sentence two. Sentence three."
        val url = "https://example.com"
        val tagline = "descoperit în Curio"

        val formatted = ShareTextBuilder.buildShareText(title, body, url, tagline)
        val expected = "Curio Title\n\nSentence one. Sentence two.\n\nhttps://example.com\n\ndescoperit în Curio"

        assertEquals(expected, formatted)
    }
}
