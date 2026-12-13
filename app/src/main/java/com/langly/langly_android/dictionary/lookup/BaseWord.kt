package com.langly.langly_android.dictionary.lookup

import android.content.Context
import com.langly.langly_android.dictionary.data.DictionaryDatabase

suspend fun findBaseWord(context: Context, word: String): String? {
    for (stem in candidateStems(word)) {
        val headword = DictionaryDatabase.lookup(context, stem).firstOrNull()?.headword
        if (headword != null && !headword.equals(word, ignoreCase = true)) return headword
    }
    return null
}