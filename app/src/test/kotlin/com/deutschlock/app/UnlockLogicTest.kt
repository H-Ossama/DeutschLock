package com.deutschlock.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UnlockLogicTest {

    private val now = 1_000_000L

    @Test
    fun `unlock is active only until its timestamp`() {
        assertTrue(UnlockLogic.isUnlocked(now + 1, now))
        assertFalse(UnlockLogic.isUnlocked(now, now))
        assertFalse(UnlockLogic.isUnlocked(0L, now))
    }

    @Test
    fun `grant gives fifteen minutes from now`() {
        assertEquals(now + 900_000L, UnlockLogic.newUnlockUntil(0L, now))
    }

    @Test
    fun `grant never shortens a longer existing window`() {
        val longer = now + 3_600_000L
        assertEquals(longer, UnlockLogic.newUnlockUntil(longer, now))
    }

    @Test
    fun `remaining time counts down in whole seconds`() {
        assertEquals(45L, UnlockLogic.remainingSeconds(now + 45_000L, now))
        assertEquals(0L, UnlockLogic.remainingSeconds(now - 1, now))
    }
}
