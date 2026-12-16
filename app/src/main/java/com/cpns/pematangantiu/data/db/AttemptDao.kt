package com.cpns.pematangantiu.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
abstract class AttemptDao {
    @Insert
    protected abstract suspend fun insertAttempt(attempt: AttemptEntity): Long

    @Insert
    protected abstract suspend fun insertAnswers(answers: List<AnswerEntity>)

    @Transaction
    open suspend fun insertFull(attempt: AttemptEntity, answers: List<AnswerEntity>): Long {
        val id = insertAttempt(attempt)
        insertAnswers(answers.map { it.copy(attemptId = id) })
        return id
    }

    @Query("SELECT * FROM attempts ORDER BY finishedAt DESC")
    abstract fun observeAll(): Flow<List<AttemptEntity>>

    @Query("SELECT * FROM attempts WHERE id = :id")
    abstract suspend fun getAttempt(id: Long): AttemptEntity?

    @Query("SELECT * FROM attempt_answers WHERE attemptId = :id ORDER BY questionIndex")
    abstract suspend fun getAnswers(id: Long): List<AnswerEntity>

    @Query("SELECT * FROM attempts WHERE packageId = :packageId AND testType = :testType ORDER BY finishedAt DESC LIMIT 1")
    abstract suspend fun lastAttempt(packageId: Int, testType: String): AttemptEntity?

    @Query("DELETE FROM attempts WHERE id = :id")
    abstract suspend fun delete(id: Long)
}
