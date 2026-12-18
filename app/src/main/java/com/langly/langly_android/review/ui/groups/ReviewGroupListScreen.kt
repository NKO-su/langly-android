package com.langly.langly_android.review.ui.groups

import androidx.compose.ui.text.font.FontWeight
import com.langly.langly_android.review.data.ReviewGroupCount
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import kotlinx.coroutines.delay
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.langly.langly_android.review.data.ReviewGroup

@Composable
fun ReviewGroupListScreen(
    onGroupClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ReviewViewModel = viewModel()
) {
    val groups by viewModel.groups.collectAsState()
    val counts by viewModel.counts.collectAsState()
    val nameError by viewModel.nameError.collectAsState()

    LaunchedEffect(Unit) {
        while (true) {
            viewModel.refreshNow()
            delay(60_000)
        }
    }
    var showDialog by rememberSaveable { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize()) {
        val current = groups
        when {
            current == null -> CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center)
            )

            current.isEmpty() -> EmptyGroups(
                onCreate = { showDialog = true },
                modifier = Modifier.align(Alignment.Center)
            )

            else -> GroupList(
                groups = current,
                counts = counts,
                onCreate = { showDialog = true },
                onGroupClick = onGroupClick
            )
        }
    }

    if (showDialog) {
        CreateGroupDialog(
            error = nameError,
            onTyping = viewModel::clearNameError,
            onConfirm = { name -> viewModel.createGroup(name) { showDialog = false } },
            onDismiss = {
                viewModel.clearNameError()
                showDialog = false
            }
        )
    }
}

@Composable
private fun EmptyGroups(onCreate: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Chưa có nhóm nào")
        Button(onClick = onCreate) { Text("Tạo nhóm") }
    }
}

@Composable
private fun GroupList(
    groups: List<ReviewGroup>,
    counts: Map<Long, ReviewGroupCount>,
    onCreate: () -> Unit,
    onGroupClick: (Long) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Nhóm ôn tập", style = MaterialTheme.typography.titleLarge)
                Button(onClick = onCreate) { Text("Tạo nhóm") }
            }
        }
        items(groups, key = { it.id }) { group ->
            val due = counts[group.id]?.due ?: 0
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onGroupClick(group.id) }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = group.name,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = due.toString(),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (due > 0) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun CreateGroupDialog(
    error: NameError?,
    onTyping: () -> Unit,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var name by rememberSaveable { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tạo nhóm") },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    onTyping()
                },
                singleLine = true,
                label = { Text("Tên nhóm") },
                isError = error != null,
                supportingText = {
                    val message = when (error) {
                        NameError.EMPTY -> "Tên nhóm không được để trống"
                        NameError.DUPLICATE -> "Đã có nhóm trùng tên"
                        null -> null
                    }
                    if (message != null) Text(message)
                }
            )
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(name) }) { Text("Tạo") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Hủy") }
        }
    )
}