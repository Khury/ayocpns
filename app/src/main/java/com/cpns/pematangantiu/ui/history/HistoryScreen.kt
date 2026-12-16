package com.cpns.pematangantiu.ui.history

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
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cpns.pematangantiu.data.db.AttemptRepository
import com.cpns.pematangantiu.ui.components.formatDate
import com.cpns.pematangantiu.ui.components.formatDuration
import com.cpns.pematangantiu.ui.theme.WrongRed

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(repo: AttemptRepository, onOpen: (Long) -> Unit, onBack: () -> Unit) {
    val attempts by remember { repo.observeAttempts() }.collectAsState(initial = emptyList())
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Riwayat") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Kembali") } },
            )
        },
    ) { pad ->
        LazyColumn(
            Modifier.padding(pad).fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (attempts.isEmpty()) item { Text("Belum ada tes yang dikerjakan.") }
            items(attempts, key = { it.id }) { a ->
                Card(onClick = { onOpen(a.id) }, modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Pematangan TIU · Paket ${a.packageId}", fontWeight = FontWeight.Bold)
                            Text("${a.score}/${a.totalQuestions * 5}", fontWeight = FontWeight.Bold)
                        }
                        Text(formatDate(a.finishedAt), style = MaterialTheme.typography.bodySmall)
                        Text("Benar ${a.correctCount} · Salah ${a.wrongCount} · Kosong ${a.unansweredCount}", style = MaterialTheme.typography.bodySmall)
                        Text("Lama: ${formatDuration(a.durationMs)}", style = MaterialTheme.typography.bodySmall)
                        if (a.overtimeMs > 0) Text("Lewat batas ${formatDuration(a.overtimeMs)}", color = WrongRed, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}
