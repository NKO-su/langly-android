package com.langly.langly_android.vocab.ui.list

import com.langly.langly_android.core.layout.LocalBottomBarInset
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun SavedWordsScreen(
    onWordClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SavedWordsViewModel = viewModel()
) {
    val words by viewModel.words.collectAsState()
    val query by viewModel.query.collectAsState()
    val selectedIds by viewModel.selectedIds.collectAsState()
    val selectedCount by viewModel.selectedCount.collectAsState()
    val deletedWords by viewModel.deletedWords.collectAsState()

    val listState = rememberLazyListState()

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

        if (deletedWords.isNotEmpty()) {
            UndoBar(
                count = deletedWords.size,
                onUndo = viewModel::undoDelete
            )
        }

        if (selectedCount > 0) {
            SelectionBar(
                count = selectedCount,
                onClear = viewModel::clearSelection,
                onDelete = viewModel::deleteSelected
            )
        }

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
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = LocalBottomBarInset.current)
                    ) {
                        items(list, key = { it.id }) { item ->
                            SavedWordListItem(
                                word = item,
                                isSelected = item.id in selectedIds,
                                onToggleSelected = { viewModel.toggleSelected(item.id) },
                                onClick = { onWordClick(item.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SelectionBar(
    count: Int,
    onClear: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .padding(horizontal = 16.dp, vertical = 4.dp)
    ) {
        Text(
            text = "Đã chọn $count",
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.weight(1f)
        )
        TextButton(onClick = onClear) { Text("Bỏ chọn") }
        TextButton(onClick = onDelete) {
            Text("Xóa", color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
private fun UndoBar(
    count: Int,
    onUndo: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.tertiaryContainer)
            .padding(horizontal = 16.dp, vertical = 4.dp)
    ) {
        Text(
            text = "Đã xóa $count từ",
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.weight(1f)
        )
        TextButton(onClick = onUndo) { Text("Hoàn tác") }
    }
}