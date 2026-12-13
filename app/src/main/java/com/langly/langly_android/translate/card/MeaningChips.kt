package com.langly.langly_android.translate.card

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.langly.langly_android.dictionary.data.DictionaryMeaning
import com.langly.langly_android.dictionary.data.PartOfSpeech
import com.langly.langly_android.vocab.data.cleanMeaning

private const val MAX_POS_GROUPS = 2
private const val MAX_PER_GROUP = 2

@Composable
internal fun MeaningChip(text: String) {
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.secondaryContainer
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

internal fun basicMeanings(
    meanings: List<DictionaryMeaning>
): List<Pair<PartOfSpeech, List<String>>> =
    meanings
        .groupBy { it.partOfSpeech }
        .entries
        .take(MAX_POS_GROUPS)
        .map { (pos, list) ->
            pos to list.take(MAX_PER_GROUP)
                .map { cleanMeaning(it.definition).trimEnd('.', ' ') }
        }