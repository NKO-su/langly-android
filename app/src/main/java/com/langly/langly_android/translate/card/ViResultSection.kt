package com.langly.langly_android.translate.card

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.langly.langly_android.dictionary.data.ViEnEntry
import com.langly.langly_android.dictionary.lookup.ViEnResult
import com.langly.langly_android.translate.state.WordPopupState

private const val MAX_ENTRIES = 3
private const val MAX_GLOSSES = 2
private const val MAX_SUGGESTIONS = 6

@Composable
internal fun ViResultSection(state: WordPopupState, onSuggestion: (String) -> Unit) {
    when {
        state.isLoading -> CircularProgressIndicator()
        state.isError -> Message("Không tra được từ điển. Thử lại sau.")
        state.isPhrase -> PhraseSection(state.phraseState)
        else -> when (val result = state.viResult) {
            is ViEnResult.Found -> {
                Suggestions(result.suggestions, onSuggestion)
                result.entries.take(MAX_ENTRIES).forEach { Entry(it) }
            }
            is ViEnResult.DidYouMean -> Suggestions(result.suggestions, onSuggestion)
            else -> Message("Không tìm thấy trong từ điển.")
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Suggestions(words: List<String>, onSuggestion: (String) -> Unit) {
    if (words.isEmpty()) return
    Column {
        Text("Ý của bạn là:", style = MaterialTheme.typography.labelMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            words.take(MAX_SUGGESTIONS).forEach { word ->
                SuggestionChip(onClick = { onSuggestion(word) }, label = { Text(word) })
            }
        }
    }
}

@Composable
private fun Entry(entry: ViEnEntry) {
    Column {
        Text(
            text = "${entry.headword} (${entry.partOfSpeech})",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )
        entry.glosses.take(MAX_GLOSSES).forEach { gloss ->
            Text(
                text = gloss,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun Message(text: String) {
    Text(text = text, style = MaterialTheme.typography.bodySmall)
}