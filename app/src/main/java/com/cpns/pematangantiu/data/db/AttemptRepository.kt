package com.cpns.pematangantiu.data.db

import com.cpns.pematangantiu.data.ExamRules
import com.cpns.pematangantiu.data.questions.Question

class AttemptRepository(private val dao: AttemptDao) {
    fun observeAttempts() = dao.observeAll()
    suspend fun attempt(id: Long) = dao.getAttempt(id)
    suspend fun answers(id: Long) = dao.getAnswers(id)
    suspend fun delete(id: Long) = dao.delete(id)

    suspend fun save(
        packageId: Int,
        questions: List<Question>,
        selected: List<Int?>,
        timeSpentMs: List<Long>,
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
        )
        return dao.insertFull(attempt, answers)
    }
}
