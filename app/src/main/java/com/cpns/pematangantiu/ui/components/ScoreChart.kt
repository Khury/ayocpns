package com.cpns.pematangantiu.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Grafik garis nilai per percobaan (satu seri), dengan garis acuan passing grade dan target.
 * Garis acuan diberi label langsung, jadi tidak perlu legenda.
 */
@Composable
fun ScoreChart(
    scores: List<Int>,
    maxScore: Int,
    passingGrade: Int?,
    target: Int?,
    modifier: Modifier = Modifier,
) {
    val measurer = rememberTextMeasurer()
    val lineColor = MaterialTheme.colorScheme.primary
    val surface = MaterialTheme.colorScheme.surface
    val grid = MaterialTheme.colorScheme.outlineVariant
    val ink = MaterialTheme.colorScheme.onSurfaceVariant
    val pgColor = MaterialTheme.colorScheme.outline
    val targetColor = MaterialTheme.colorScheme.tertiary
    val labelStyle = TextStyle(fontSize = 11.sp, color = ink)
    val desc = "Nilai ${scores.size} percobaan terakhir: ${scores.joinToString(", ")} dari $maxScore"

    Canvas(modifier.fillMaxWidth().height(150.dp).semantics { contentDescription = desc }) {
        val left = 34.dp.toPx()
        val right = size.width - 8.dp.toPx()
        val top = 10.dp.toPx()
        val bottom = size.height - 18.dp.toPx()
        fun y(v: Int) = bottom - (v.toFloat() / maxScore) * (bottom - top)
        fun x(i: Int) = if (scores.size == 1) (left + right) / 2 else left + i * (right - left) / (scores.size - 1)

        // Sumbu dan grid yang samar.
        listOf(0, maxScore / 2, maxScore).forEach { v ->
            drawLine(grid, Offset(left, y(v)), Offset(right, y(v)), 1.dp.toPx())
            val t = measurer.measure(v.toString(), labelStyle)
            drawText(t, topLeft = Offset(left - t.size.width - 6.dp.toPx(), y(v) - t.size.height / 2))
        }

        fun refLine(v: Int, label: String, color: androidx.compose.ui.graphics.Color) {
            drawLine(
                color, Offset(left, y(v)), Offset(right, y(v)), 1.5.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)),
            )
            val t = measurer.measure(label, labelStyle.copy(color = color))
            drawText(t, topLeft = Offset(right - t.size.width, y(v) - t.size.height - 1.dp.toPx()))
        }
        passingGrade?.let { refLine(it, "PG $it", pgColor) }
        target?.let { refLine(it, "Target $it", targetColor) }

        if (scores.isEmpty()) return@Canvas
        val path = Path()
        scores.forEachIndexed { i, s -> if (i == 0) path.moveTo(x(i), y(s)) else path.lineTo(x(i), y(s)) }
        drawPath(path, lineColor, style = Stroke(2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        scores.forEachIndexed { i, s ->
            drawCircle(surface, 6.dp.toPx(), Offset(x(i), y(s)))
            drawCircle(lineColor, 4.dp.toPx(), Offset(x(i), y(s)))
        }
        // Label hanya untuk nilai terakhir.
        val last = scores.last()
        val t = measurer.measure("$last", labelStyle.copy(color = lineColor))
        val lx = (x(scores.lastIndex) - t.size.width / 2).coerceIn(left, right - t.size.width)
        val ly = (y(last) - t.size.height - 6.dp.toPx()).coerceAtLeast(0f)
        drawText(t, topLeft = Offset(lx, ly))

        val cap = measurer.measure("Percobaan 1–${scores.size}", labelStyle)
        drawText(cap, topLeft = Offset(left, bottom + 3.dp.toPx()))
    }
}
