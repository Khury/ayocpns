package com.cpns.pematangantiu.ui.result

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cpns.pematangantiu.data.OptionShuffler
import com.cpns.pematangantiu.data.db.AnswerEntity
import com.cpns.pematangantiu.data.db.AttemptEntity
import com.cpns.pematangantiu.data.db.AttemptRepository
import com.cpns.pematangantiu.data.questions.Question
import com.cpns.pematangantiu.data.questions.QuestionBank
import kotlinx.coroutines.launch

data class ReviewItem(val question: Question, val answer: AnswerEntity, val order: List<Int>)

data class AttemptDetail(
    val attempt: AttemptEntity,
    val items: List<ReviewItem>,
)

class AttemptViewModel(attemptId: Long, repo: AttemptRepository) : ViewModel() {
    var detail by mutableStateOf<AttemptDetail?>(null)
        private set

    init {
        viewModelScope.launch {
            val attempt = repo.attempt(attemptId) ?: return@launch
            val questions = QuestionBank.packageQuestions(attempt.packageId)
            val answers = repo.answers(attemptId)
            detail = AttemptDetail(attempt, answers.mapNotNull { a ->
                questions.getOrNull(a.questionIndex)?.let { q -> ReviewItem(q, a, OptionShuffler.decode(a.optionOrder, q.options.size)) }
            })
        }
    }
}
