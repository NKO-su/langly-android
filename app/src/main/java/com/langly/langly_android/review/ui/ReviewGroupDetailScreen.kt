package com.langly.langly_android.review.ui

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
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.langly.langly_android.review.data.ReviewGroup
import com.langly.langly_android.review.data.ReviewWordItem

@Composable
fun ReviewGroupDetailScreen(
    group: ReviewGroup?,
    words: List<ReviewWordItem>?,
    onBack: () -> Unit,
    onAddWords: () -> Unit,
    onReview: () -> Unit,
    modifier: Modifier = Modifier
) {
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
                enabled = !words.isNullOrEmpty()
            ) { Text("Ôn") }
            TextButton(onClick = onAddWords) { Text("Thêm từ") }
        }

        Box(modifier = Modifier.fillMaxSize()) {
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
                            Text(
                                text = word.word,
                                modifier = Modifier.padding(16.dp),
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                }
            }
        }
    }
}