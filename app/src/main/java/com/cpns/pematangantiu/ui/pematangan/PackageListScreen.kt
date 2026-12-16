package com.cpns.pematangantiu.ui.pematangan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cpns.pematangantiu.data.ExamRules
import com.cpns.pematangantiu.data.db.AttemptRepository
import com.cpns.pematangantiu.data.questions.QuestionBank
import com.cpns.pematangantiu.ui.components.ThemeMenuButton
import com.cpns.pematangantiu.ui.components.formatClock
import com.cpns.pematangantiu.ui.components.formatDuration

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PackageListScreen(repo: AttemptRepository, onStart: (Int) -> Unit, onBack: () -> Unit) {
    val attempts by remember { repo.observeAttempts() }.collectAsState(initial = emptyList())
    val maxScore = ExamRules.TIU_QUESTION_COUNT * ExamRules.POINTS_PER_CORRECT
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pematangan TIU") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Kembali") } },
                actions = { ThemeMenuButton() },
            )
        },
    ) { pad ->
        LazyColumn(
            Modifier.padding(pad).fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Text(
                    "Soal konsep yang bisa dijawab tanpa coretan: persen ↔ pecahan, angka hafalan, silogisme dasar, dan figural. " +
                        "Tiap paket ${ExamRules.TIU_QUESTION_COUNT} soal, batas waktu ${formatClock(ExamRules.TIU_TIME_LIMIT_MS)} (waktu SKD 100 menit ÷ 3). " +
                        "Setelah waktu habis Anda tetap bisa melanjutkan. Urutan pilihan jawaban diacak setiap kali paket dikerjakan.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            items((1..QuestionBank.PACKAGE_COUNT).toList()) { p ->
                val mine = attempts.filter { it.packageId == p }
                val last = mine.maxByOrNull { it.finishedAt }
                val best = mine.maxByOrNull { it.score }
                Card(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Paket $p", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            if (last == null) {
                                Text("Belum dikerjakan", style = MaterialTheme.typography.bodySmall)
                            } else {
                                Text("Terakhir: ${last.score}/$maxScore dalam ${formatDuration(last.durationMs)}", style = MaterialTheme.typography.bodySmall)
                                Text("Terbaik: ${best!!.score}/$maxScore · ${mine.size}× dikerjakan", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        Button(onClick = { onStart(p) }) { Text(if (last == null) "Mulai" else "Ulangi") }
                    }
                }
            }
        }
    }
}
