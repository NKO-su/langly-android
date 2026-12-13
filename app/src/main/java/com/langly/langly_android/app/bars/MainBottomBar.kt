package com.langly.langly_android.app.bars

import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.langly.langly_android.app.navigation.MainTab

@Composable
fun MainBottomBar(
    selectedTab: MainTab,
    onTabSelected: (MainTab) -> Unit
) {
    NavigationBar {
        NavigationBarItem(
            selected = selectedTab == MainTab.READ,
            onClick = { onTabSelected(MainTab.READ) },
            icon = { Text("DOC") }
        )
        NavigationBarItem(
            selected = selectedTab == MainTab.WORDS,
            onClick = { onTabSelected(MainTab.WORDS) },
            icon = { Text("TUDALUC") }

        )
        NavigationBarItem(
            selected = selectedTab == MainTab.REVIEW,
            onClick = { onTabSelected(MainTab.REVIEW) },
            icon = { Text("ON") }
        )
    }
}