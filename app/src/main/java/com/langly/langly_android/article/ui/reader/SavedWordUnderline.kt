package com.langly.langly_android.article.ui.reader

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.unit.dp

internal fun DrawScope.drawSavedUnderlines(
    layout: TextLayoutResult,
    ranges: List<TextRange>,
    color: Color
) {
    val stroke = 1.5.dp.toPx()
    val gap = 3.dp.toPx()
    val effect = PathEffect.dashPathEffect(floatArrayOf(0.1f, 4.dp.toPx()))
    val textLength = layout.layoutInput.text.length
    ranges.forEach { r ->
        if (r.end > textLength) return@forEach
        val line = layout.getLineForOffset(r.start)
        if (layout.getLineForOffset(r.end - 1) != line) return@forEach
        val bounds = layout.getPathForRange(r.start, r.end).getBounds()
        val y = layout.getLineBaseline(line) + gap
        drawLine(
            color = color,
            start = Offset(bounds.left, y),
            end = Offset(bounds.right, y),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
            pathEffect = effect
        )
    }
}