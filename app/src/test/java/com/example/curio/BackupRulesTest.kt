package com.example.curio

import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupRulesTest {
    private val main = listOf(File("src/main"), File("app/src/main")).first { it.isDirectory }
    private val domains = listOf("root", "file", "database", "sharedpref", "external")

    @Test
    fun nothingIsCopiedToTheCloud() {
        listOf("backup_rules", "data_extraction_rules").forEach { name ->
            val xml = File(main, "res/xml/$name.xml").readText()
            domains.forEach { domain ->
                assertTrue("$name: $domain", "<exclude domain=\"$domain\" path=\".\" />" in xml)
            }
        }
        val manifest = File(main, "AndroidManifest.xml").readText()
        assertTrue("@xml/data_extraction_rules" in manifest && "@xml/backup_rules" in manifest)
    }
}
