package com.langly.langly_android.translate.fab

import com.langly.langly_android.translate.state.WordPopupState

internal enum class FabMode { BUTTON, CARD, FULL }

internal class StateHolder {
    var value: WordPopupState? = null
}

internal fun WordPopupState.hasResult(): Boolean =
    !isLoading && !isError && !isPhrase && meanings.isNotEmpty()