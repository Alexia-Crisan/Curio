package com.example.curio.domain

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ModerationCodeTextTest {
    private val context = ApplicationProvider.getApplicationContext<android.content.Context>()

    @Test
    fun allCodesResolveSuccessfully() {
        val codes = listOf(
            "ok", "offensive", "spam", "off_topic", "partly_off_topic",
            "risky_advice", "no_source", "source_unreadable", "source_contradicts",
            "source_partial", "invalid", "unknown_theme", "rate_limit",
            "personal_data", "auto_failed", "reported", "manual"
        )
        for (code in codes) {
            val resolved = ModerationCodeText.resolve(code, "fallback", "Space", context)
            assertNotNull("Code $code should resolve to a string", resolved)
        }
    }

    @Test
    fun unknownOrNullCodeFallsBackToReason() {
        val resolvedNull = ModerationCodeText.resolve(null, "fallbackReason", "Space", context)
        assertEquals("fallbackReason", resolvedNull)

        val resolvedUnknown = ModerationCodeText.resolve("unknown_code", "fallbackReason", "Space", context)
        assertEquals("fallbackReason", resolvedUnknown)
    }
}
