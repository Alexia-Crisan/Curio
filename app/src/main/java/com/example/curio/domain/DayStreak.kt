package com.example.curio.domain

import java.time.LocalDate

object DayStreak {
    fun current(completedDays: Set<LocalDate>, today: LocalDate): Int {
        var n = 0
        var d = today
        while (d in completedDays) { n++; d = d.minusDays(1) }
        return n
    }
}
