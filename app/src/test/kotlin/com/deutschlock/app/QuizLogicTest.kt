package com.deutschlock.app.data

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QuizLogicTest {

    private fun choice(id: Int, level: String = "A1", difficulty: Int = 2): Question =
        Question(
            id = id,
            type = Question.TYPE_CHOICE,
            level = level,
            difficulty = difficulty,
            prompt = "q$id",
            options = listOf("a$id", "b$id", "c$id"),
            answerIndex = 1,
            answerWords = emptyList(),
        )

    /** Mirrors the real bank JSON: order questions carry words, no options. */
    private fun order(id: Int, level: String = "A2", difficulty: Int = 2): Question =
        Question(
            id = id,
            type = Question.TYPE_ORDER,
            level = level,
            difficulty = difficulty,
            prompt = "o$id",
            options = emptyList(),
            answerIndex = -1,
            answerWords = listOf("w1", "w2", "w3"),
        )

    @Test
    fun `passing needs four of five`() {
        assertTrue(QuizLogic.passed(4))
        assertTrue(QuizLogic.passed(5))
        assertFalse(QuizLogic.passed(3))
    }

    @Test
    fun `recently asked questions are avoided`() {
        val pool = (1..10).map { choice(it) }
        val recent = (1..8).toSet()
        val round = QuizLogic.drawRound(pool, 2, null, recent, emptyList(), Random(42))
        assertTrue(round.none { it.id in recent })
    }

    @Test
    fun `recency falls back when the fresh pool is too small`() {
        val pool = (1..5).map { choice(it) }
        val recent = (1..5).toSet()
        val round = QuizLogic.drawRound(pool, 5, null, recent, emptyList(), Random(42))
        assertEquals(5, round.size)
    }

    @Test
    fun `missed questions are injected back into the round`() {
        val pool = (1..20).map { choice(it) }
        val round = QuizLogic.drawRound(pool, 5, null, emptySet(), listOf(3, 7), Random(42))
        assertTrue(round.any { it.id == 3 })
        assertTrue(round.any { it.id == 7 })
    }

    @Test
    fun `level filtering draws only that level`() {
        val pool = (1..10).map { choice(it, "A1") } + (11..20).map { choice(it, "A2") }
        val round = QuizLogic.drawRound(pool, 5, "A2", emptySet(), emptyList(), Random(42))
        assertTrue(round.all { it.level == "A2" })
    }

    @Test
    fun `shuffling keeps the correct answer mapped`() {
        val q = choice(1)
        val shuffled = QuizLogic.shuffledQuestion(q, Random(7))
        assertEquals(q.options[q.answerIndex], shuffled.options[shuffled.answerIndex])
    }

    @Test
    fun `order questions keep their answer words and shuffle the pool`() {
        // Regression: the bank JSON stores order questions under "words" with
        // no "options"; shuffling options used to yield an empty word pool,
        // which is the missing-chips bug seen on device.
        val q = order(1)
        val shuffled = QuizLogic.shuffledQuestion(q, Random(7))
        assertEquals(listOf("w1", "w2", "w3"), shuffled.answerWords)
        assertTrue(shuffled.options.isNotEmpty())
        assertEquals(setOf("w1", "w2", "w3"), shuffled.options.toSet())
    }

    @Test
    fun `unanswerable questions are rejected`() {
        assertFalse(QuizLogic.isAnswerable(choice(1).copy(prompt = " ")))
        assertFalse(QuizLogic.isAnswerable(choice(1).copy(options = emptyList())))
        assertFalse(QuizLogic.isAnswerable(choice(1).copy(options = listOf("only"))))
        assertFalse(QuizLogic.isAnswerable(choice(1).copy(answerIndex = 9)))
        assertFalse(QuizLogic.isAnswerable(choice(1).copy(answerIndex = -1)))
        assertFalse(QuizLogic.isAnswerable(order(1).copy(answerWords = listOf("only"))))
        assertFalse(QuizLogic.isAnswerable(order(1).copy(answerWords = emptyList())))
        assertTrue(QuizLogic.isAnswerable(choice(1)))
        assertTrue(QuizLogic.isAnswerable(order(1)))
    }

    @Test
    fun `difficulty spread mixes buckets`() {
        val pool = (1..10).map { choice(it, difficulty = 1) } +
            (11..20).map { choice(it, difficulty = 2) } +
            (21..30).map { choice(it, difficulty = 3) }
        val picked = QuizLogic.pickSpread(pool, 6, Random(42))
        val buckets = picked.map { it.difficulty }.toSet()
        assertTrue(buckets.size > 1)
    }
}
