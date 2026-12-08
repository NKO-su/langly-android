package com.langly.langly_android.app

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
internal data object ReviewGroupListRoute : NavKey

@Serializable
internal data class ReviewGroupDetailRoute(val id: Long) : NavKey