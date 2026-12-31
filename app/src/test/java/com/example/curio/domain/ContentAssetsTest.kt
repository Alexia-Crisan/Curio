package com.example.curio.domain

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ContentAssetsTest {
    private val contentDir: File = listOf(
        File("src/main/assets/content"),
        File("app/src/main/assets/content"),
    ).first { it.isDirectory }

    private val jsonFiles: List<File> =
        contentDir.listFiles { f -> f.isFile && f.extension == "json" }.orEmpty().sortedBy { it.name }

    private fun contentFile(f: File) = ContentFile(f.name, f.readText(Charsets.UTF_8))

    private val result: ContentLoadResult by lazy { ContentLoader.load(jsonFiles.map(::contentFile)) }

    @Test
    fun everyThemeThatIsNotADraftLoadsWithoutIssues() {
        val blocking = result.issues.filter { it.themeId == null || it.themeId !in result.draftThemeIds }
        assertTrue("Content problems:\n" + blocking.joinToString("\n"), blocking.isEmpty())
    }

    @Test
    fun everyMediaFileThatIsReferencedExists() {
        val missing = result.index.discoveries.mapNotNull { d ->
            val url = d.mediaUrl ?: return@mapNotNull null
            val relative = url.removePrefix(ContentLoader.IMAGE_ROOT).removePrefix(ContentLoader.VIDEO_ROOT)
            if (File(contentDir, "media/$relative").isFile) null else "${d.id} -> media/$relative"
        }
        assertTrue("Missing media files:\n" + missing.joinToString("\n"), missing.isEmpty())
    }

    @Test
    fun everyMediaFileIsUsedByACard() {
        val used = result.index.discoveries.mapNotNull { it.mediaUrl }
            .map { it.removePrefix(ContentLoader.IMAGE_ROOT).removePrefix(ContentLoader.VIDEO_ROOT) }
            .toSet()
        val mediaDir = File(contentDir, "media")
        val unused = mediaDir.walkTopDown().filter { it.isFile }
            .map { it.relativeTo(mediaDir).invariantSeparatorsPath }
            .filter { it !in used }
            .toList()
        assertTrue("Media files no card uses:\n" + unused.joinToString("\n"), unused.isEmpty())
    }

    @Test
    fun eachThemeFileIsNamedAfterItsThemeId() {
        val wrong = jsonFiles.mapNotNull { f ->
            val themes = ContentLoader.load(listOf(contentFile(f))).index.themes
            val id = themes.singleOrNull()?.id
            if (id == f.nameWithoutExtension) null else "${f.name} defines ${id ?: "no readable theme"}"
        }
        assertTrue("File names must match the theme id:\n" + wrong.joinToString("\n"), wrong.isEmpty())
    }

    @Test
    fun everyAvailableThemeHasOnlyCompleteTopics() {
        result.index.themes.filter { it.available }.forEach { theme ->
            theme.topics.forEach { topic ->
                assertEquals("${topic.id} must have $DAILY_FEED_SIZE discoveries", DAILY_FEED_SIZE, result.index.discoveriesOf(topic.id).size)
            }
        }
    }

    @Test
    fun atLeastOneThemeIsAvailable() {
        assertTrue(result.index.themes.any { it.available })
    }

    @Test
    fun spaceDailyMixAndMediaRules() {
        val spaceTheme = result.index.themes.firstOrNull { it.id == "space" } ?: return
        var totalMediaSize = 0L
        spaceTheme.topics.forEach { topic ->
            val daily = result.index.discoveriesOf(topic.id)
            assertEquals(2, daily.count { it.type == ContentType.FACT })
            assertEquals(1, daily.count { it.type == ContentType.IMAGE })
            assertEquals(1, daily.count { it.type == ContentType.VIDEO })
            assertEquals(1, daily.count { it.type == ContentType.QUIZ })
            assertEquals(1, daily.count { it.type == ContentType.KNOWLEDGE })

            daily.forEach { d ->
                if (d.type == ContentType.IMAGE || d.type == ContentType.VIDEO) {
                    assertTrue(d.mediaAlt != null && d.mediaAlt.isNotBlank())
                    assertTrue(d.mediaSource != null)
                    val url = d.mediaUrl ?: return@forEach
                    val rel = url.removePrefix(ContentLoader.IMAGE_ROOT).removePrefix(ContentLoader.VIDEO_ROOT)
                    val file = File(contentDir, "media/$rel")
                    assertTrue(file.isFile)
                    val size = file.length()
                    totalMediaSize += size
                    if (d.type == ContentType.IMAGE) {
                        assertTrue(size <= 300 * 1024)
                    } else {
                        assertTrue(size <= 4 * 1024 * 1024)
                    }
                }
            }
        }
        assertTrue(totalMediaSize <= 40L * 1024 * 1024)
    }
}
