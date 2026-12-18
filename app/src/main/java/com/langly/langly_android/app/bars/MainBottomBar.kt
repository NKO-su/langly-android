package com.langly.langly_android.app.bars

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.langly.langly_android.R
import com.langly.langly_android.app.navigation.MainTab
import kotlin.math.atan2
import kotlin.math.sqrt

private class NavEntry(
    val tab: MainTab,
    val label: String,
    val icon: Int
)

private val entries = listOf(
    NavEntry(MainTab.HOME, "Trang chủ", R.drawable.ic_nav_home),
    NavEntry(MainTab.READ, "Đọc", R.drawable.ic_nav_read),
    NavEntry(MainTab.WORDS, "Từ vựng", R.drawable.ic_nav_words),
    NavEntry(MainTab.REVIEW, "Ôn tập", R.drawable.ic_nav_review)
)

private val ItemWidth = 66.dp
private val BarHeight = 56.dp
private val BarPadding = 5.dp
private val NotchGap = 4.dp

internal val BottomBarWidth = BarPadding * 2 + ItemWidth * entries.size + BarHeight + NotchGap
internal val BottomBarPillHeight = BarHeight
internal val BottomBarTopPadding = 8.dp
internal val BottomBarBottomPadding = 12.dp

private class NotchedPillShape(private val gap: Dp) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val h = size.height
        val r = h / 2f
        val cx = size.width - r
        val notchR = r + with(density) { gap.toPx() }
        val dx = sqrt(notchR * notchR - r * r)
        val tipX = cx - dx
        val theta = Math.toDegrees(atan2(r.toDouble(), dx.toDouble())).toFloat()

        val path = Path().apply {
            moveTo(tipX, 0f)
            lineTo(r, 0f)
            arcTo(Rect(0f, 0f, h, h), 270f, -180f, false)
            lineTo(tipX, h)
            arcTo(
                Rect(cx - notchR, r - notchR, cx + notchR, r + notchR),
                180f - theta,
                2f * theta,
                false
            )
            close()
        }
        return Outline.Generic(path)
    }
}

@Composable
fun MainBottomBar(
    selectedTab: MainTab,
    onTabSelected: (MainTab) -> Unit
) {
    val selectedIndex = entries.indexOfFirst { it.tab == selectedTab }
    val indicatorX by animateDpAsState(
        targetValue = ItemWidth * selectedIndex,
        animationSpec = tween(320),
        label = "navIndicator"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(top = BottomBarTopPadding, bottom = BottomBarBottomPadding),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = NotchedPillShape(NotchGap),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 8.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
            modifier = Modifier.size(width = BottomBarWidth, height = BarHeight)
        ) {
            Box(modifier = Modifier.padding(start = BarPadding, top = BarPadding)) {
                Box(
                    modifier = Modifier
                        .offset(x = indicatorX)
                        .size(width = ItemWidth, height = BarHeight - BarPadding * 2)
                        .background(MaterialTheme.colorScheme.primaryContainer, CircleShape)
                )
                Row {
                    entries.forEach { entry ->
                        NavItem(
                            entry = entry,
                            selected = entry.tab == selectedTab,
                            onClick = { onTabSelected(entry.tab) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NavItem(
    entry: NavEntry,
    selected: Boolean,
    onClick: () -> Unit
) {
    val color by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = tween(200),
        label = "navItemColor"
    )

    Column(
        modifier = Modifier
            .size(width = ItemWidth, height = BarHeight - BarPadding * 2)
            .clip(CircleShape)
            .selectable(selected = selected, role = Role.Tab, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            painter = painterResource(entry.icon),
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = entry.label,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold
        )
    }
}