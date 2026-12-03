package com.langly.langly_android.vocab.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

@Composable
internal fun WordDetailContent(
    state: WordDetailState,
    onBack: () -> Unit,
    onDelete: (Long) -> Unit,
    onSave: (meaning: String, note: String) -> Unit,
    modifier: Modifier = Modifier
) {
    when (state) {
        WordDetailState.Loading -> Box(modifier = modifier.fillMaxSize()) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
        }

        is WordDetailState.Found -> WordDetailScreen(
            word = state.word,
            onBack = onBack,
            onDelete = { onDelete(state.word.id) },
            onSave = onSave,
            modifier = modifier
        )

        WordDetailState.NotFound -> LaunchedEffect(Unit) { onBack() }
    }
}