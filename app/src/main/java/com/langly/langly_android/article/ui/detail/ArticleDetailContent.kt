package com.langly.langly_android.article.ui.detail

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.text.HtmlCompat
import com.langly.langly_android.article.data.ArticleDetail
import com.langly.langly_android.article.ui.list.parsePublished
import com.langly.langly_android.article.ui.reader.ArticleBody
import com.langly.langly_android.core.layout.LocalBottomBarInset
import com.langly.langly_android.core.theme.ReadingBodyStyle
import com.langly.langly_android.core.theme.ReadingFontFamily
import java.time.format.DateTimeFormatter
import kotlin.math.ceil

@Composable
internal fun ArticleDetailContent(
    article: ArticleDetail,
    savedWords: Set<String>,
    scrollState: ScrollState,
    onTextSelected: (String) -> Unit
) {
    val uriHandler = LocalUriHandler.current

    val minutes = remember(article.body) {
        val words = article.body
            ?.let { HtmlCompat.fromHtml(it, HtmlCompat.FROM_HTML_MODE_COMPACT).toString() }
            ?.split(Regex("\\s+"))
            ?.count { it.isNotBlank() }
            ?: 0
        if (words == 0) null else maxOf(1, ceil(words / 200.0).toInt())
    }
    val dateText = remember(article.publishedAt) {
        parsePublished(article.publishedAt)?.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
    }
    val metaText = listOfNotNull(minutes?.let { "$it phút đọc" }, dateText).joinToString(" · ")
    val lead = remember(article.trailText) {
        article.trailText
            ?.let { HtmlCompat.fromHtml(it, HtmlCompat.FROM_HTML_MODE_COMPACT).toString().trim() }
            .orEmpty()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(
                start = 18.dp,
                top = 20.dp,
                end = 18.dp,
                bottom = 16.dp + LocalBottomBarInset.current
            ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = article.title,
            style = MaterialTheme.typography.headlineSmall.copy(
                fontFamily = ReadingFontFamily,
                letterSpacing = (-0.3).sp
            )
        )
        article.byline?.takeIf { it.isNotBlank() }?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
        if (metaText.isNotBlank()) {
            Text(
                text = metaText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (lead.isNotBlank()) {
            Text(
                text = lead,
                style = ReadingBodyStyle,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        article.body?.let {
            ArticleBody(
                html = it,
                onTextSelected = onTextSelected,
                savedWords = savedWords
            )
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        article.webUrl.let { url ->
            OutlinedButton(onClick = { uriHandler.openUri(url) }) {
                Text("Đọc bài gốc trên The Guardian")
            }
        }
        PoweredByGuardian()
    }
}