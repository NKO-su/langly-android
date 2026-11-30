package com.langly.langly_android.translate.fab

import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

internal val SCREEN_MARGIN = 16.dp
internal val CARD_HEIGHT = 360.dp
internal val SWIPE_THRESHOLD = 96.dp

internal fun cardAlpha(progress: Float): Float =
    if (progress <= 1f) ((progress - 0.4f) / 0.6f).coerceIn(0f, 1f)
    else (1f - (progress - 1f) / 0.4f).coerceIn(0f, 1f)

internal fun Modifier.measureAtSize(width: Dp, height: Dp): Modifier =
    this.layout { measurable, constraints ->
        val placeable = measurable.measure(
            Constraints.fixed(width.roundToPx(), height.roundToPx())
        )
        layout(constraints.maxWidth, constraints.maxHeight) {
            placeable.place(0, 0)
        }
    }