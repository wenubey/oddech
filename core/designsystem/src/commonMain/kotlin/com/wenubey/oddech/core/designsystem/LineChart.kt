package com.wenubey.oddech.core.designsystem

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/** One point of a chart: x in any unit (e.g. epoch hours), y the value. */
data class ChartPoint(val x: Double, val y: Double)

/**
 * A small line chart drawn on a Canvas: line, soft fill, the latest point highlighted, and
 * min/max labels. [description] is read by screen readers instead of the drawing.
 */
@Composable
fun LineChart(
    points: List<ChartPoint>,
    description: String,
    minLabel: String,
    maxLabel: String,
    modifier: Modifier = Modifier,
    /** Time of the first and last point, shown under the chart's left and right edges. */
    startLabel: String? = null,
    endLabel: String? = null,
) {
    val line = MaterialTheme.colorScheme.primary
    val grid = MaterialTheme.colorScheme.outlineVariant
    val sorted = remember(points) { points.sortedBy { it.x } }
    Column(modifier) {
        Row(Modifier.fillMaxWidth()) {
            Text(maxLabel, style = MaterialTheme.typography.labelSmall.tabular(), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(160.dp)
                .semantics { contentDescription = description },
        ) {
            if (sorted.size < 2) return@Canvas
            val minX = sorted.first().x
            val maxX = sorted.last().x
            val minY = sorted.minOf { it.y }
            val maxY = sorted.maxOf { it.y }
            val ySpan = (maxY - minY).takeIf { it > 0 } ?: 1.0
            val xSpan = (maxX - minX).takeIf { it > 0 } ?: 1.0
            val pad = 6.dp.toPx()
            fun toOffset(p: ChartPoint) = Offset(
                x = ((p.x - minX) / xSpan * size.width).toFloat(),
                y = (pad + (1 - (p.y - minY) / ySpan) * (size.height - 2 * pad)).toFloat(),
            )
            listOf(0f, 0.5f, 1f).forEach { f ->
                val y = pad + f * (size.height - 2 * pad)
                drawLine(grid, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.dp.toPx())
            }
            val path = Path().apply {
                sorted.forEachIndexed { i, p -> toOffset(p).let { if (i == 0) moveTo(it.x, it.y) else lineTo(it.x, it.y) } }
            }
            val fill = Path().apply {
                addPath(path)
                lineTo(size.width, size.height)
                lineTo(0f, size.height)
                close()
            }
            drawPath(fill, Brush.verticalGradient(listOf(line.copy(alpha = 0.25f), line.copy(alpha = 0f))))
            drawPath(path, line, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
            drawCircle(line, radius = 5.dp.toPx(), center = toOffset(sorted.last()))
        }
        Text(minLabel, style = MaterialTheme.typography.labelSmall.tabular(), color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (startLabel != null || endLabel != null) {
            Row(Modifier.fillMaxWidth().padding(top = 4.dp)) {
                Text(startLabel.orEmpty(), style = MaterialTheme.typography.labelSmall.tabular(), color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.weight(1f))
                Text(endLabel.orEmpty(), style = MaterialTheme.typography.labelSmall.tabular(), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
