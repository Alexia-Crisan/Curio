package com.example.curio.domain

import com.example.curio.feature.achievements.AchievementVisuals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BadgeTreeLayoutTest {

    private val shown = AchievementConfig.defs.filter { AchievementVisuals.of(it.id) != null }

    private fun progress(def: AchievementDef, at: Long?) = AchievementProgress(def, if (at != null) def.target else 0, at)

    private fun unlockedFirst(n: Int): List<AchievementProgress> {
        val shownIds = shown.take(n).map { it.id }.toSet()
        return AchievementConfig.defs.map { d -> progress(d, if (d.id in shownIds) 100L else null) }
    }

    @Test fun twelveShownBadgesExist() = assertEquals(12, shown.size)

    @Test fun twelveSlotsWithFirstNineUnchanged() {
        val layout = BadgeTreeLayout.ofOrder(emptyList())
        assertEquals(12, layout.slots.size)
        val expectedFirstNine = listOf(
            TreePoint(50f, 54f), TreePoint(34f, 72f), TreePoint(66f, 72f), TreePoint(24f, 54f),
            TreePoint(76f, 54f), TreePoint(38f, 36f), TreePoint(62f, 36f),
            TreePoint(16f, 74f), TreePoint(84f, 74f),
        )
        assertEquals(expectedFirstNine, layout.slots.take(9).map { it.center })
    }

    @Test fun levelCountsOnlyUnlockedShownBadges() {
        for (n in 0..12) assertEquals(n, BadgeTreeLayout.levelOf(unlockedFirst(n)))
    }

    @Test fun nonShownBadgesNeverRaiseTheLevel() {
        val all = AchievementConfig.defs.map { progress(it, 500L) }
        assertEquals(12, BadgeTreeLayout.levelOf(all))
        assertEquals(12, BadgeTreeLayout.of(all).slots.count { it.isFilled })
        assertTrue(BadgeTreeLayout.unlockOrder(all).all { id -> shown.any { it.id == id } })
    }

    @Test fun nothingUnlockedGivesLevelZeroAndNoFilledSlots() {
        val layout = BadgeTreeLayout.of(AchievementConfig.defs.map { progress(it, null) })
        assertEquals(0, layout.level)
        assertTrue(layout.slots.none { it.isFilled })
        assertEquals(12, layout.slots.size)
    }

    @Test fun emptyProgressIsLevelZero() {
        assertEquals(0, BadgeTreeLayout.of(emptyList()).level)
    }

    @Test fun badgesFillSlotsInUnlockOrderNotDefinitionOrder() {
        val a = shown[5]
        val b = shown[0]
        val c = shown[3]
        val list = AchievementConfig.defs.map { d ->
            progress(d, when (d.id) { a.id -> 10L; b.id -> 20L; c.id -> 30L; else -> null })
        }
        val layout = BadgeTreeLayout.of(list)
        assertEquals(listOf(a.id, b.id, c.id), layout.slots.take(3).map { it.badge })
        assertTrue(layout.slots.drop(3).all { it.badge == null })
    }

    @Test fun sameTimestampFallsBackToDefinitionOrder() {
        val list = AchievementConfig.defs.map { progress(it, if (AchievementVisuals.of(it.id) != null) 7L else null) }
        assertEquals(shown.take(BadgeTreeLayout.MAX_LEVEL).map { it.id }, BadgeTreeLayout.unlockOrder(list))
    }

    @Test fun inputOrderDoesNotChangeTheLayout() {
        val list = unlockedFirst(4)
        assertEquals(BadgeTreeLayout.of(list), BadgeTreeLayout.of(list.reversed()))
        assertEquals(BadgeTreeLayout.of(list), BadgeTreeLayout.of(list))
    }

    @Test fun duplicatesAndOverflowAreIgnored() {
        val ids = shown.map { it.id }
        val layout = BadgeTreeLayout.ofOrder(ids + ids + AchievementId.CONSISTENT_CURIOSITY)
        assertEquals(12, layout.level)
        assertEquals(ids.take(BadgeTreeLayout.MAX_LEVEL), layout.slots.map { it.badge })
        val dup = BadgeTreeLayout.ofOrder(listOf(ids[0], ids[0], ids[1]))
        assertEquals(2, dup.level)
    }

    @Test fun trunkIsContinuousAndStartsOnTheGround() {
        val t = BadgeTreeLayout.ofOrder(emptyList()).trunk
        assertEquals(t.first().from.y, 108f, 0f)
        for (i in 0 until t.size - 1) assertEquals(t[i].to, t[i + 1].from)
        assertEquals(listOf(0, 1), t.map { it.appearAt })
        assertEquals(50f, t.last().to.x, 0f)
        assertTrue(t[0].width > t[1].width)
    }

    @Test fun everythingStaysInsideTheDrawingBox() {
        val layout = BadgeTreeLayout.ofOrder(emptyList())
        val w = BadgeTreeLayout.WIDTH
        val h = BadgeTreeLayout.HEIGHT
        layout.foliage.forEach { f ->
            assertTrue(f.center.x - f.radius >= 0f && f.center.x + f.radius <= w)
            assertTrue(f.center.y - f.radius >= 0f && f.center.y + f.radius <= h)
        }
        layout.slots.forEach { s ->
            assertTrue(s.center.x - s.radius >= 0f && s.center.x + s.radius <= w)
            assertTrue(s.center.y - s.radius >= 0f && s.center.y + s.radius <= h)
        }
        val g = layout.ground
        assertTrue(g.center.x - g.radiusX >= 0f && g.center.x + g.radiusX <= w && g.center.y + g.radiusY <= h)
    }

    @Test fun trunkReachesTheCanopyBottomAtLevelOne() {
        val layout = BadgeTreeLayout.ofOrder(emptyList())
        val top = layout.trunk.last().to.y
        val firstBlob = layout.foliage.filter { it.appearAt == 1 && it.shade == FoliageShade.MID }.minOf { it.center.y + it.radius }
        assertTrue(top < firstBlob)
    }

    @Test fun slotsFormAClimbingCanopy() {
        val s = BadgeTreeLayout.ofOrder(emptyList()).slots
        assertEquals(12, s.size)
        assertEquals(50f, s[0].center.x, 0f)
    }

    @Test fun slotsDoNotOverlapEachOther() {
        val s = BadgeTreeLayout.ofOrder(emptyList()).slots
        for (i in s.indices) for (j in i + 1 until s.size) {
            val dx = s[i].center.x - s[j].center.x
            val dy = s[i].center.y - s[j].center.y
            assertTrue("$i,$j", Math.sqrt((dx * dx + dy * dy).toDouble()) >= s[i].radius + s[j].radius)
        }
    }

    @Test fun slotsAreBigEnoughToTapOnASmallPhone() {
        val usableWidthDp = 280f
        val diameterDp = 2f * BadgeTreeLayout.SLOT_RADIUS * usableWidthDp / BadgeTreeLayout.WIDTH
        assertTrue(diameterDp >= 44f)
    }

    @Test fun visibleFoliageNeverShrinksAsLevelsRiseExceptTheSprout() {
        val sizes = (0..12).map { lvl ->
            val l = BadgeTreeLayout.ofOrder(shown.take(lvl).map { it.id })
            l.foliage.count { l.isVisible(it.appearAt, it.untilLevel) }
        }
        assertEquals(3, sizes[0])
        for (i in 2..12) assertTrue("level $i", sizes[i] > sizes[i - 1])
    }

    @Test fun theSproutExistsOnlyAtLevelZero() {
        val sprout = BadgeTreeLayout.ofOrder(emptyList()).foliage.filter { it.untilLevel != Int.MAX_VALUE }
        assertEquals(3, sprout.size)
        val level0 = BadgeTreeLayout.ofOrder(emptyList())
        val level1 = BadgeTreeLayout.ofOrder(shown.take(1).map { it.id })
        assertTrue(sprout.all { level0.isVisible(it.appearAt, it.untilLevel) })
        assertTrue(sprout.none { level1.isVisible(it.appearAt, it.untilLevel) })
    }

    @Test fun everySlotHasFoliageBehindIt() {
        val layout = BadgeTreeLayout.ofOrder(emptyList())
        layout.slots.forEach { slot ->
            assertTrue("slot ${slot.index}", layout.foliage.any { it.center == slot.center && it.appearAt == slot.index + 1 })
        }
    }

    @Test fun growthFractionRampsFromOneLevelBeforeTheElementAppears() {
        assertEquals(0f, BadgeTreeLayout.growth(2f, 3), 0f)
        assertEquals(0.5f, BadgeTreeLayout.growth(2.5f, 3), 0.0001f)
        assertEquals(1f, BadgeTreeLayout.growth(3f, 3), 0f)
        assertEquals(1f, BadgeTreeLayout.growth(12f, 3), 0f)
        assertEquals(1f, BadgeTreeLayout.growth(0f, 0), 0f)
    }

    @Test fun thicknessGrowsWithLevelAndIsClamped() {
        assertEquals(0.55f, BadgeTreeLayout.thickness(0f), 0.0001f)
        assertEquals(1f, BadgeTreeLayout.thickness(12f), 0.0001f)
        assertEquals(0.55f, BadgeTreeLayout.thickness(-3f), 0.0001f)
        for (i in 0 until 12) assertTrue(BadgeTreeLayout.thickness(i.toFloat()) < BadgeTreeLayout.thickness(i + 1f))
    }

    @Test fun filledFlagFollowsTheBadge() {
        val l = BadgeTreeLayout.ofOrder(listOf(AchievementId.FULL_DAY))
        assertTrue(l.slots[0].isFilled)
        assertFalse(l.slots[1].isFilled)
        assertNull(l.slots[1].badge)
    }

    @Test fun foliageScaleGrowsInAndTheSproutShrinksOut() {
        val layout = BadgeTreeLayout.ofOrder(emptyList())
        val sprout = layout.foliage.first { it.untilLevel == 1 }
        assertEquals(1f, BadgeTreeLayout.scaleOf(sprout, 0f), 0f)
        assertEquals(0.5f, BadgeTreeLayout.scaleOf(sprout, 0.5f), 0.0001f)
        assertEquals(0f, BadgeTreeLayout.scaleOf(sprout, 1f), 0f)
        assertEquals(0f, BadgeTreeLayout.scaleOf(sprout, 5f), 0f)
        val leaf = layout.foliage.first { it.appearAt == 3 }
        assertEquals(0f, BadgeTreeLayout.scaleOf(leaf, 2f), 0f)
        assertEquals(0.25f, BadgeTreeLayout.scaleOf(leaf, 2.25f), 0.0001f)
        assertEquals(1f, BadgeTreeLayout.scaleOf(leaf, 3f), 0f)
        assertEquals(1f, BadgeTreeLayout.scaleOf(leaf, 12f), 0f)
    }

    @Test fun everyElementIsFullyGrownAtMaxLevel() {
        val layout = BadgeTreeLayout.ofOrder(shown.map { it.id })
        layout.foliage.filter { it.untilLevel == Int.MAX_VALUE }.forEach {
            assertEquals(1f, BadgeTreeLayout.scaleOf(it, 12f), 0f)
        }
        layout.trunk.forEach { assertEquals(1f, BadgeTreeLayout.growth(12f, it.appearAt), 0f) }
    }

    @Test fun onlyNonShownBadgesGiveLevelZero() {
        val list = AchievementConfig.defs.map { progress(it, if (AchievementVisuals.of(it.id) != null) null else 12L) }
        assertEquals(0, BadgeTreeLayout.levelOf(list))
        assertTrue(BadgeTreeLayout.unlockOrder(list).isEmpty())
        assertEquals(0, BadgeTreeLayout.of(list).level)
    }

    @Test fun theCrownAppearsOnlyAtLevelSeven() {
        fun crown(level: Int): Int {
            val l = BadgeTreeLayout.ofOrder(shown.take(level).map { it.id })
            return l.foliage.count { l.isVisible(it.appearAt, it.untilLevel) && it.center.y < 26f }
        }
        assertEquals(0, crown(6))
        assertTrue(crown(7) > 0)
    }

    @Test fun allTwelveBadgesUnlockedHasTwelveSlotsFilledAndLevelTwelve() {
        val allUnlocked = shown.map { progress(it, 1000L) }
        val layout = BadgeTreeLayout.of(allUnlocked)
        assertEquals(12, layout.level)
        assertEquals(12, layout.slots.size)
        assertTrue(layout.slots.all { it.isFilled })
    }

    @Test fun onlySevenLearningBadgesUnlockedLeavesFiveNewSlotsEmpty() {
        val learningUnlocked = shown.filter { it.category == AchievementCategory.LEARNING }.map { progress(it, 1000L) }
        val layout = BadgeTreeLayout.of(learningUnlocked)
        assertEquals(7, layout.level)
        assertEquals(12, layout.slots.size)
        assertTrue(layout.slots.take(7).all { it.isFilled })
        for (i in 7 until 12) {
            assertFalse(layout.slots[i].isFilled)
            assertNull(layout.slots[i].badge)
        }
    }
}
