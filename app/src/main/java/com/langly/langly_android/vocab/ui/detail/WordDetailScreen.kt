package com.langly.langly_android.vocab.ui.detail

import com.langly.langly_android.core.layout.LocalBottomBarInset
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.langly.langly_android.vocab.data.VocabWord
import com.langly.langly_android.vocab.data.splitMeanings
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
internal fun WordDetailScreen(
    word: VocabWord,
    onBack: () -> Unit,
    onDelete: () -> Unit,
    onSave: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var confirmDelete by remember(word.id) { mutableStateOf(false) }
    var isEditing by rememberSaveable(word.id) { mutableStateOf(false) }
    var draftNote by rememberSaveable(word.id) { mutableStateOf(word.note) }
    val focusRequester = remember { FocusRequester() }

    val savedAtText = remember(word.savedAt) {
        SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date(word.savedAt))
    }
    val meanings = remember(word.meaning) { splitMeanings(word.meaning) }

    fun startEditing() {
        draftNote = word.note
        isEditing = true
    }

    LaunchedEffect(isEditing) {
        if (isEditing) focusRequester.requestFocus()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 16.dp + LocalBottomBarInset.current),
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

        if (isEditing) {
            OutlinedTextField(
                value = draftNote,
                onValueChange = { draftNote = it },
                label = { Text("Ghi chú") },
                placeholder = { Text("Viết tự do, Enter để xuống dòng") },
                minLines = 6,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Default
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        onSave(draftNote)
                        isEditing = false
                    }
                ) { Text("Lưu") }
                OutlinedButton(onClick = { isEditing = false }) { Text("Hủy") }
            }
        } else {
            if (word.note.isNotBlank()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { startEditing() },
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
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

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { startEditing() }) {
                    Text(if (word.note.isBlank()) "Thêm ghi chú" else "Sửa ghi chú")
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
    }
}