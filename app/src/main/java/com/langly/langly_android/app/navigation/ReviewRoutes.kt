package com.langly.langly_android.app.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
internal data object ReviewGroupListRoute : NavKey

@Serializable
internal data class ReviewGroupDetailRoute(val id: Long) : NavKey

@Serializable
data class PickWordsRoute(val groupId: Long) : NavKey

@Serializable
internal data class ReviewSessionRoute(val groupId: Long) : NavKey