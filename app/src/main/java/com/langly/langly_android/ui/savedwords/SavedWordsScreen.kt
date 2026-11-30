package com.langly.langly_android.ui.savedwords

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun SavedWordsScreen(
    modifier: Modifier = Modifier,
    viewModel: SavedWordsViewModel = viewModel()
) {
    val words by viewModel.words.collectAsState()
    val query by viewModel.query.collectAsState()
    val selectedWord by viewModel.selectedWord.collectAsState()

    val listState = rememberLazyListState()

    BackHandler(enabled = selectedWord != null) {
        viewModel.closeWord()
    }

    val word = selectedWord
    if (word != null) {
        WordDetailScreen(
            word = word,
            onBack = viewModel::closeWord,
            onDelete = {
                viewModel.deleteWord(word.id)
                viewModel.closeWord()
            },
            modifier = modifier
        )
    } else {
        Column(modifier = modifier.fillMaxSize()) {
            OutlinedTextField(
                value = query,
                onValueChange = viewModel::onQueryChange,
                label = { Text("Tìm từ hoặc nghĩa") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                val list = words
                when {
                    list == null -> {
                        CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                    }

                    list.isEmpty() -> {
                        Text(
                            text = if (query.isBlank()) "Chưa có từ nào được lưu"
                            else "Không tìm thấy từ nào",
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }

                    else -> {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(list, key = { it.id }) { item ->
                                SavedWordListItem(
                                    word = item,
                                    onClick = { viewModel.openWord(item.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}