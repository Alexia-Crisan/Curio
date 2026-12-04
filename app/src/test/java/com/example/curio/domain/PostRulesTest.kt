package com.example.curio.domain

import com.example.curio.domain.PostRules.Problem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PostRulesTest {
    @Test fun validThreadHasNoProblem() {
        assertNull(PostRules.checkThread("Titlu valid", "Corp valid pentru discuție.", "https://example.com"))
        assertNull(PostRules.checkThread("Tit", "Corp", ""))
    }

    @Test fun titleTooShort() {
        assertEquals(Problem.TITLE_SHORT, PostRules.checkThread("Ti", "Corp", "https://example.com"))
    }

    @Test fun titleTooLong() {
        val longTitle = "a".repeat(121)
        assertEquals(Problem.TITLE_LONG, PostRules.checkThread(longTitle, "Corp", "https://example.com"))
    }

    @Test fun bodyEmpty() {
        assertEquals(Problem.BODY_EMPTY, PostRules.checkReply("", ""))
        assertEquals(Problem.BODY_EMPTY, PostRules.checkReply("   ", ""))
    }

    @Test fun bodyTooLong() {
        val longBody = "a".repeat(2001)
        assertEquals(Problem.BODY_LONG, PostRules.checkReply(longBody, ""))
    }

    @Test fun sourceNotHttps() {
        assertEquals(Problem.SOURCE_NOT_HTTPS, PostRules.checkReply("Corp", "http://example.com"))
        assertEquals(Problem.SOURCE_NOT_HTTPS, PostRules.checkReply("Corp", "ftp://example.com"))
    }

    @Test fun sourceTooLong() {
        val longSource = "https://" + "a".repeat(500)
        assertEquals(Problem.SOURCE_LONG, PostRules.checkReply("Corp", longSource))
    }
}
