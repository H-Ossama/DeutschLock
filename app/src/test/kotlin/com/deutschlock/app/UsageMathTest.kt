package com.deutschlock.app.usage

import org.junit.Assert.assertEquals
import org.junit.Test

class UsageMathTest {

    private val startOfDay = 0L
    private fun fg(t: Long) = UsageMath.Point(UsageMath.MOVE_TO_FOREGROUND, t)
    private fun bg(t: Long) = UsageMath.Point(UsageMath.MOVE_TO_BACKGROUND, t)

    @Test
    fun `no events means no usage`() {
        assertEquals(0L, UsageMath.foregroundMillis(emptyList(), startOfDay, 10_000L))
    }

    @Test
    fun `finished sessions are summed`() {
        val points = listOf(fg(1_000), bg(2_000), fg(5_000), bg(8_000))
        assertEquals(4_000L, UsageMath.foregroundMillis(points, startOfDay, 9_000L))
    }

    @Test
    fun `a session still in progress counts up to now`() {
        val points = listOf(fg(1_000), bg(2_000), fg(5_000))
        assertEquals(6_000L, UsageMath.foregroundMillis(points, startOfDay, 10_000L))
    }

    @Test
    fun `app in foreground at midnight counts from the day start`() {
        // First event of the day is a background: it was open before midnight.
        val points = listOf(bg(3_600_000L))
        assertEquals(3_600_000L, UsageMath.foregroundMillis(points, startOfDay, 7_200_000L))
    }

    @Test
    fun `background events without a foreground start are ignored`() {
        val points = listOf(fg(1_000), bg(2_000), bg(3_000))
        assertEquals(1_000L, UsageMath.foregroundMillis(points, startOfDay, 4_000L))
    }

    @Test
    fun `events arriving out of order still compute correctly`() {
        val points = listOf(bg(2_000), fg(1_000))
        assertEquals(1_000L, UsageMath.foregroundMillis(points, startOfDay, 3_000L))
    }
}
