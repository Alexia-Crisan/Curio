package com.example.curio.ui

import com.example.curio.domain.ContentIndex
import com.example.curio.domain.ContentType
import com.example.curio.domain.Discovery
import com.example.curio.domain.DiscoveryEn
import com.example.curio.domain.Source
import com.example.curio.domain.Theme
import com.example.curio.domain.Topic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ContentNameLookupTest {
    private val topic = Topic(id = "mars", themeId = "space", title = "Marte", titleEn = "Mars")
    private val card = Discovery(
        id = "space.mars.fact.01",
        themeId = "space",
        subcategoryId = "mars",
        type = ContentType.FACT,
        title = "Muntele Olimp",
        source = Source("NASA", "https://nasa.gov", "Public domain"),
        en = DiscoveryEn(title = "Olympus Mons", body = null, mediaAlt = null, quiz = null),
    )
    private val index = ContentIndex(listOf(Theme("space", "Spațiu", listOf(topic))), listOf(card))

    @Test
    fun topicNameFollowsTheLanguage() {
        assertEquals("Mars", index.topicTitleFor("mars", "Marte", AppLanguage.EN))
        assertEquals("Marte", index.topicTitleFor("mars", "Marte", AppLanguage.RO))
    }

    @Test
    fun anUnknownOrMissingTopicIdKeepsTheStoredName() {
        assertEquals("Marte", index.topicTitleFor(null, "Marte", AppLanguage.EN))
        assertEquals("Marte", index.topicTitleFor("gone", "Marte", AppLanguage.EN))
    }

    @Test
    fun leafTitleFollowsTheLanguage() {
        assertEquals("Olympus Mons", index.discoveryTitleFor(card.id, "Muntele Olimp", AppLanguage.EN))
        assertEquals("Muntele Olimp", index.discoveryTitleFor(card.id, "Muntele Olimp", AppLanguage.RO))
    }

    @Test
    fun anUnknownCardKeepsTheFallback() {
        assertEquals("x", index.discoveryTitleFor("gone", "x", AppLanguage.EN))
        assertNull(index.discoveryTitleFor("gone", null, AppLanguage.EN))
    }
}
