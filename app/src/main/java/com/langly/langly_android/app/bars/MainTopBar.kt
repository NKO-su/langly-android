package com.langly.langly_android.app.bars

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainTopBar(onLogout: () -> Unit) {
    TopAppBar(
        title = { Text("Ourilang") },
        actions = {
            TextButton(onClick = onLogout) {
                Text("Đăng xuất")
            }
        }
    )
}