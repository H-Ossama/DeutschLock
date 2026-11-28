package com.deutschlock.app.lock

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LockDecisionTest {

    private val own = "com.deutschlock.app"
    private val blocked = setOf("com.instagram.android", "com.zhiliaoapp.musically")

    @Test
    fun `blocked app over its limit locks`() {
        assertTrue(LockDecision.shouldLock("com.instagram.android", own, blocked, false, 30, 30))
    }

    @Test
    fun `blocked app under its limit stays open`() {
        assertFalse(LockDecision.shouldLock("com.instagram.android", own, blocked, false, 29, 30))
    }

    @Test
    fun `temporarily unlocked app stays open even over the limit`() {
        assertFalse(LockDecision.shouldLock("com.instagram.android", own, blocked, true, 45, 30))
    }

    @Test
    fun `apps that are not blocked never lock`() {
        assertFalse(LockDecision.shouldLock("com.whatsapp", own, blocked, false, 999, 30))
    }

    @Test
    fun `DeutschLock itself never locks`() {
        assertFalse(LockDecision.shouldLock(own, own, blocked + own, false, 999, 30))
    }

    @Test
    fun `no foreground app means no lock`() {
        assertFalse(LockDecision.shouldLock(null, own, blocked, false, 999, 30))
    }

    @Test
    fun `multiple blocked apps are decided independently`() {
        assertTrue(LockDecision.shouldLock("com.instagram.android", own, blocked, false, 60, 60))
        assertFalse(LockDecision.shouldLock("com.zhiliaoapp.musically", own, blocked, false, 20, 60))
    }

    @Test
    fun `sleep mode locks a blocked app regardless of usage`() {
        assertTrue(LockDecision.shouldLock("com.instagram.android", own, blocked, false, 0, 60, isSleeping = true))
    }

    @Test
    fun `sleep mode ignores quiz unlocks`() {
        assertTrue(LockDecision.shouldLock("com.instagram.android", own, blocked, true, 10, 60, isSleeping = true))
    }

    @Test
    fun `sleep mode still never locks DeutschLock itself`() {
        assertFalse(LockDecision.shouldLock(own, own, blocked + own, false, 0, 60, isSleeping = true))
    }
}
