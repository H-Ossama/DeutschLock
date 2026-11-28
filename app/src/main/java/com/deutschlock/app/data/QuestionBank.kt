package com.deutschlock.app.data

import android.content.Context
import org.json.JSONObject

data class Question(
    val id: Int,
    val type: String,
    val level: String,
    val difficulty: Int,
    val prompt: String,
    val options: List<String>,
    val answerIndex: Int,
    val answerWords: List<String>,
) {
    companion object {
        const val TYPE_CHOICE = "choice"
        const val TYPE_BLANK = "blank"
        const val TYPE_ORDER = "order"
    }
}

/**
 * Loads the bundled A1/A2 question bank from assets. Round building
 * (level filter, recency exclusion, difficulty spread, shuffling, spaced
 * repetition) lives in [QuizLogic] so it stays unit-testable.
 */
class QuestionBank(private val context: Context) {

    fun all(): List<Question> {
        val text = context.assets.open("quiz_questions.json").bufferedReader().use { it.readText() }
        val root = JSONObject(text)
        val array = root.getJSONArray("questions")
        val all = mutableListOf<Question>()
        for (i in 0 until array.length()) {
            val q = array.getJSONObject(i)
            val options = q.optJSONArray("options")
            val words = q.optJSONArray("words")
            all.add(
                Question(
                    id = q.getInt("id"),
                    type = q.optString("type", Question.TYPE_CHOICE),
                    level = q.optString("level", "A1"),
                    difficulty = q.optInt("d", 2),
                    prompt = q.getString("prompt"),
                    options = options?.let { o -> List(o.length()) { o.getString(it) } } ?: emptyList(),
                    answerIndex = q.optInt("answer", -1),
                    answerWords = words?.let { w -> List(w.length()) { w.getString(it) } } ?: emptyList(),
                ),
            )
        }
        // Never present a question the user cannot answer (missing options,
        // bad answer index, too few order words). One malformed bank entry
        // must not dead-end a quiz round.
        return all.filter(QuizLogic::isAnswerable)
    }

    fun draw(
        count: Int = QUESTIONS_PER_ROUND,
        level: String? = null,
        recentIds: Set<Int> = emptySet(),
        dueWrongIds: List<Int> = emptyList(),
    ): List<Question> = QuizLogic.drawRound(all(), count, level, recentIds, dueWrongIds)

    companion object {
        const val QUESTIONS_PER_ROUND = 5
        const val PASSING_SCORE = 4
    }
}
