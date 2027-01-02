package com.langly.langly_android.dictionary.lookup

import com.langly.langly_android.dictionary.data.ViEnEntry

sealed interface ViEnResult {
    data class Found(
        val entries: List<ViEnEntry>,
        val suggestions: List<String>
    ) : ViEnResult

    data class DidYouMean(val suggestions: List<String>) : ViEnResult

    data object NotFound : ViEnResult
}

class ViEnLookup(
    private val findExact: suspend (String) -> List<ViEnEntry>,
    private val findByPlain: suspend (String) -> List<String>
) {

    suspend fun search(text: String): ViEnResult {
        val term = VietnameseText.normalize(text)
        if (term.isEmpty()) return ViEnResult.NotFound

        val bare = VietnameseText.withoutClassifier(term)
        var entries = findExact(term)
        if (entries.isEmpty() && bare != null) entries = findExact(bare)

        if (entries.isNotEmpty()) {
            val found = entries.first().headword
            val typedWithoutMarks = term == VietnameseText.stripMarks(term)
            val others = if (typedWithoutMarks) suggestionsFor(term) - found else emptyList()
            return ViEnResult.Found(entries, others)
        }

        val suggestions = suggestionsFor(term)
        return if (suggestions.isEmpty()) {
            ViEnResult.NotFound
        } else {
            ViEnResult.DidYouMean(suggestions)
        }
    }

    private suspend fun suggestionsFor(term: String): List<String> {
        val direct = findByPlain(VietnameseText.stripMarks(term))
        if (direct.isNotEmpty()) return direct
        val bare = VietnameseText.withoutClassifier(term) ?: return emptyList()
        return findByPlain(VietnameseText.stripMarks(bare))
    }
}