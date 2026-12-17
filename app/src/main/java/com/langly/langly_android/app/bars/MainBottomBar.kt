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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.langly.langly_android.R
import com.langly.langly_android.app.navigation.MainTab

private class NavEntry(
    val tab: MainTab,
    val label: String,
    val icon: Int
)

private val entries = listOf(
    NavEntry(MainTab.READ, "Đọc", R.drawable.ic_nav_read),
    NavEntry(MainTab.WORDS, "Từ vựng", R.drawable.ic_nav_words),
    NavEntry(MainTab.REVIEW, "Ôn tập", R.drawable.ic_nav_review)
)

private val ItemWidth = 84.dp
private val BarHeight = 56.dp
private val BarPadding = 5.dp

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
            .navigationBarsPadding()
            .padding(start = 16.dp, top = 8.dp, bottom = 12.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 8.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))
        ) {
            Box(modifier = Modifier.padding(BarPadding)) {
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