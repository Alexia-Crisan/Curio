package com.example.curio.navigation

import kotlinx.serialization.Serializable

sealed interface Route {
    @Serializable
    data object Onboarding : Route

    @Serializable
    data object Feed : Route

    @Serializable
    data object Library : Route

    @Serializable
    data object Progress : Route

    @Serializable
    data object Settings : Route

    @Serializable
    data object Achievements : Route

    @Serializable
    data object Sources : Route

    @Serializable
    data object Login : Route

    @Serializable
    data object Register : Route

    @Serializable
    data object Profile : Route

    @Serializable
    data class ForgotPassword(val email: String = "") : Route

    @Serializable
    data class Tree(val themeId: String? = null) : Route

    @Serializable
    data class Detail(val discoveryId: String) : Route

    @Serializable
    data class FeedDay(val date: String) : Route

    @Serializable
    data object Forum : Route

    @Serializable
    data class Thread(val id: String) : Route

    @Serializable
    data class Compose(val threadId: String? = null, val themeId: String? = null) : Route

    @Serializable
    data object Moderation : Route
}
