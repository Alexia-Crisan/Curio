package com.example.curio.data.user

import androidx.room.withTransaction
import com.example.curio.domain.ContentIndex
import com.example.curio.domain.DailyMode
import com.example.curio.domain.DayChoice
import com.example.curio.domain.DayPlan
import com.example.curio.domain.FeedRecommender
import com.example.curio.domain.TopicConfig
import com.example.curio.domain.TopicSelector
import java.time.Clock
import java.time.LocalDate

class DayPlanRepository(
    private val db: CurioDatabase,
    private val contentIndex: ContentIndex,
    private val clock: Clock,
) {
    private val choices = db.dayChoiceDao()
    private val views = db.viewEventDao()

    private fun DayChoiceEntity.named(): DayChoice =
        toDomain(contentIndex.topics.firstOrNull { it.id == topicId }?.title.orEmpty())

    suspend fun peek(date: LocalDate): DayChoice? = choices.find(date.toString())?.named()

    suspend fun ensureToday(themeId: String, topicIds: List<String>, mode: DailyMode): DayPlan = db.withTransaction {
        val today = LocalDate.now(clock)
        val key = today.toString()
        val existing = choices.find(key)?.named()
        val locked = views.completedFeedCount(key) > 0

        if (existing != null) {
            val unchanged = existing.themeId == themeId && existing.mode == mode
            if (unchanged || locked) {
                return@withTransaction DayPlan.Ready(existing, settingsLocked = locked && !unchanged)
            }
        }

        when (mode) {
            DailyMode.GUIDED -> {
                val themeTopics = contentIndex.topicsOf(themeId)
                val topics = topicIds.mapNotNull { id -> themeTopics.firstOrNull { it.id == id } }
                val choice = if (topics.isNotEmpty()) {
                    val topicCards = topics.associate { topic -> topic.id to contentIndex.discoveriesOf(topic.id).map { it.id } }
                    val pick = FeedRecommender.pickTopic(today, topics, topicCards, SignalsRepository(db).signals())
                    DayChoice(today, themeId, pick.topicId, mode, pick.reason)
                } else {
                    TopicSelector.guided(today, topicIds)?.let { DayChoice(today, themeId, it, mode, null) }
                }
                if (choice == null || choice.topicId.isBlank()) {
                    choices.delete(key)
                    return@withTransaction DayPlan.NoContent
                }
                choices.upsert(choice.toEntity())
                return@withTransaction DayPlan.Ready(choice)
            }
            DailyMode.SURPRISE -> {
                val avoid = if (TopicConfig.SURPRISE_AVOIDS_YESTERDAY) {
                    choices.find(today.minusDays(1).toString())?.named()?.topicId
                } else {
                    null
                }
                val topic = TopicSelector.surprise(today, themeId, topicIds, avoidTopicId = avoid)
                if (topic != null) {
                    val choice = DayChoice(today, themeId, topic, mode, null)
                    choices.upsert(choice.toEntity())
                    return@withTransaction DayPlan.Ready(choice)
                } else {
                    choices.delete(key)
                    return@withTransaction DayPlan.NoContent
                }
            }
            DailyMode.CHOOSE -> {
                if (topicIds.isNotEmpty()) {
                    choices.delete(key)
                    return@withTransaction DayPlan.NeedsChoice(today)
                } else {
                    choices.delete(key)
                    return@withTransaction DayPlan.NoContent
                }
            }
        }
    }

    suspend fun chooseTopic(themeId: String, topicIds: List<String>, topicId: String): DayPlan = db.withTransaction {
        require(topicId in topicIds) { "$topicId is not a topic of $themeId" }
        val today = LocalDate.now(clock)
        val key = today.toString()

        if (views.completedFeedCount(key) > 0) {
            choices.find(key)?.named()?.let { return@withTransaction DayPlan.Ready(it, settingsLocked = true) }
        }
        val choice = DayChoice(today, themeId, topicId, DailyMode.CHOOSE, null)
        choices.upsert(choice.toEntity())
        DayPlan.Ready(choice)
    }
}
