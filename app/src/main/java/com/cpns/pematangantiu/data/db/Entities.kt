package com.cpns.pematangantiu.data.db

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "attempts")
data class AttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val packageId: Int,
    val startedAt: Long,
    val finishedAt: Long,
    /** Lama pengerjaan sebenarnya, termasuk waktu setelah batas habis. */
    val durationMs: Long,
    val timeLimitMs: Long,
    val correctCount: Int,
    val wrongCount: Int,
    val unansweredCount: Int,
    val totalQuestions: Int,
    val score: Int,
) {
    val overtimeMs: Long get() = (durationMs - timeLimitMs).coerceAtLeast(0)
}

@Entity(
    tableName = "attempt_answers",
    primaryKeys = ["attemptId", "questionIndex"],
    foreignKeys = [
        ForeignKey(
            entity = AttemptEntity::class,
            parentColumns = ["id"],
            childColumns = ["attemptId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("attemptId")],
)
data class AnswerEntity(
    val attemptId: Long,
    val questionIndex: Int,
    val questionId: String,
    val selectedIndex: Int?,
    val correctIndex: Int,
    val isCorrect: Boolean,
    /** Total waktu yang dihabiskan di soal ini (termasuk saat dibuka kembali). */
    val timeSpentMs: Long,
)
