package com.langly.langly_android.translate.card

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.langly.langly_android.translate.state.WordPopupState

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ColumnScope.ResultSection(
    state: WordPopupState,
    showWord: Boolean,
    onSave: () -> Unit,
    onOpenBase: () -> Unit
) {
    val phonetic = state.meanings.firstOrNull()?.phonetic

    if (showWord) {
        Text(
            text = state.entryWord,
            style = MaterialTheme.typography.titleLarge
        )
    }

    if (!phonetic.isNullOrBlank()) {
        Text(
            text = phonetic,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    if (state.entryWord != state.text && state.meanings.isNotEmpty()) {
        Text(
            text = "Từ bạn chọn: \"${state.text}\"",
            style = MaterialTheme.typography.bodySmall
        )
    }

    if (state.savedCount > 0) {
        Text(
            text = "Đã lưu ${state.savedCount} lần",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.tertiary
        )
    }

    state.baseWord?.let { base ->
        TextButton(onClick = onOpenBase) {
            Text("Xem từ gốc: $base")
        }
    }

    when {
        state.isLoading -> CircularProgressIndicator()
        state.isError -> Text(
            "Không tra được từ điển. Thử lại sau.",
            style = MaterialTheme.typography.bodySmall
        )
        state.isPhrase -> PhraseSection(state.phraseState)
        state.meanings.isEmpty() -> Text(
            "Không tìm thấy trong từ điển.",
            style = MaterialTheme.typography.bodySmall
        )
    }

    val groups = remember(state.meanings) { basicMeanings(state.meanings) }
    if (groups.isNotEmpty()) {
        Text(
            text = "Một số nghĩa cơ bản",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        groups.forEach { (pos, definitions) ->
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(pos.label(), style = MaterialTheme.typography.labelSmall)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    definitions.forEach { MeaningChip(it) }
                }
            }
        }
    }

    Spacer(modifier = Modifier.weight(1f))
    Button(
        onClick = onSave,
        enabled = !state.isLoading && !state.isPhrase && !state.isError,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("Lưu")
    }
}