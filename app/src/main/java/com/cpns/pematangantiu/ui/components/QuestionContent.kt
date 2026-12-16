package com.cpns.pematangantiu.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cpns.pematangantiu.data.questions.Option
import com.cpns.pematangantiu.data.questions.Question

@Composable
fun QuestionPrompt(q: Question) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(q.prompt, style = MaterialTheme.typography.bodyLarge)
        q.figure?.let { FigureRow(it) }
    }
}

/** Kotak pembatas soal: nomor, kategori, teks soal, dan gambar. */
@Composable
fun QuestionBox(number: Int, q: Question) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                "Soal $number · ${q.category.label}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            QuestionPrompt(q)
        }
    }
}

@Composable
fun OptionBody(index: Int, option: Option) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(optionLetter(index) + ".", fontWeight = FontWeight.Bold)
        Spacer(Modifier.width(12.dp))
        option.text?.let { Text(it, style = MaterialTheme.typography.bodyLarge) }
        option.panel?.let { FigurePanel(it, size = 56.dp) }
    }
}

