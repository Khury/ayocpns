package com.cpns.pematangantiu.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.cpns.pematangantiu.data.questions.Panel
import com.cpns.pematangantiu.data.questions.ShapeKind
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FigureRow(panels: List<Panel?>, size: Dp = 64.dp) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        panels.forEach { FigurePanel(it, size) }
    }
}

@Composable
fun FigurePanel(panel: Panel?, size: Dp = 64.dp, color: Color = MaterialTheme.colorScheme.onSurface) {
    Box(
        Modifier
            .size(size)
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(6.dp)),
        contentAlignment = Alignment.Center,
    ) {
        if (panel == null) {
            Text("?", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        } else {
            Canvas(Modifier.fillMaxSize().padding(8.dp)) { drawPanel(panel, color) }
        }
    }
}

private fun DrawScope.drawPanel(p: Panel, color: Color) {
    val r = size.minDimension / 2f
    val c = center
    val stroke = Stroke(width = r * 0.1f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    fun pt(x: Float, y: Float) = Offset(c.x + x * r, c.y + y * r)

    withTransform({
        rotate(p.rotation.toFloat(), c)
        if (p.mirrored) scale(-1f, 1f, c)
    }) {
        when (p.kind) {
            ShapeKind.POLYGON -> {
                val path = Path()
                for (i in 0 until p.sides) {
                    val a = -PI / 2 + 2 * PI * i / p.sides
                    val o = pt((0.85 * cos(a)).toFloat(), (0.85 * sin(a)).toFloat())
                    if (i == 0) path.moveTo(o.x, o.y) else path.lineTo(o.x, o.y)
                }
                path.close()
                drawPath(path, color, style = if (p.filled) Fill else stroke)
                if (p.filled) drawPath(path, color, style = stroke)
            }
            ShapeKind.CIRCLE -> drawCircle(color, r * 0.85f, c, style = if (p.filled) Fill else stroke)
            ShapeKind.ARROW -> {
                drawLine(color, pt(0f, 0.8f), pt(0f, -0.8f), stroke.width, StrokeCap.Round)
                drawLine(color, pt(0f, -0.8f), pt(-0.4f, -0.35f), stroke.width, StrokeCap.Round)
                drawLine(color, pt(0f, -0.8f), pt(0.4f, -0.35f), stroke.width, StrokeCap.Round)
            }
            ShapeKind.LETTER_F -> {
                val w = r * 0.14f
                drawLine(color, pt(-0.35f, 0.8f), pt(-0.35f, -0.8f), w, StrokeCap.Round)
                drawLine(color, pt(-0.35f, -0.8f), pt(0.5f, -0.8f), w, StrokeCap.Round)
                drawLine(color, pt(-0.35f, -0.05f), pt(0.25f, -0.05f), w, StrokeCap.Round)
            }
            ShapeKind.DOTS -> {
                val n = p.count
                val cols = ceil(sqrt(n.toDouble())).toInt().coerceAtLeast(1)
                val rows = ceil(n / cols.toDouble()).toInt()
                val cell = 1.7f / maxOf(cols, rows)
                val dot = r * cell * 0.3f
                for (i in 0 until n) {
                    val row = i / cols
                    val col = i % cols
                    val inRow = if (row == rows - 1) n - row * cols else cols
                    val x = -cell * (inRow - 1) / 2f + col * cell
                    val y = -cell * (rows - 1) / 2f + row * cell
                    drawCircle(color, dot, pt(x, y))
                }
            }
        }
    }
}
