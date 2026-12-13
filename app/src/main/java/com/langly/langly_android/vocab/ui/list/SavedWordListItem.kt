package com.langly.langly_android.vocab.ui.list

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.langly.langly_android.vocab.data.VocabWord
import com.langly.langly_android.vocab.data.splitMeanings

@Composable
internal fun SavedWordListItem(
    word: VocabWord,
    isSelected: Boolean,
    onToggleSelected: () -> Unit,
    onClick: () -> Unit
) {
    val preview = splitMeanings(word.meaning).firstOrNull().orEmpty()
    Column(modifier = Modifier.clickable(onClick = onClick)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = 4.dp, end = 16.dp)
        ) {
            Checkbox(
                checked = isSelected,
                onCheckedChange = { onToggleSelected() }
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 12.dp)
            ) {
                Text(
                    text = word.word,
                    style = MaterialTheme.typography.titleMedium
                )
                if (preview.isNotBlank()) {
                    Text(
                        text = preview,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        HorizontalDivider()
    }
}