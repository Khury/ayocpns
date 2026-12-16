package com.cpns.pematangantiu.ui.components

import androidx.compose.foundation.layout.Arrangement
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

@Composable
fun OptionBody(index: Int, option: Option) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(optionLetter(index) + ".", fontWeight = FontWeight.Bold)
        Spacer(Modifier.width(12.dp))
        option.text?.let { Text(it, style = MaterialTheme.typography.bodyLarge) }
        option.panel?.let { FigurePanel(it, size = 56.dp) }
    }
}

