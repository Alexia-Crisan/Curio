package com.example.curio.hardware

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AutoDarkDeciderTest {
    @Test fun aDarkRoomTurnsDarkAfterThreeSeconds() {
        val d = AutoDarkDecider()
        assertFalse(d.update(5f, 0))
        assertFalse(d.update(5f, 2_999))
        assertTrue(d.update(5f, 3_000))
    }

    @Test fun aShortShadowChangesNothing() {
        val d = AutoDarkDecider()
        d.update(5f, 0)
        d.update(5f, 1_000)
        assertFalse(d.update(200f, 1_500))
        assertFalse(d.update(5f, 3_200))
        assertFalse(d.update(5f, 6_199))
        assertTrue(d.update(5f, 6_200))
    }

    @Test fun betweenTheThresholdsTheThemeStays() {
        val dark = AutoDarkDecider(initialDark = true)
        assertTrue(dark.update(30f, 0))
        assertTrue(dark.update(30f, 10_000))
        val light = AutoDarkDecider(initialDark = false)
        assertFalse(light.update(30f, 0))
        assertFalse(light.update(30f, 10_000))
    }

    @Test fun brightLightTurnsLightAgain() {
        val d = AutoDarkDecider(initialDark = true)
        assertTrue(d.update(300f, 0))
        assertFalse(d.update(300f, 3_000))
    }
}
