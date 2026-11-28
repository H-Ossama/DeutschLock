package com.deutschlock.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SrsLogicTest {

    @Test
    fun `wrong answers are due until cleared`() {
        val streaks = mapOf(1 to 0, 2 to 1, 3 to 2)
        assertEquals(listOf(1, 2), SrsLogic.dueIds(streaks))
    }

    @Test
    fun `weakest questions come back first`() {
        val streaks = mapOf(1 to 1, 2 to 0)
        assertEquals(listOf(2, 1), SrsLogic.dueIds(streaks))
    }

    @Test
    fun `two correct in a row clears a question`() {
        val first = SrsLogic.streakAfterRight(SrsLogic.streakAfterWrong())
        assertFalse(SrsLogic.isCleared(first))
        val second = SrsLogic.streakAfterRight(first)
        assertTrue(SrsLogic.isCleared(second))
    }

    @Test
    fun `a new wrong answer resets the streak`() {
        assertEquals(0, SrsLogic.streakAfterWrong())
    }
}
