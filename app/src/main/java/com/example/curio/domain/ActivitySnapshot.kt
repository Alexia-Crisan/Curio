package com.example.curio.domain

import java.time.LocalDate

data class ActivitySnapshot(
    val completedIds: Set<String>,
    val completedFeedDays: Set<LocalDate>,
    val savedIds: Set<String>,
    val deepReadIds: Set<String>,
    val bonusCompletedIds: Set<String>,
    val completedDays: Set<LocalDate>,
    val firstCompletedAt: Map<String, Long>,
    val shares: Int = 0,
    val distinctShares: Int = 0,
    val forum: ForumStats? = null,
)

object ActivitySnapshotBuilder {
    const val DEEP_READ_MS = 8_000L

    fun build(
        events: List<ViewEvent>,
        savedIds: Set<String>,
        choices: List<DayChoice>,
        c: ContentIndex,
        shareEvents: List<ShareEvent> = emptyList(),
    ): ActivitySnapshot {
        val known = events.filter { c.contains(it.discoveryId) }
        val completedRows = known.filter { it.completed }
        val completedByCard = completedRows.groupBy { it.discoveryId }

        val firstCompletedDay = completedByCard.mapValues { (_, rows) -> rows.minOf { it.date.toEpochDay() } }

        val deepReads = known.groupBy { it.discoveryId }
            .filter { (id, rows) ->
                c.discovery(id)?.type == ContentType.KNOWLEDGE &&
                    rows.sumOf { it.detailDwellMs } >= DEEP_READ_MS
            }.keys

        val bonus = completedRows
            .filter { (it.source == ViewSource.BONUS || it.source == ViewSource.REVIEW) && it.date.toEpochDay() == firstCompletedDay[it.discoveryId] }
            .map { it.discoveryId }.toSet()

        val validShares = shareEvents.filter { c.contains(it.discoveryId) }
        return ActivitySnapshot(
            completedIds = completedByCard.keys,
            completedFeedDays = completedRows.filter { it.source == ViewSource.FEED }.map { it.date }.toSet(),
            savedIds = savedIds.filter { c.contains(it) }.toSet(),
            deepReadIds = deepReads,
            bonusCompletedIds = bonus,
            completedDays = choices
                .filter { ProgressCalculator.dayProgress(it, known, c.membership).isComplete }
                .map { it.date }.toSet(),
            firstCompletedAt = completedByCard.mapValues { (_, rows) -> rows.minOf { it.firstViewedAt } },
            shares = validShares.size,
            distinctShares = validShares.map { it.discoveryId }.toSet().size,
        )
    }
}
