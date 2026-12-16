package com.cpns.pematangantiu.ui.result

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cpns.pematangantiu.data.ExamRules
import com.cpns.pematangantiu.data.questions.Category
import com.cpns.pematangantiu.ui.components.formatDate
import com.cpns.pematangantiu.ui.components.formatDuration
import com.cpns.pematangantiu.ui.theme.CorrectGreen
import com.cpns.pematangantiu.ui.theme.WrongRed

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultScreen(vm: AttemptViewModel, onReview: () -> Unit, onRetry: (Int) -> Unit, onHome: () -> Unit) {
    val d = vm.detail
    Scaffold(topBar = { TopAppBar(title = { Text("Hasil Tes") }) }) { pad ->
        if (d == null) {
            Box(Modifier.padding(pad).fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            return@Scaffold
        }
        val a = d.attempt
        Column(
            Modifier.padding(pad).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Paket ${a.packageId} · ${formatDate(a.finishedAt)}", style = MaterialTheme.typography.bodySmall)
                    Text(
                        "${a.score} / ${a.totalQuestions * ExamRules.POINTS_PER_CORRECT}",
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text("Benar ${a.correctCount} · Salah ${a.wrongCount} · Kosong ${a.unansweredCount}")
                    HorizontalDivider(Modifier.padding(vertical = 6.dp))
                    Text("Lama pengerjaan: ${formatDuration(a.durationMs)}")
                    Text("Batas waktu TIU: ${formatDuration(a.timeLimitMs)}")
                    if (a.overtimeMs > 0) {
                        Text("Melebihi batas ${formatDuration(a.overtimeMs)}", color = WrongRed, fontWeight = FontWeight.SemiBold)
                    } else {
                        Text("Selesai dalam batas waktu, sisa ${formatDuration(a.timeLimitMs - a.durationMs)}", color = CorrectGreen, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            Text("Per konsep", style = MaterialTheme.typography.titleMedium)
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Category.entries.forEach { cat ->
                        val items = d.items.filter { it.question.category == cat }
                        if (items.isEmpty()) return@forEach
                        val correct = items.count { it.answer.isCorrect }
                        val avg = items.sumOf { it.answer.timeSpentMs } / items.size
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(cat.label, fontWeight = FontWeight.SemiBold)
                            Text("$correct/${items.size} benar · rata-rata ${formatDuration(avg)}/soal")
                        }
                    }
                }
            }

            Button(onClick = onReview, modifier = Modifier.fillMaxWidth()) { Text("Review jawaban") }
            OutlinedButton(onClick = { onRetry(a.packageId) }, modifier = Modifier.fillMaxWidth()) { Text("Ulangi paket ini") }
            OutlinedButton(onClick = onHome, modifier = Modifier.fillMaxWidth()) { Text("Kembali ke beranda") }
        }
    }
}
