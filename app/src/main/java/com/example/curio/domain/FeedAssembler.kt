package com.example.curio.domain

enum class FeedItemKind { REGULAR, BONUS, REVIEW }

data class FeedItem(
    val discovery: Discovery,
    val kind: FeedItemKind,
    val isRevisit: Boolean = false,
    val reviewReason: ReviewReason? = null,
    val pickReason: PickReason? = null,
) {
    val source: ViewSource get() = when (kind) {
        FeedItemKind.BONUS -> ViewSource.BONUS
        else -> ViewSource.FEED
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
        pickReason: PickReason? = null,
    ): List<FeedItem> {
        val regular = FreshFirst.order(FeedComposer.feedFor(topicId, discoveries), completedBefore)
        val regularIds = regular.map { it.id }.toSet()

        val reviewItem = if (reviewPick != null) {
            discoveries.firstOrNull { it.id == reviewPick.discoveryId && it.id !in regularIds }?.let {
                FeedItem(it, FeedItemKind.REVIEW, reviewReason = reviewPick.reason)
            }
        } else {
            null
        }

        val extra = bonus.distinctBy { it.id }.filter { it.id !in regularIds && it.id != reviewItem?.discovery?.id }

        return regular.mapIndexed { index, disc ->
            FeedItem(disc, FeedItemKind.REGULAR, pickReason = if (index == 0) pickReason else null)
        } + listOfNotNull(reviewItem) +
            extra.map { FeedItem(it, FeedItemKind.BONUS, isRevisit = it.id in revisitIds) }
    }
}
