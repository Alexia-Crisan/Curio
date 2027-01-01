package com.example.curio.data.user

import com.example.curio.domain.PickReason
import org.junit.Assert.assertEquals
import org.junit.Test

class DayChoiceReasonTest {
    @Test
    fun aStoredContinueReasonKeepsTheTopicId() {
        val entity = DayChoiceEntity("2027-01-02", "space", "mars", "GUIDED", "CONTINUE")
        val reason = entity.toDomain("Marte").reason as PickReason.Continue
        assertEquals("mars", reason.topicId)
        assertEquals("Marte", reason.topicName)
    }

    @Test
    fun aStoredInterestReasonKeepsTheTopicIdAndCounts() {
        val entity = DayChoiceEntity("2027-01-02", "space", "mars", "GUIDED", "INTEREST:2:1:0")
        val reason = entity.toDomain("Marte").reason as PickReason.Interest
        assertEquals(PickReason.Interest(2, 1, 0, "Marte", "mars"), reason)
    }
}
