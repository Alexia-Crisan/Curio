package com.example.curio.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ContentLoaderEnTest {

    private fun source() = """{"name":"NASA","url":"https://science.nasa.gov","license":"Public domain"}"""

    private fun validThemeEn(id: String = "space") =
        """{
          "theme": {
            "id": "$id",
            "name": "Spatiu",
            "en": { "name": "Space" }
          },
          "subcategories": [
            {
              "id": "a",
              "name": "Planete",
              "en": { "name": "Planets" }
            }
          ],
          "discoveries": [
            {"id":"space.a.1","subcategoryId":"a","type":"FACT","title":"T1","body":"B1","source":${source()}},
            {"id":"space.a.2","subcategoryId":"a","type":"FACT","title":"T2","body":"B2","source":${source()}},
            {"id":"space.a.3","subcategoryId":"a","type":"FACT","title":"T3","body":"B3","source":${source()}},
            {"id":"space.a.4","subcategoryId":"a","type":"FACT","title":"T4","body":"B4","source":${source()}},
            {"id":"space.a.5","subcategoryId":"a","type":"KNOWLEDGE","title":"T5","body":"B5","source":${source()}},
            {"id":"space.a.6","subcategoryId":"a","type":"KNOWLEDGE","title":"T6","body":"B6","source":${source()},"en":{"title":"T6 En","body":"B6 En","mediaAlt":"Alt En"}}
          ]
        }"""

    @Test
    fun enReadCorrectly() {
        val result = ContentLoader.load(listOf(ContentFile("space.json", validThemeEn())))
        assertTrue(result.issues.toString(), result.issues.isEmpty())
        val theme = result.index.themes.single()
        assertEquals("Space", theme.titleEn)
        assertEquals("Planets", theme.topics.single().titleEn)
        val d = result.index.discovery("space.a.6")
        assertNotNull(d)
        assertNotNull(d?.en)
        assertEquals("T6 En", d?.en?.title)
        assertEquals("B6 En", d?.en?.body)
        assertEquals("Alt En", d?.en?.mediaAlt)
    }

    @Test
    fun mismatchedQuizDroppedWithWarning() {
        val content = """{
          "theme": { "id": "space", "name": "Spatiu" },
          "subcategories": [ { "id": "a", "name": "Planete" } ],
          "discoveries": [
            {"id":"space.a.1","subcategoryId":"a","type":"FACT","title":"T1","body":"B1","source":${source()}},
            {"id":"space.a.2","subcategoryId":"a","type":"FACT","title":"T2","body":"B2","source":${source()}},
            {"id":"space.a.3","subcategoryId":"a","type":"FACT","title":"T3","body":"B3","source":${source()}},
            {"id":"space.a.4","subcategoryId":"a","type":"FACT","title":"T4","body":"B4","source":${source()}},
            {"id":"space.a.5","subcategoryId":"a","type":"KNOWLEDGE","title":"T5","body":"B5","source":${source()}},
            {"id":"space.a.6","subcategoryId":"a","type":"QUIZ","title":"Q","quiz":{"question":"Q?","options":["A","B","C"],"correctIndex":0,"explanation":"E"},"source":${source()},"en":{"quiz":{"question":"Q EN?","options":["X","Y"],"explanation":"E EN"}}}
          ]
        }"""
        val result = ContentLoader.load(listOf(ContentFile("space.json", content)))
        println("DISCOVERIES: ${result.index.discoveries.map { it.id }}")
        println("ISSUES: ${result.issues}")
        val d = result.index.discovery("space.a.6")
        assertNotNull(d)
        assertNotNull(d?.en)
        assertNull(d?.en?.quiz)
        assertTrue(result.issues.any { !it.fatal && it.message.contains("options count") })
    }

    @Test
    fun fileWithoutEnUnchanged() {
        val content = """{
          "theme": { "id": "space", "name": "Spatiu" },
          "subcategories": [ { "id": "a", "name": "Planete" } ],
          "discoveries": [
            {"id":"space.a.1","subcategoryId":"a","type":"FACT","title":"T1","body":"B1","source":${source()}},
            {"id":"space.a.2","subcategoryId":"a","type":"FACT","title":"T2","body":"B2","source":${source()}},
            {"id":"space.a.3","subcategoryId":"a","type":"FACT","title":"T3","body":"B3","source":${source()}},
            {"id":"space.a.4","subcategoryId":"a","type":"FACT","title":"T4","body":"B4","source":${source()}},
            {"id":"space.a.5","subcategoryId":"a","type":"KNOWLEDGE","title":"T5","body":"B5","source":${source()}},
            {"id":"space.a.6","subcategoryId":"a","type":"KNOWLEDGE","title":"T6","body":"B6","source":${source()}}
          ]
        }"""
        val result = ContentLoader.load(listOf(ContentFile("space.json", content)))
        assertTrue(result.issues.toString(), result.issues.isEmpty())
        val theme = result.index.themes.single()
        assertNull(theme.titleEn)
        assertNull(theme.topics.single().titleEn)
        val d = result.index.discovery("space.a.6")
        assertNotNull(d)
        assertNull(d?.en)
    }
}
