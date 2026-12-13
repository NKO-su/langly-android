package com.langly.langly_android.dictionary.lookup

import android.content.Context
import com.langly.langly_android.dictionary.data.DictionaryDatabase
import com.langly.langly_android.dictionary.data.DictionaryMeaning

suspend fun lookupWithForms(context: Context, word: String): List<DictionaryMeaning> {
    val exact = DictionaryDatabase.lookup(context, word)
    if (exact.isNotEmpty()) return exact

    for (stem in candidateStems(word)) {
        val found = DictionaryDatabase.lookup(context, stem)
        if (found.isNotEmpty()) return found
    }
    return emptyList()
}