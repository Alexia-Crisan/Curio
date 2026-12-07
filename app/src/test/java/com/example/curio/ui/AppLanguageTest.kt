package com.example.curio.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class AppLanguageTest {
    @Test
    fun testFromTag() {
        assertEquals(AppLanguage.EN, AppLanguage.fromTag("en"))
        assertEquals(AppLanguage.RO, AppLanguage.fromTag("ro"))
        assertEquals(AppLanguage.RO, AppLanguage.fromTag("fr"))
        assertEquals(AppLanguage.RO, AppLanguage.fromTag(null))
        assertEquals(AppLanguage.RO, AppLanguage.fromTag(""))
    }
}
