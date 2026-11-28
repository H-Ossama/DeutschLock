package com.deutschlock.app

import com.deutschlock.app.sleep.SleepLogic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SleepLogicTest {

    @Test
    fun `overnight window wraps past midnight`() {
        val start = 23 * 60
        val end = 7 * 60
        assertTrue(SleepLogic.isSleepTime(23 * 60, start, end))
        assertTrue(SleepLogic.isSleepTime(0, start, end))
        assertTrue(SleepLogic.isSleepTime(6 * 60 + 59, start, end))
        assertFalse(SleepLogic.isSleepTime(7 * 60, start, end))
        assertFalse(SleepLogic.isSleepTime(12 * 60, start, end))
        assertFalse(SleepLogic.isSleepTime(22 * 60 + 59, start, end))
    }

    @Test
    fun `same-day window works`() {
        assertTrue(SleepLogic.isSleepTime(13 * 60, 12 * 60, 14 * 60))
        assertFalse(SleepLogic.isSleepTime(15 * 60, 12 * 60, 14 * 60))
    }

    @Test
    fun `empty window means no sleep time`() {
        assertFalse(SleepLogic.isSleepTime(0, 7 * 60, 7 * 60))
        assertFalse(SleepLogic.isSleepTime(12 * 60, 7 * 60, 7 * 60))
    }

    @Test
    fun `step wraps around the clock`() {
        assertEquals(23 * 60 + 30, SleepLogic.step(23 * 60, 30))
        assertEquals(30, SleepLogic.step(0, -30 * 47))
        assertEquals(0, SleepLogic.step(30, -30))
    }

    @Test
    fun `time labels format correctly`() {
        assertEquals("23:00", SleepLogic.formatTime(23 * 60))
        assertEquals("7:05", SleepLogic.formatTime(7 * 60 + 5))
        assertEquals("0:00", SleepLogic.formatTime(0))
    }
}
