package com.langly.langly_android.translate.state

sealed interface PhraseState {
    data object Idle : PhraseState
    data object Downloading : PhraseState
    data object Translating : PhraseState
    data class Done(val text: String) : PhraseState
    data object Error : PhraseState
}