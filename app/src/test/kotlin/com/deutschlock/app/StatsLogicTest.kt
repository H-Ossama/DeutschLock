package com.deutschlock.app

import com.deutschlock.app.stats.StatsLogic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StatsLogicTest {

    private val limits = mapOf("com.a" to 60, "com.b" to 30)

    @Test
    fun `weekly total sums all days`() {
        assertEquals(90, StatsLogic.totalMinutes(mapOf("2026-11-26" to 40, "2026-11-27" to 50)))
        assertEquals(0, StatsLogic.totalMinutes(emptyMap()))
    }

    @Test
    fun `a day is clean only when every app is strictly under its limit`() {
        assertTrue(StatsLogic.dayUnderLimit(mapOf("com.a" to 59, "com.b" to 29), limits))
        assertFalse(StatsLogic.dayUnderLimit(mapOf("com.a" to 60), limits)) // reached = locked
        assertFalse(StatsLogic.dayUnderLimit(mapOf("com.b" to 31), limits))
        assertTrue(StatsLogic.dayUnderLimit(emptyMap(), limits)) // no usage = clean
        assertFalse(StatsLogic.dayUnderLimit(mapOf("com.a" to 0, "com.b" to 30), limits))
    }

    @Test
    fun `streak counts consecutive clean days ending today`() {
        assertEquals(3, StatsLogic.currentStreak(listOf(true, true, true, false, true)))
    }

    @Test
    fun `today over the limit keeps yesterday's streak`() {
        assertEquals(2, StatsLogic.currentStreak(listOf(false, true, true, false)))
    }

    @Test
    fun `streak is zero when nothing is clean`() {
        assertEquals(0, StatsLogic.currentStreak(listOf(false, false)))
        assertEquals(0, StatsLogic.currentStreak(emptyList()))
    }

    @Test
    fun `minute labels read like durations`() {
        assertEquals("45m", StatsLogic.formatMinutes(45))
        assertEquals("2h 5m", StatsLogic.formatMinutes(125))
        assertEquals("1h 0m", StatsLogic.formatMinutes(60))
    }
}
