package com.example.curio.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import com.example.curio.domain.Discovery
import com.example.curio.domain.Quiz
import com.example.curio.domain.Theme
import com.example.curio.domain.Topic

val LocalContentLanguage = staticCompositionLocalOf { AppLanguage.RO }

fun Discovery.titleFor(lang: AppLanguage): String =
    if (lang == AppLanguage.EN) en?.title?.takeIf { it.isNotBlank() } ?: title else title

fun Discovery.bodyFor(lang: AppLanguage): String? =
    if (lang == AppLanguage.EN) en?.body?.takeIf { it.isNotBlank() } ?: body else body

fun Discovery.mediaAltFor(lang: AppLanguage): String? =
    if (lang == AppLanguage.EN) en?.mediaAlt?.takeIf { it.isNotBlank() } ?: mediaAlt else mediaAlt

fun Discovery.quizFor(lang: AppLanguage): Quiz? {
    val baseQuiz = quiz ?: return null
    if (lang == AppLanguage.EN && en?.quiz != null) {
        return Quiz(
            question = en.quiz.question,
            options = en.quiz.options,
            correctIndex = baseQuiz.correctIndex,
            explanation = en.quiz.explanation,
        )
    }
    return baseQuiz
}

fun Topic.titleFor(lang: AppLanguage): String =
    if (lang == AppLanguage.EN) titleEn?.takeIf { it.isNotBlank() } ?: title else title

fun Theme.titleFor(lang: AppLanguage): String =
    if (lang == AppLanguage.EN) titleEn?.takeIf { it.isNotBlank() } ?: title else title

@Composable
fun Discovery.displayTitle(): String = titleFor(LocalContentLanguage.current)

@Composable
fun Discovery.displayBody(): String? = bodyFor(LocalContentLanguage.current)

@Composable
fun Discovery.displayMediaAlt(): String? = mediaAltFor(LocalContentLanguage.current)

@Composable
fun Discovery.displayQuiz(): Quiz? = quizFor(LocalContentLanguage.current)

@Composable
fun Topic.displayTitle(): String = titleFor(LocalContentLanguage.current)

@Composable
fun Theme.displayTitle(): String = titleFor(LocalContentLanguage.current)
