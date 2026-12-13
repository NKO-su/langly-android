package com.langly.langly_android.app.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
internal data object WordListRoute : NavKey

@Serializable
internal data class WordDetailRoute(val id: Long) : NavKey