package com.langly.langly_android.article.ui.detail

import com.langly.langly_android.core.layout.LocalBottomBarInset
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import com.langly.langly_android.article.data.ArticleDetail
import com.langly.langly_android.article.ui.reader.ArticleBody

@Composable
internal fun ArticleDetailContent(
    article: ArticleDetail,
    savedWords: Set<String>,
    scrollState: ScrollState,
    onTextSelected: (String) -> Unit
) {
    val uriHandler = LocalUriHandler.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 16.dp + LocalBottomBarInset.current),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(article.title, style = MaterialTheme.typography.headlineSmall)
        article.byline?.takeIf { it.isNotBlank() }?.let {
            Text(it, style = MaterialTheme.typography.titleSmall)
        }
        article.publishedAt?.let {
            Text(it, style = MaterialTheme.typography.bodySmall)
        }
        article.trailText?.let {
            Text(it, style = MaterialTheme.typography.bodyLarge)
        }
        article.body?.let {
            ArticleBody(
                html = it,
                onTextSelected = onTextSelected,
                savedWords = savedWords
            )
        }
        article.webUrl?.let { url ->
            OutlinedButton(onClick = { uriHandler.openUri(url) }) {
                Text("Đọc bài gốc trên The Guardian")
            }
        }
        PoweredByGuardian()
    }
}