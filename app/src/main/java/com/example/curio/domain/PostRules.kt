package com.example.curio.domain

object PostRules {
    const val TITLE_MIN = 3
    const val TITLE_MAX = 120
    const val BODY_MAX = 2000
    const val SOURCE_MAX = 500

    enum class Problem { TITLE_SHORT, TITLE_LONG, BODY_EMPTY, BODY_LONG, SOURCE_NOT_HTTPS, SOURCE_LONG }

    fun checkThread(title: String, body: String, source: String): Problem? = when {
        title.trim().length < TITLE_MIN -> Problem.TITLE_SHORT
        title.trim().length > TITLE_MAX -> Problem.TITLE_LONG
        else -> checkReply(body, source)
    }

    fun checkReply(body: String, source: String): Problem? = when {
        body.isBlank() -> Problem.BODY_EMPTY
        body.trim().length > BODY_MAX -> Problem.BODY_LONG
        source.isNotBlank() && !source.trim().startsWith("https://") -> Problem.SOURCE_NOT_HTTPS
        source.trim().length > SOURCE_MAX -> Problem.SOURCE_LONG
        else -> null
    }
}
