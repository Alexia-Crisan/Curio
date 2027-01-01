package com.example.curio.domain

enum class FeedItemKind { REGULAR, BONUS, REVIEW }

data class FeedItem(
    val discovery: Discovery,
    val kind: FeedItemKind,
    val isRevisit: Boolean = false,
    val pickReason: PickReason? = null,
    val reviewReason: ReviewReason? = null,
) {
    val source: ViewSource get() = when (kind) {
        FeedItemKind.BONUS -> ViewSource.BONUS
        FeedItemKind.REVIEW -> ViewSource.REVIEW
        FeedItemKind.REGULAR -> ViewSource.FEED
    }
}

object FeedAssembler {
    fun assemble(
        topicId: String,
        discoveries: List<Discovery>,
        bonus: List<Discovery> = emptyList(),
        revisitIds: Set<String> = emptySet(),
        completedBefore: Set<String> = emptySet(),
        reviewPick: ReviewPick? = null,
        dayReason: PickReason? = null,
        allDiscoveries: Map<String, Discovery> = discoveries.associateBy { it.id },
    ): List<FeedItem> {
        val regular = FreshFirst.order(FeedComposer.feedFor(topicId, discoveries), completedBefore).take(DAILY_FEED_SIZE)
        val regularIds = regular.map { it.id }.toSet()

        val regularItems = regular.mapIndexed { index, disc ->
            FeedItem(disc, FeedItemKind.REGULAR, pickReason = if (index == 0) dayReason else null)
        }
        val reviewItem = reviewPick?.let { pick ->
            val disc = allDiscoveries[pick.discoveryId]?.takeIf { it.id !in regularIds } ?: return@let emptyList()
            listOf(FeedItem(disc, FeedItemKind.REVIEW, reviewReason = pick.reason))
        }.orEmpty()
        val usedIds = regularIds + reviewItem.map { it.discovery.id }
        val extra = bonus.distinctBy { it.id }.filter { it.id !in usedIds }

        return regularItems +
            reviewItem +
            extra.map { FeedItem(it, FeedItemKind.BONUS, isRevisit = it.id in revisitIds) }
    }
}
