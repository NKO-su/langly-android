package com.langly.langly_android.dictionary.lookup

import android.content.Context
import com.langly.langly_android.dictionary.data.DictionaryInstaller
import com.langly.langly_android.dictionary.data.DictionaryMeaning
import com.langly.langly_android.dictionary.data.DictionaryState
import kotlinx.coroutines.flow.first
import java.io.IOException

data class DictionaryResult(
    val meanings: List<DictionaryMeaning>,
    val baseWord: String?
)

class DictionaryRepository(private val context: Context) {

    suspend fun lookup(text: String): DictionaryResult {
        val state = DictionaryInstaller.state.first { it != DictionaryState.PREPARING }
        if (state == DictionaryState.FAILED) {
            throw IOException("Dictionary unavailable")
        }

        val meanings = lookupWithForms(context, text)
        val isExactMatch = meanings.firstOrNull()?.headword.equals(text, ignoreCase = true)
        val baseWord = if (isExactMatch) findBaseWord(context, text) else null

        return DictionaryResult(meanings, baseWord)
    }
}