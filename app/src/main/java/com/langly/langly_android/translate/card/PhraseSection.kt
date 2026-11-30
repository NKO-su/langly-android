package com.langly.langly_android.translate.card

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.langly.langly_android.translate.state.PhraseState

@Composable
internal fun PhraseSection(phrase: PhraseState) {
    when (phrase) {
        PhraseState.Idle, PhraseState.Translating -> PhraseProgress("Đang dịch...")
        PhraseState.Downloading -> PhraseProgress("Đang tải gói tiếng Việt (một lần, khoảng 30 MB)...")
        is PhraseState.Done -> Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = phrase.text,
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = "Bản dịch máy, có thể chưa chính xác với thành ngữ. Dịch bởi Google ML Kit.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        PhraseState.Error -> Text(
            text = "Không dịch được. Lần đầu cần có mạng để tải gói ngôn ngữ.",
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun PhraseProgress(message: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
        Text(text = message, style = MaterialTheme.typography.bodySmall)
    }
}