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

        val roStrings = extractStrings(roDoc)
        val enStrings = extractStrings(enDoc)
        val roPlurals = extractPlurals(roDoc)
        val enPlurals = extractPlurals(enDoc)

        // RO -> EN strings
        roStrings.forEach { (name, item) ->
            if (item.translatable != "false") {
                assertTrue("Missing string $name in values-en/strings.xml", enStrings.containsKey(name))
                checkPlaceholders(name, item.text, enStrings[name]!!.text)
            }
        }

        // EN -> RO strings
        enStrings.forEach { (name, item) ->
            if (item.translatable != "false") {
                assertTrue("Missing string $name in values/strings.xml", roStrings.containsKey(name))
            }
        }

        // RO -> EN plurals
        roPlurals.forEach { name ->
            assertTrue("Missing plural $name in values-en/strings.xml", enPlurals.contains(name))
        }

        // EN -> RO plurals
        enPlurals.forEach { name ->
            assertTrue("Missing plural $name in values/strings.xml", roPlurals.contains(name))
        }
    }

    data class XmlItem(val text: String, val translatable: String?)

    private fun extractStrings(doc: Document): Map<String, XmlItem> {
        val map = mutableMapOf<String, XmlItem>()
        val nodeList = doc.getElementsByTagName("string")
        for (i in 0 until nodeList.length) {
            val el = nodeList.item(i) as Element
            val name = el.getAttribute("name")
            val translatable = el.getAttribute("translatable")
            map[name] = XmlItem(el.textContent, translatable)
        }
        return map
    }

    private fun extractPlurals(doc: Document): Set<String> {
        val set = mutableSetOf<String>()
        val nodeList = doc.getElementsByTagName("plurals")
        for (i in 0 until nodeList.length) {
            val el = nodeList.item(i) as Element
            set.add(el.getAttribute("name"))
        }
        return set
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
