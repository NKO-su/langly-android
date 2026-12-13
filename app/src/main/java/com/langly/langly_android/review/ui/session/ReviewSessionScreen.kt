package com.langly.langly_android.review.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.langly.langly_android.review.ui.session.SessionUiState

private val gradeLabels = listOf(
    1 to "1 · Nhớ rõ",
    2 to "2 · Nhớ được",
    3 to "3 · Khó",
    4 to "4 · Quên"
)

@Composable
fun ReviewSessionScreen(
    state: SessionUiState,
    onReveal: (String) -> Unit,
    onGrade: (Int) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TextButton(onClick = onBack) { Text("Quay lại") }

        when (state) {
            SessionUiState.Loading -> CircularProgressIndicator()

            SessionUiState.Empty -> Text("Không có thẻ đến hạn")

            SessionUiState.Finished -> Text("Đã ôn xong")

            is SessionUiState.Asking -> {
                var typed by rememberSaveable(state.item.id) { mutableStateOf("") }
                Text("Còn ${state.remaining} thẻ")
                Text(state.item.meaning, style = MaterialTheme.typography.bodyLarge)
                OutlinedTextField(
                    value = typed,
                    onValueChange = { typed = it },
                    singleLine = true,
                    label = { Text("Gõ từ") },
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = { onReveal(typed) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Xem đáp án")
                }
            }

            is SessionUiState.Revealed -> {
                Text("Còn ${state.remaining} thẻ")
                Text(state.item.word, style = MaterialTheme.typography.headlineMedium)
                Text("Bạn gõ: ${state.typed}")
                Text(state.item.meaning, style = MaterialTheme.typography.bodyMedium)
                gradeLabels.forEach { (level, label) ->
                    Button(
                        onClick = { onGrade(level) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(label)
                    }
                }
            }
        }
    }
}