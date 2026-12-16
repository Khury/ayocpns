package com.cpns.pematangantiu.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.cpns.pematangantiu.data.TargetStore
import com.cpns.pematangantiu.data.TestType
import com.cpns.pematangantiu.data.db.AttemptEntity
import com.cpns.pematangantiu.data.db.AttemptRepository
import com.cpns.pematangantiu.ui.components.ScoreChart
import com.cpns.pematangantiu.ui.components.ThemeMenuButton
import com.cpns.pematangantiu.ui.components.formatClock
import com.cpns.pematangantiu.ui.components.formatDuration
import com.cpns.pematangantiu.ui.theme.CorrectGreen

/** Urutan menu: SKD utuh, TWK, TIU (pematangan & sebenarnya), TKP. */
private val SECTIONS: List<Pair<String, List<TestType>>> = listOf(
    "SKD utuh" to listOf(TestType.SKD),
    "TWK" to listOf(TestType.TWK),
    "TIU" to listOf(TestType.TIU_MATANG, TestType.TIU_REAL),
    "TKP" to listOf(TestType.TKP),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    repo: AttemptRepository,
    targets: TargetStore,
    onOpen: (TestType) -> Unit,
    onHistory: () -> Unit,
) {
    val attempts by remember { repo.observeAttempts() }.collectAsState(initial = emptyList())
    var notBuilt by remember { mutableStateOf<TestType?>(null) }
    var editing by remember { mutableStateOf<TestType?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Latihan SKD CPNS") },
                actions = {
                    ThemeMenuButton()
                    IconButton(onClick = onHistory) { Icon(Icons.Default.History, "Riwayat") }
                },
            )
        },
    ) { pad ->
        LazyColumn(
            Modifier.padding(pad).fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { PassingGradeCard() }
            SECTIONS.forEach { (header, types) ->
                item {
                    Text(header, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
                }
                items(types) { type ->
                    val mine = attempts.filter { it.testType == type.name }.sortedBy { it.finishedAt }
                    TestCard(
                        type = type,
                        attempts = mine,
                        target = targets.target(type),
                        onEditTarget = { editing = type },
                        onOpen = { if (type.built) onOpen(type) else notBuilt = type },
                    )
                }
            }
        }
    }

    notBuilt?.let { t ->
        AlertDialog(
            onDismissRequest = { notBuilt = null },
            icon = { Icon(Icons.Default.Lock, null) },
            title = { Text("Fitur belum dibangun") },
            text = { Text("Tes ${t.title} belum tersedia di versi ini. Untuk sekarang, silakan latihan di Pematangan TIU.") },
            confirmButton = { TextButton(onClick = { notBuilt = null }) { Text("Mengerti") } },
        )
    }

    editing?.let { t ->
        TargetDialog(
            type = t,
            current = targets.target(t),
            onDismiss = { editing = null },
            onSave = { targets.set(t, it); editing = null },
        )
    }
}

@Composable
private fun PassingGradeCard() {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Passing grade SKD 2026", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                listOf(TestType.TWK, TestType.TIU_REAL, TestType.TKP).forEach { t ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(if (t == TestType.TIU_REAL) "TIU" else t.title, style = MaterialTheme.typography.labelLarge)
                        Text("${t.passingGrade}", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text("dari ${t.maxScore} · ${t.questionCount} soal", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            Text(
                "110 soal dalam 100 menit, nilai maksimal 550. Harus lolos ketiga ambang batas. Formasi umum, KepmenPANRB No. 674 Tahun 2026.",
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
private fun TestCard(
    type: TestType,
    attempts: List<AttemptEntity>,
    target: Int?,
    onEditTarget: () -> Unit,
    onOpen: () -> Unit,
) {
    val last = attempts.lastOrNull()
    val best = attempts.maxByOrNull { it.score }
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(type.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                if (!type.built) {
                    AssistChip(onClick = onOpen, label = { Text("Belum tersedia") }, leadingIcon = { Icon(Icons.Default.Lock, null, Modifier.size(16.dp)) })
                }
            }
            Text(type.description, style = MaterialTheme.typography.bodySmall)
            Text("${type.questionCount} soal · ${formatClock(type.timeLimitMs)} · maks ${type.maxScore}", style = MaterialTheme.typography.bodySmall)
            Text(type.passingNote, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    if (target != null) "Target Anda: $target" else "Target belum diatur",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.tertiary,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = onEditTarget) {
                    Icon(Icons.Default.Edit, null, Modifier.size(16.dp))
                    Spacer(Modifier.size(4.dp))
                    Text(if (target != null) "Ubah" else "Atur target")
                }
            }

            if (last != null && best != null) {
                HorizontalDivider()
                Text(
                    "Terakhir ${last.score} (${formatDuration(last.durationMs)}) · Terbaik ${best.score} · ${attempts.size}× dikerjakan",
                    style = MaterialTheme.typography.bodySmall,
                )
                val pg = type.passingGrade
                if (pg != null) {
                    val passed = attempts.count { it.score >= pg }
                    Text("Lolos passing grade $passed dari ${attempts.size} percobaan", style = MaterialTheme.typography.bodySmall, color = if (passed > 0) CorrectGreen else MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (target != null) {
                    val gap = target - best.score
                    Text(
                        if (gap <= 0) "Target tercapai" else "Kurang $gap poin dari target (${(gap + 4) / 5} soal lagi)",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (gap <= 0) CorrectGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                ScoreChart(
                    scores = attempts.takeLast(10).map { it.score },
                    maxScore = type.maxScore,
                    passingGrade = pg,
                    target = target,
                    modifier = Modifier.padding(top = 4.dp),
                )
            } else if (type.built) {
                Text("Belum ada percobaan. Grafik nilai muncul setelah tes pertama.", style = MaterialTheme.typography.bodySmall)
            }

            if (type.built) {
                Button(onClick = onOpen, modifier = Modifier.fillMaxWidth()) { Text("Pilih paket") }
            } else {
                OutlinedButton(onClick = onOpen, modifier = Modifier.fillMaxWidth()) { Text("Mulai") }
            }
        }
    }
}

@Composable
private fun TargetDialog(type: TestType, current: Int?, onDismiss: () -> Unit, onSave: (Int?) -> Unit) {
    var text by remember { mutableStateOf(current?.toString() ?: "") }
    val value = text.toIntOrNull()
    val valid = text.isBlank() || (value != null && value in 0..type.maxScore)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Target nilai ${type.title}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Nilai 0 sampai ${type.maxScore}. ${type.passingNote}. Kosongkan untuk menghapus target.", style = MaterialTheme.typography.bodySmall)
                OutlinedTextField(
                    value = text,
                    onValueChange = { s -> text = s.filter { it.isDigit() }.take(3) },
                    singleLine = true,
                    isError = !valid,
                    label = { Text("Target") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
            }
        },
        confirmButton = { TextButton(onClick = { onSave(value) }, enabled = valid) { Text("Simpan") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } },
    )
}
