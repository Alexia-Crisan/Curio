package com.example.curio.domain

object ShareTextBuilder {
    fun buildShareText(
        title: String,
        body: String?,
        sourceUrl: String,
        tagline: String,
    ): String {
        val sentences = extractFirstTwoSentences(body)
        return buildString {
            append(title)
            if (sentences.isNotBlank()) {
                append("\n\n")
                append(sentences)
            }
            if (sourceUrl.isNotBlank()) {
                append("\n\n")
                append(sourceUrl)
            }
            if (tagline.isNotBlank()) {
                append("\n\n")
                append(tagline)
            }
        }
    }

    fun extractFirstTwoSentences(text: String?): String {
        if (text.isNullOrBlank()) return ""
        val trimmed = text.trim()
        val regex = Regex("""(?<=[.!?])\s+|\n+""")
        val parts = trimmed.split(regex).map { it.trim() }.filter { it.isNotEmpty() }
        val selected = parts.take(2)
        return selected.joinToString(" ")
    }
}
