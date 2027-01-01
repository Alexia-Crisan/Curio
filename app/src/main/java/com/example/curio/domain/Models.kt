package com.example.curio.domain

enum class ContentType { VIDEO, IMAGE, FACT, ARTICLE, QUIZ, SOURCE, KNOWLEDGE }

typealias DiscoveryType = ContentType

enum class DailyMode { GUIDED, CHOOSE, SURPRISE }

data class Source(
    val name: String,
    val url: String,
    val license: String,
    val attribution: String = "",
)

data class Quiz(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

data class QuizText(
    val question: String,
    val options: List<String>,
    val explanation: String,
)

data class DiscoveryEn(
    val title: String? = null,
    val body: String? = null,
    val mediaAlt: String? = null,
    val quiz: QuizText? = null,
)

data class Discovery(
    val id: String,
    val themeId: String,
    val subcategoryId: String,
    val type: ContentType,
    val title: String,
    val body: String? = null,
    val mediaUrl: String? = null,
    val quiz: Quiz? = null,
    val source: Source,
    val accentColor: Long = 0xFF3B82F6,
    val mediaAlt: String? = null,
    val bonus: Boolean = false,
    val mediaSource: Source? = null,
    val en: DiscoveryEn? = null,
) {
    val topicId: String get() = subcategoryId
}

data class Topic(
    val id: String,
    val themeId: String,
    val title: String,
    val titleEn: String? = null,
)

data class Theme(
    val id: String,
    val title: String,
    val topics: List<Topic>,
    val available: Boolean = true,
    val titleEn: String? = null,
)
