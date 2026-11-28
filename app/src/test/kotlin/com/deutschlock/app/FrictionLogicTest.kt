package com.deutschlock.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FrictionLogicTest {

    private val now = 1_000_000L

    @Test
    fun `cooldown counts down in whole seconds`() {
        val until = now + 65_000L
        assertEquals(65L, FrictionLogic.cooldownRemainingSeconds(until, now))
    }

    @Test
    fun `cooldown is zero once passed`() {
        assertEquals(0L, FrictionLogic.cooldownRemainingSeconds(now - 1, now))
        assertEquals(0L, FrictionLogic.cooldownRemainingSeconds(0L, now))
    }

    @Test
    fun `failed quiz starts a ten minute cooldown`() {
        assertEquals(now + 600_000L, FrictionLogic.cooldownUntilAfterFail(now))
    }

    @Test
    fun `hour resets after a full hour`() {
        val hourStart = now
        assertFalse(FrictionLogic.shouldResetHour(hourStart, now + FrictionLogic.HOUR_MS - 1))
        assertTrue(FrictionLogic.shouldResetHour(hourStart, now + FrictionLogic.HOUR_MS))
    }

    @Test
    fun `attempts reset with the hour`() {
        val hourStart = now
        assertEquals(2, FrictionLogic.attemptsThisHour(2, hourStart, now + 1_000L))
        assertEquals(0, FrictionLogic.attemptsThisHour(2, hourStart, now + FrictionLogic.HOUR_MS))
    }

    @Test
    fun `tries remaining never goes below zero`() {
        val hourStart = now
        assertEquals(3, FrictionLogic.triesRemaining(0, hourStart, now))
        assertEquals(1, FrictionLogic.triesRemaining(2, hourStart, now))
        assertEquals(0, FrictionLogic.triesRemaining(5, hourStart, now))
    }

    @Test
    fun `quiz needs no cooldown and at least one try`() {
        val hourStart = now
        assertTrue(FrictionLogic.canStartQuiz(0L, 0, hourStart, now))
        assertFalse(FrictionLogic.canStartQuiz(now + 60_000L, 0, hourStart, now))
        assertFalse(FrictionLogic.canStartQuiz(0L, 3, hourStart, now))
        assertTrue(FrictionLogic.canStartQuiz(0L, 3, hourStart, now + FrictionLogic.HOUR_MS))
    }
}
