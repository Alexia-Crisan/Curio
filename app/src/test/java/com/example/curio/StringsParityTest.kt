package com.example.curio

import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Document
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

class StringsParityTest {
    @Test
    fun testStringsParity() {
        val roFile = File("src/main/res/values/strings.xml")
        val enFile = File("src/main/res/values-en/strings.xml")

        val roDoc = parseXml(roFile)
        val enDoc = parseXml(enFile)

        val enStrings = mutableMapOf<String, String>()
        val enPlurals = mutableMapOf<String, String>()

        val enNodeList = enDoc.getElementsByTagName("string")
        for (i in 0 until enNodeList.length) {
            val el = enNodeList.item(i) as Element
            val name = el.getAttribute("name")
            enStrings[name] = el.textContent
        }
        val enPluralList = enDoc.getElementsByTagName("plurals")
        for (i in 0 until enPluralList.length) {
            val el = enPluralList.item(i) as Element
            val name = el.getAttribute("name")
            enPlurals[name] = el.textContent
        }

        val roNodeList = roDoc.getElementsByTagName("string")
        for (i in 0 until roNodeList.length) {
            val el = roNodeList.item(i) as Element
            val name = el.getAttribute("name")
            val translatable = el.getAttribute("translatable")
            if (translatable == "false") continue

            assertTrue("Missing string $name in values-en", enStrings.containsKey(name))
            val roText = el.textContent
            val enText = enStrings[name] ?: ""
            checkPlaceholders(name, roText, enText)
        }
    }

    private fun parseXml(file: File): Document {
        val dbf = DocumentBuilderFactory.newInstance()
        val db = dbf.newDocumentBuilder()
        return db.parse(file)
    }

    private fun checkPlaceholders(name: String, ro: String, en: String) {
        val roPlaceholders = Regex("%\\d+\\$[ds]|%[ds]").findAll(ro).map { it.value }.toList()
        val enPlaceholders = Regex("%\\d+\\$[ds]|%[ds]").findAll(en).map { it.value }.toList()
        assertTrue("Placeholder mismatch in $name: RO=$roPlaceholders, EN=$enPlaceholders", roPlaceholders.size == enPlaceholders.size)
    }
}
