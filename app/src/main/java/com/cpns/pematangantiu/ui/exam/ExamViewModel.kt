package com.cpns.pematangantiu.ui.exam

import android.os.SystemClock
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cpns.pematangantiu.data.ExamRules
import com.cpns.pematangantiu.data.OptionShuffler
import com.cpns.pematangantiu.data.db.AttemptRepository
import com.cpns.pematangantiu.data.questions.QuestionBank
import kotlinx.coroutines.launch

class ExamViewModel(val packageId: Int, private val repo: AttemptRepository) : ViewModel() {
    val questions = QuestionBank.packageQuestions(packageId)
    val timeLimitMs = ExamRules.TIU_TIME_LIMIT_MS

    private val startedAtWall = System.currentTimeMillis()
    private val startedAtClock = SystemClock.elapsedRealtime()
    private var enteredAt = startedAtClock
    private val timeSpent = LongArray(questions.size)

    var currentIndex by mutableIntStateOf(0)
        private set
    val answers = mutableStateListOf<Int?>().apply { repeat(questions.size) { add(null) } }

    /** Urutan tampil pilihan per soal; null sampai selesai disiapkan (sekejap saat mulai). */
    var optionOrders by mutableStateOf<List<List<Int>>?>(null)
        private set

    init {
        viewModelScope.launch {
            val previous = repo.previousCorrectPositions(packageId)
            optionOrders = OptionShuffler.orders(questions.map { it.correctIndex }, 5, previous)
        }
    }

    var timeUpAcknowledged by mutableStateOf(false)
    var finishedAttemptId by mutableStateOf<Long?>(null)
        private set
    private var saving = false

    fun elapsedMs(): Long = SystemClock.elapsedRealtime() - startedAtClock

    /** @param option indeks pilihan asli (bukan posisi tampil). */
    fun select(option: Int) {
        answers[currentIndex] = option
    }

    fun clearAnswer() {
        answers[currentIndex] = null
    }

    fun goTo(index: Int) {
        if (index !in questions.indices || index == currentIndex) return
        accumulate()
        currentIndex = index
    }

    fun next() = goTo(currentIndex + 1)
    fun previous() = goTo(currentIndex - 1)

    private fun accumulate() {
        val now = SystemClock.elapsedRealtime()
        timeSpent[currentIndex] += now - enteredAt
        enteredAt = now
    }

    fun submit() {
        val orders = optionOrders ?: return
        if (saving) return
        saving = true
        accumulate()
        val duration = elapsedMs()
        viewModelScope.launch {
            finishedAttemptId = repo.save(
                packageId = packageId,
                questions = questions,
                selected = answers.toList(),
                timeSpentMs = timeSpent.toList(),
                optionOrders = orders,
                startedAt = startedAtWall,
                finishedAt = System.currentTimeMillis(),
                durationMs = duration,
            )
        }
    }
}
