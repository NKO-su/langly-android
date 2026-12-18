package com.langly.langly_android.review.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.langly.langly_android.review.data.ReviewGroup
import com.langly.langly_android.review.data.ReviewWordItem

@Composable
fun ReviewGroupDetailScreen(
    group: ReviewGroup?,
    words: List<ReviewWordItem>?,
    dueCount: Int?,
    onBack: () -> Unit,
    onAddWords: () -> Unit,
    onReview: () -> Unit,
    onRemoveWord: (Long) -> Unit,
    onDeleteGroup: () -> Unit,
    modifier: Modifier = Modifier
) {
    var wordIdToRemove by rememberSaveable { mutableStateOf<Long?>(null) }
    var confirmDeleteGroup by rememberSaveable { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBack) { Text("Quay lại") }
            Text(
                text = group?.name.orEmpty(),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(1f)
            )
            TextButton(
                onClick = onReview,
                enabled = (dueCount ?: 0) > 0
            ) {
                Text(if ((dueCount ?: 0) > 0) "Ôn ($dueCount)" else "Ôn")
            }
            TextButton(onClick = onAddWords) { Text("Thêm từ") }
        }

        if (!words.isNullOrEmpty() && dueCount == 0) {
            Text(
                text = "Chưa có từ nào đến hạn ôn.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when {
                words == null -> CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )

                words.isEmpty() -> Text(
                    text = "Nhóm chưa có từ nào",
                    modifier = Modifier.align(Alignment.Center)
                )

                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(words, key = { it.id }) { word ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.padding(start = 16.dp, end = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = word.word,
                                    modifier = Modifier.weight(1f),
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                TextButton(onClick = { wordIdToRemove = word.id }) { Text("Gỡ") }
                            }
                        }
                    }
                }
            }
        }

        TextButton(
            onClick = { confirmDeleteGroup = true },
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text("Xóa nhóm", color = MaterialTheme.colorScheme.error)
        }
    }

    val wordToRemove = words?.firstOrNull { it.id == wordIdToRemove }
    if (wordToRemove != null) {
        ConfirmDialog(
            title = "Gỡ \"${wordToRemove.word}\"?",
            message = "Tiến độ ôn của từ này sẽ mất. Từ đã lưu vẫn còn.",
            confirmLabel = "Gỡ",
            onConfirm = {
                onRemoveWord(wordToRemove.id)
                wordIdToRemove = null
            },
            onDismiss = { wordIdToRemove = null }
        )
    }

    if (confirmDeleteGroup) {
        ConfirmDialog(
            title = "Xóa nhóm?",
            message = "Tiến độ ôn của cả nhóm sẽ mất. Từ đã lưu vẫn còn.",
            confirmLabel = "Xóa",
            onConfirm = {
                confirmDeleteGroup = false
                onDeleteGroup()
            },
            onDismiss = { confirmDeleteGroup = false }
        )
    }
}

@Composable
private fun ConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text(confirmLabel) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Hủy") }
        }
    )
}