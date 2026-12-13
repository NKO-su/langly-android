package com.langly.langly_android.article.ui.reader

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextRange

internal val WORD_REGEX = Regex("[\\p{L}\\p{N}]+(?:['’][\\p{L}]+)?")

internal fun wordRangeAt(layout: TextLayoutResult, position: Offset): TextRange {
    val x = position.x.coerceIn(0f, layout.size.width.toFloat())
    val y = position.y.coerceIn(0f, (layout.size.height - 1).toFloat().coerceAtLeast(0f))
    val offset = layout.getOffsetForPosition(Offset(x, y))
    return layout.getWordBoundary(offset)
}

internal fun unionOf(a: TextRange, b: TextRange): TextRange =
    TextRange(minOf(a.start, b.start), maxOf(a.end, b.end))