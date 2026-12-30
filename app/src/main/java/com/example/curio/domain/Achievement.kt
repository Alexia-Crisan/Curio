package com.example.curio.domain

enum class AchievementId {
    FIRST_DISCOVERY, FULL_DAY, CURIOUS_MIND, TOPIC_EXPLORER, KNOWLEDGE_COLLECTOR,
    DEEP_LEARNER, HIDDEN_DISCOVERIES, CONSISTENT_CURIOSITY, THEME_EXPLORER,
    FIRST_SHARE, AMBASSADOR, FIRST_THREAD, FIRST_REPLY, CONVERSATIONALIST,
}

enum class AchievementKind { BINARY, INCREMENTAL }
enum class AchievementCategory { LEARNING, SOCIAL }

data class AchievementDef(
    val id: AchievementId,
    val target: Int,
    val kind: AchievementKind,
    val mvp: Boolean,
    val category: AchievementCategory = AchievementCategory.LEARNING,
)

data class AchievementProgress(val def: AchievementDef, val current: Int, val unlockedAt: Long?) {
    val isUnlocked: Boolean get() = unlockedAt != null
    val fraction: Float get() = (current.toFloat() / def.target).coerceIn(0f, 1f)
}

data class Evaluation(
    val progress: List<AchievementProgress>,
    val newlyEarned: List<AchievementDef>,
)

object AchievementConfig {
    const val CURIOUS_MIND_TARGET = 25
    const val TOPIC_EXPLORER_TARGET = 3
    const val KNOWLEDGE_COLLECTOR_TARGET = 10
    const val DEEP_LEARNER_TARGET = 5
    const val HIDDEN_DISCOVERIES_TARGET = 3
    const val CONSISTENT_CURIOSITY_TARGET = 5
    const val THEME_EXPLORER_TARGET = 2
    const val THEME_EXPLORED_AT = 3
    const val AMBASSADOR_TARGET = 5
    const val CONVERSATIONALIST_TARGET = 10

    private val I = AchievementKind.INCREMENTAL
    private val B = AchievementKind.BINARY
    private val L = AchievementCategory.LEARNING
    private val S = AchievementCategory.SOCIAL

    val defs: List<AchievementDef> = listOf(
        AchievementDef(AchievementId.FIRST_DISCOVERY, 1, B, mvp = true, category = L),
        AchievementDef(AchievementId.FULL_DAY, 1, B, mvp = true, category = L),
        AchievementDef(AchievementId.CURIOUS_MIND, CURIOUS_MIND_TARGET, I, mvp = true, category = L),
        AchievementDef(AchievementId.TOPIC_EXPLORER, TOPIC_EXPLORER_TARGET, I, mvp = true, category = L),
        AchievementDef(AchievementId.KNOWLEDGE_COLLECTOR, KNOWLEDGE_COLLECTOR_TARGET, I, mvp = true, category = L),
        AchievementDef(AchievementId.DEEP_LEARNER, DEEP_LEARNER_TARGET, I, mvp = true, category = L),
        AchievementDef(AchievementId.HIDDEN_DISCOVERIES, HIDDEN_DISCOVERIES_TARGET, I, mvp = true, category = L),
        AchievementDef(AchievementId.CONSISTENT_CURIOSITY, CONSISTENT_CURIOSITY_TARGET, I, mvp = false, category = L),
        AchievementDef(AchievementId.THEME_EXPLORER, THEME_EXPLORER_TARGET, I, mvp = false, category = L),
        AchievementDef(AchievementId.FIRST_SHARE, 1, B, mvp = true, category = S),
        AchievementDef(AchievementId.AMBASSADOR, AMBASSADOR_TARGET, I, mvp = true, category = S),
        AchievementDef(AchievementId.FIRST_THREAD, 1, B, mvp = true, category = S),
        AchievementDef(AchievementId.FIRST_REPLY, 1, B, mvp = true, category = S),
        AchievementDef(AchievementId.CONVERSATIONALIST, CONVERSATIONALIST_TARGET, I, mvp = true, category = S),
    )
}
