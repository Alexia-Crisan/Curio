package com.example.curio.feature.feed

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class FeedViewModelTest {
    @Test
    fun readyStateConstructs() {
        val state = FeedUiState.Ready(
            date = LocalDate.now(),
            themeId = "t",
            topicId = "top1",
            items = emptyList(),
            readOnly = false,
            settingsLocked = false,
        )
        assertEquals("t", state.themeId)
    }
}
