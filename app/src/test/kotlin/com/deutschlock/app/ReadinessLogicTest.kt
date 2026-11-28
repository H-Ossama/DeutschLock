package com.deutschlock.app.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReadinessLogicTest {

    private val pkg = "com.deutschlock.app"
    private val cls = "com.deutschlock.app.lock.LockScreenAccessibilityService"

    @Test
    fun `short flattened form matches`() {
        assertTrue(ReadinessLogic.accessibilityEnabled("$pkg/.lock.LockScreenAccessibilityService", pkg, cls))
    }

    @Test
    fun `full flattened form matches`() {
        assertTrue(ReadinessLogic.accessibilityEnabled("$pkg/$cls", pkg, cls))
    }

    @Test
    fun `matches among several enabled services`() {
        val list = "com.other/.Service:$pkg/.lock.LockScreenAccessibilityService:com.third/.Other"
        assertTrue(ReadinessLogic.accessibilityEnabled(list, pkg, cls))
    }

    @Test
    fun `other services alone do not count`() {
        val list = "com.other/.Service:com.third/com.third.Other"
        assertFalse(ReadinessLogic.accessibilityEnabled(list, pkg, cls))
    }

    @Test
    fun `null and empty settings mean disabled`() {
        assertFalse(ReadinessLogic.accessibilityEnabled(null, pkg, cls))
        assertFalse(ReadinessLogic.accessibilityEnabled("", pkg, cls))
    }

    @Test
    fun `blocking needs both permissions`() {
        assertTrue(ReadinessLogic.blockingActive(true, true))
        assertFalse(ReadinessLogic.blockingActive(true, false))
        assertFalse(ReadinessLogic.blockingActive(false, true))
        assertFalse(ReadinessLogic.blockingActive(false, false))
    }
}
