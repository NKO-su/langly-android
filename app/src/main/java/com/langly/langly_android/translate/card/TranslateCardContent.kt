package com.langly.langly_android.translate.card

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.langly.langly_android.translate.state.WordPopupState
import com.langly.langly_android.translate.fab.GrabHandle
import com.langly.langly_android.translate.fab.HANDLE_HEIGHT

@Composable
internal fun TranslateCardContent(
    state: WordPopupState?,
    canExpand: Boolean,
    handleDrag: Modifier,
    onExpand: () -> Unit,
    onSubmit: (String) -> Unit,
    onSave: () -> Unit,
    onOpenBase: () -> Unit,
    onClose: () -> Unit
) {
    val showInput = state == null || state.fromInput

    Column(modifier = Modifier.fillMaxSize()) {
        if (canExpand) {
            GrabHandle(onClick = onExpand, dragModifier = handleDrag)
        } else {
            Spacer(modifier = Modifier.height(HANDLE_HEIGHT))
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (showInput) "Dịch" else state?.entryWord.orEmpty(),
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = onClose) { Text("Đóng") }
            }

            if (showInput) {
                LookupField(onSubmit = onSubmit, showHint = state == null)
            }

            if (state != null) {
                ResultSection(
                    state = state,
                    showWord = state.fromInput,
                    onSave = onSave,
                    onOpenBase = onOpenBase
                )
            }
        }
    }
}