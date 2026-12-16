package com.cpns.pematangantiu.ui.exam

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cpns.pematangantiu.ui.components.OptionBody
import com.cpns.pematangantiu.ui.components.QuestionBox
import com.cpns.pematangantiu.ui.components.ThemeMenuButton
import com.cpns.pematangantiu.ui.theme.LocalStatusColors
import com.cpns.pematangantiu.ui.components.formatClock
import com.cpns.pematangantiu.ui.theme.WrongRed
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ExamScreen(vm: ExamViewModel, onFinished: (Long) -> Unit, onExit: () -> Unit) {
    var elapsed by remember { mutableLongStateOf(vm.elapsedMs()) }
    LaunchedEffect(Unit) {
        while (true) {
            elapsed = vm.elapsedMs()
            delay(250)
        }
    }
    LaunchedEffect(vm.finishedAttemptId) { vm.finishedAttemptId?.let(onFinished) }

    val remaining = vm.timeLimitMs - elapsed
    val timeUp = remaining <= 0
    var showSubmit by remember { mutableStateOf(false) }
    var showExit by remember { mutableStateOf(false) }
    var showGrid by remember { mutableStateOf(false) }

    BackHandler { showExit = true }

    val q = vm.questions[vm.currentIndex]
    val answeredCount = vm.answers.count { it != null }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Paket ${vm.packageId} · Soal ${vm.currentIndex + 1}/${vm.questions.size}", style = MaterialTheme.typography.titleMedium)
                        Text("Terjawab $answeredCount dari ${vm.questions.size}", style = MaterialTheme.typography.bodySmall)
                    }
                },
                actions = {
                    TimerChip(remaining, timeUp)
                    ThemeMenuButton()
                    IconButton(onClick = { showGrid = true }) { Icon(Icons.Default.GridView, "Daftar soal") }
                },
            )
        },
        bottomBar = {
            Row(
                Modifier.fillMaxWidth().padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(onClick = vm::previous, enabled = vm.currentIndex > 0, modifier = Modifier.weight(1f)) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, null)
                    Text("Sebelumnya")
                }
                if (vm.currentIndex < vm.questions.size - 1) {
                    Button(onClick = vm::next, modifier = Modifier.weight(1f)) {
                        Text(if (vm.answers[vm.currentIndex] == null) "Lewati" else "Berikutnya")
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, null)
                    }
                } else {
                    Button(onClick = { showSubmit = true }, modifier = Modifier.weight(1f)) { Text("Selesai") }
                }
            }
        },
    ) { pad ->
        Column(
            Modifier.padding(pad).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (timeUp) {
                Text(
                    "Waktu TIU sudah habis (lewat ${formatClock(-remaining)}). Anda tetap bisa melanjutkan.",
                    color = WrongRed,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            val stripState = rememberLazyListState()
            LaunchedEffect(vm.currentIndex) { stripState.animateScrollToItem((vm.currentIndex - 3).coerceAtLeast(0)) }
            LazyRow(state = stripState, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(vm.questions.size) { i ->
                    NumberCell(i + 1, vm.answers[i] != null, i == vm.currentIndex, 36.dp) { vm.goTo(i) }
                }
            }
            QuestionBox(vm.currentIndex + 1, q)
            Text("Pilih jawaban:", style = MaterialTheme.typography.labelLarge)
            val order = vm.optionOrders?.get(vm.currentIndex) ?: q.options.indices.toList()
            order.forEachIndexed { pos, i ->
                val opt = q.options[i]
                val selected = vm.answers[vm.currentIndex] == i
                OutlinedCard(
                    onClick = { vm.select(i) },
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Box(
                        Modifier.fillMaxWidth()
                            .background(if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface)
                            .padding(14.dp),
                    ) { OptionBody(pos, opt) }
                }
            }
            if (vm.answers[vm.currentIndex] != null) {
                TextButton(onClick = vm::clearAnswer) { Text("Hapus jawaban") }
            }
            Spacer(Modifier.size(8.dp))
            OutlinedButton(onClick = { showSubmit = true }, modifier = Modifier.align(Alignment.End)) { Text("Selesai & kumpulkan") }
        }
    }

    if (timeUp && !vm.timeUpAcknowledged) {
        AlertDialog(
            onDismissRequest = { vm.timeUpAcknowledged = true },
            title = { Text("Waktu habis") },
            text = { Text("Batas waktu TIU ${formatClock(vm.timeLimitMs)} sudah lewat. Anda boleh tetap melanjutkan; lama pengerjaan tetap dicatat.") },
            confirmButton = { TextButton(onClick = { vm.timeUpAcknowledged = true }) { Text("Lanjutkan") } },
            dismissButton = { TextButton(onClick = { vm.timeUpAcknowledged = true; showSubmit = true }) { Text("Selesai") } },
        )
    }

    if (showSubmit) {
        val empty = vm.questions.size - answeredCount
        AlertDialog(
            onDismissRequest = { showSubmit = false },
            title = { Text("Kumpulkan jawaban?") },
            text = { Text(if (empty > 0) "Masih ada $empty soal yang belum dijawab." else "Semua soal sudah dijawab.") },
            confirmButton = { TextButton(onClick = { showSubmit = false; vm.submit() }) { Text("Kumpulkan") } },
            dismissButton = { TextButton(onClick = { showSubmit = false }) { Text("Kembali") } },
        )
    }

    if (showExit) {
        AlertDialog(
            onDismissRequest = { showExit = false },
            title = { Text("Keluar dari tes?") },
            text = { Text("Jawaban pada percobaan ini tidak akan disimpan.") },
            confirmButton = { TextButton(onClick = { showExit = false; onExit() }) { Text("Keluar") } },
            dismissButton = { TextButton(onClick = { showExit = false }) { Text("Lanjut mengerjakan") } },
        )
    }

    if (showGrid) {
        ModalBottomSheet(onDismissRequest = { showGrid = false }) {
            Column(Modifier.padding(16.dp)) {
                Text("Navigasi soal", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.size(12.dp))
                val status = LocalStatusColors.current
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    vm.questions.indices.forEach { i ->
                        val answered = vm.answers[i] != null
                        val current = i == vm.currentIndex
                        NumberCell(i + 1, answered, current, 44.dp) { vm.goTo(i); showGrid = false }
                    }
                }
                Spacer(Modifier.size(16.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LegendItem("Sudah dijawab ($answeredCount)") {
                        Modifier.background(status.answered, RoundedCornerShape(4.dp))
                    }
                    LegendItem("Belum (${vm.questions.size - answeredCount})") {
                        Modifier.background(status.unanswered, RoundedCornerShape(4.dp))
                    }
                    LegendItem("Soal aktif") {
                        Modifier.border(3.dp, status.current, RoundedCornerShape(4.dp))
                    }
                }
                Spacer(Modifier.size(24.dp))
            }
        }
    }
}

@Composable
private fun NumberCell(number: Int, answered: Boolean, current: Boolean, size: androidx.compose.ui.unit.Dp, onClick: () -> Unit) {
    val status = LocalStatusColors.current
    Box(
        Modifier.size(size)
            .background(if (answered) status.answered else status.unanswered, RoundedCornerShape(8.dp))
            .then(if (current) Modifier.border(3.dp, status.current, RoundedCornerShape(8.dp)) else Modifier)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            "$number",
            fontWeight = FontWeight.Bold,
            color = if (answered) status.onAnswered else status.onUnanswered,
        )
    }
}

@Composable
private fun LegendItem(label: String, swatch: () -> Modifier) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(16.dp).then(swatch()))
        Spacer(Modifier.size(6.dp))
        Text(label, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun TimerChip(remaining: Long, timeUp: Boolean) {
    val color = if (timeUp) WrongRed else MaterialTheme.colorScheme.onSurface
    Text(
        if (timeUp) "+${formatClock(-remaining)}" else formatClock(remaining),
        color = color,
        fontWeight = FontWeight.Bold,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(horizontal = 8.dp),
    )
}
