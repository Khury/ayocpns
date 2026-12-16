package com.cpns.pematangantiu.ui.review

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cpns.pematangantiu.data.db.AnswerEntity
import com.cpns.pematangantiu.data.questions.Question
import com.cpns.pematangantiu.ui.components.OptionBody
import com.cpns.pematangantiu.ui.components.QuestionPrompt
import com.cpns.pematangantiu.ui.components.formatDuration
import com.cpns.pematangantiu.ui.components.optionLetter
import com.cpns.pematangantiu.ui.result.AttemptViewModel
import com.cpns.pematangantiu.ui.theme.CorrectGreen
import com.cpns.pematangantiu.ui.theme.WarnAmber
import com.cpns.pematangantiu.ui.theme.WrongRed

private enum class Filter(val label: String) { ALL("Semua"), WRONG("Salah"), EMPTY("Kosong"), RIGHT("Benar") }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewScreen(vm: AttemptViewModel, onBack: () -> Unit) {
    var filter by rememberSaveable { mutableStateOf(Filter.ALL) }
    val d = vm.detail
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (d != null) "Review Paket ${d.attempt.packageId}" else "Review") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Kembali") } },
            )
        },
    ) { pad ->
        if (d == null) {
            Box(Modifier.padding(pad).fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            return@Scaffold
        }
        val shown = d.items.withIndex().filter { (_, it) ->
            val a = it.second
            when (filter) {
                Filter.ALL -> true
                Filter.WRONG -> a.selectedIndex != null && !a.isCorrect
                Filter.EMPTY -> a.selectedIndex == null
                Filter.RIGHT -> a.isCorrect
            }
        }
        LazyColumn(
            Modifier.padding(pad).fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(Filter.entries) { f ->
                        FilterChip(selected = filter == f, onClick = { filter = f }, label = { Text(f.label) })
                    }
                }
            }
            if (shown.isEmpty()) item { Text("Tidak ada soal pada filter ini.") }
            items(shown, key = { it.index }) { (i, pair) -> ReviewCard(i, pair.first, pair.second) }
        }
    }
}

@Composable
private fun ReviewCard(index: Int, q: Question, a: AnswerEntity) {
    val status = when {
        a.selectedIndex == null -> "Tidak dijawab" to WarnAmber
        a.isCorrect -> "Benar" to CorrectGreen
        else -> "Salah" to WrongRed
    }
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Soal ${index + 1} · ${q.category.label}", fontWeight = FontWeight.Bold)
                Text(status.first, color = status.second, fontWeight = FontWeight.Bold)
            }
            QuestionPrompt(q)
            q.options.forEachIndexed { i, opt ->
                val isSelected = a.selectedIndex == i
                val isCorrect = q.correctIndex == i
                // Jawaban benar hanya disorot kalau jawaban kita salah atau kosong.
                val highlightCorrect = isCorrect && !a.isCorrect
                val borderColor: Color? = when {
                    isSelected && a.isCorrect -> CorrectGreen
                    isSelected -> WrongRed
                    highlightCorrect -> CorrectGreen
                    else -> null
                }
                OutlinedCard(
                    Modifier.fillMaxWidth(),
                    border = BorderStroke(if (borderColor != null) 2.dp else 1.dp, borderColor ?: MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(Modifier.padding(12.dp)) {
                        OptionBody(i, opt)
                        when {
                            isSelected && a.isCorrect -> Text("Jawaban Anda (benar)", color = CorrectGreen, style = MaterialTheme.typography.labelMedium)
                            isSelected -> Text("Jawaban Anda", color = WrongRed, style = MaterialTheme.typography.labelMedium)
                            highlightCorrect -> Text("Jawaban benar", color = CorrectGreen, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
            val summary = buildString {
                append("Jawaban Anda: ").append(a.selectedIndex?.let { optionLetter(it) } ?: "-")
                if (!a.isCorrect) append(" · Jawaban benar: ").append(optionLetter(q.correctIndex))
                append(" · Waktu: ").append(formatDuration(a.timeSpentMs))
            }
            Text(summary, style = MaterialTheme.typography.bodySmall)
            Text("Konsep: ${q.concept}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Text(q.explanation, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
