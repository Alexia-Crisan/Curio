package com.example.curio.domain

import com.example.curio.R
import org.junit.Assert.assertEquals
import org.junit.Test

class ForumExceptionTest {
    @Test
    fun forumExceptionStoresVerifyEmailMessageRes() {
        val exception = ForumException(R.string.forum_err_verify_email)
        assertEquals(R.string.forum_err_verify_email, exception.messageRes)
    }
}
