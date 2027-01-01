package com.example.curio.domain

import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test

class SpaceTextQualityTest {
    private val contentDir: File = listOf(
        File("src/main/assets/content"),
        File("app/src/main/assets/content"),
    ).first { it.isDirectory }

    private val cards: List<Discovery> by lazy {
        val file = File(contentDir, "space.json")
        ContentLoader.load(listOf(ContentFile(file.name, file.readText(Charsets.UTF_8)))).index.discoveries
    }

    @Test
    fun noTwoCardsShareTheSameText() {
        val repeated = cards.filter { it.body != null }.groupBy { it.body }.filterValues { it.size > 1 }
            .map { (body, same) -> same.joinToString(", ") { it.id } + " | " + body }
        assertTrue("Filler text used on several cards:\n" + repeated.joinToString("\n"), repeated.isEmpty())
    }

    @Test
    fun everyHiddenDetailSaysSomething() {
        val short = cards.filter { it.type == ContentType.KNOWLEDGE && it.body.orEmpty().length < 120 }.map { it.id }
        assertTrue("KNOWLEDGE cards need a real hidden detail (120+ characters): $short", short.isEmpty())
    }
}
