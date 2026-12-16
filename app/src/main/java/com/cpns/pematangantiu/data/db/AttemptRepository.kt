package com.cpns.pematangantiu.data.db

import com.cpns.pematangantiu.data.ExamRules
import com.cpns.pematangantiu.data.OptionShuffler
import com.cpns.pematangantiu.data.TestType
import com.cpns.pematangantiu.data.questions.Question

class AttemptRepository(private val dao: AttemptDao) {
    fun observeAttempts() = dao.observeAll()
    suspend fun attempt(id: Long) = dao.getAttempt(id)
    suspend fun answers(id: Long) = dao.getAnswers(id)
    suspend fun delete(id: Long) = dao.delete(id)

    /** Posisi tampil jawaban benar pada percobaan terakhir paket ini, per soal. */
    suspend fun previousCorrectPositions(packageId: Int): List<Int?>? {
        val last = dao.lastAttempt(packageId, TestType.TIU_MATANG.name) ?: return null
        return dao.getAnswers(last.id).sortedBy { it.questionIndex }.map { a ->
            OptionShuffler.decode(a.optionOrder, 5).indexOf(a.correctIndex).takeIf { it >= 0 }
        }
    }

    suspend fun save(
        packageId: Int,
        questions: List<Question>,
        selected: List<Int?>,
        timeSpentMs: List<Long>,
        optionOrders: List<List<Int>>,
        startedAt: Long,
        finishedAt: Long,
        durationMs: Long,
    ): Long {
        val answers = questions.mapIndexed { i, q ->
            AnswerEntity(
                attemptId = 0,
                questionIndex = i,
                questionId = q.id,
                selectedIndex = selected[i],
                correctIndex = q.correctIndex,
                isCorrect = selected[i] == q.correctIndex,
                timeSpentMs = timeSpentMs[i],
                optionOrder = OptionShuffler.encode(optionOrders[i]),
            )
        }
        val correct = answers.count { it.isCorrect }
        val unanswered = answers.count { it.selectedIndex == null }
        val attempt = AttemptEntity(
            packageId = packageId,
            startedAt = startedAt,
            finishedAt = finishedAt,
            durationMs = durationMs,
            timeLimitMs = ExamRules.TIU_TIME_LIMIT_MS,
            correctCount = correct,
            wrongCount = questions.size - correct - unanswered,
            unansweredCount = unanswered,
            totalQuestions = questions.size,
            score = correct * ExamRules.POINTS_PER_CORRECT,
            testType = TestType.TIU_MATANG.name,
        )
        return dao.insertFull(attempt, answers)
    }
}
