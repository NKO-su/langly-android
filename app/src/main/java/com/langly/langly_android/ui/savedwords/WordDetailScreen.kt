package com.langly.langly_android.ui.savedwords

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.langly.langly_android.data.local.VocabWord
import com.langly.langly_android.ui.translate.splitMeanings
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
internal fun WordDetailScreen(
    word: VocabWord,
    onBack: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    var confirmDelete by remember(word.id) { mutableStateOf(false) }

    val savedAtText = remember(word.savedAt) {
        SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date(word.savedAt))
    }
    val meanings = remember(word.meaning) { splitMeanings(word.meaning) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        TextButton(onClick = onBack) { Text("← Quay lại danh sách") }

        Text(
            text = word.word,
            style = MaterialTheme.typography.headlineMedium
        )
        Text(
            text = "Đã lưu lúc $savedAtText",
            style = MaterialTheme.typography.bodySmall
        )

        if (meanings.isEmpty()) {
            Text(
                text = "Chưa có nghĩa",
                style = MaterialTheme.typography.bodyMedium
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                meanings.forEach { meaning ->
                    Text(
                        text = "• $meaning",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        if (word.note.isNotBlank()) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Ghi chú",
                    style = MaterialTheme.typography.labelMedium
                )
                Text(
                    text = word.note,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        OutlinedButton(
            onClick = { if (confirmDelete) onDelete() else confirmDelete = true }
        ) {
            Text(
                text = if (confirmDelete) "Chắc chắn xóa?" else "Xóa từ",
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}