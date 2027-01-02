package com.langly.langly_android.translate.state

import com.langly.langly_android.dictionary.data.DictionaryMeaning
import com.langly.langly_android.dictionary.lookup.ViEnResult
import com.langly.langly_android.translate.engine.TranslateDirection

data class WordPopupState(
    val text: String,
    val meanings: List<DictionaryMeaning> = emptyList(),
    val isLoading: Boolean = true,
    val isPhrase: Boolean = false,
    val isError: Boolean = false,
    val savedCount: Int = 0,
    val fromInput: Boolean = false,
    val baseWord: String? = null,
    val phraseState: PhraseState = PhraseState.Idle,
    val direction: TranslateDirection = TranslateDirection.EN_TO_VI,
    val viResult: ViEnResult? = null
) {
    val entryWord: String get() = meanings.firstOrNull()?.headword ?: text
    val canSave: Boolean get() = direction == TranslateDirection.EN_TO_VI &&
            !isLoading && !isPhrase && !isError
}