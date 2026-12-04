package com.example.curio.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class ForumMergeTest {
    @Test
    fun mergeThreadsCombinesApprovedAndOwnPendingWithoutDuplicates() {
        val approved = listOf(
            Thread("1", "space", "other", "Other", "Title 1", "Body", null, "approved", null, 0, 1000L, false)
        )
        val mine = listOf(
            Thread("2", "space", "me", "Me", "Title 2 (Pending)", "Body", null, "pending", null, 0, null, true),
            Thread("1", "space", "other", "Other", "Title 1", "Body", null, "approved", null, 0, 1000L, false)
        )

        val merged = mergeThreads(approved, mine, "space", signedIn = true)

        assertEquals(2, merged.size)
        assertEquals("2", merged[0].id)
        assertEquals("1", merged[1].id)
    }

    @Test
    fun signedOutOnlyShowsApproved() {
        val approved = listOf(
            Thread("1", "space", "other", "Other", "Title 1", "Body", null, "approved", null, 0, 1000L, false)
        )
        val mine = listOf(
            Thread("2", "space", "me", "Me", "Title 2", "Body", null, "pending", null, 0, null, true)
        )

        val merged = mergeThreads(approved, mine, "space", signedIn = false)

        assertEquals(1, merged.size)
        assertEquals("1", merged[0].id)
    }

    @Test
    fun rejectedOwnThreadIsKept() {
        val approved = emptyList<Thread>()
        val mine = listOf(
            Thread("3", "space", "me", "Me", "Title 3", "Body", null, "rejected", "Spam", 0, 500L, true)
        )

        val merged = mergeThreads(approved, mine, "space", signedIn = true)

        assertEquals(1, merged.size)
        assertEquals("3", merged[0].id)
        assertEquals("rejected", merged[0].status)
    }
}
