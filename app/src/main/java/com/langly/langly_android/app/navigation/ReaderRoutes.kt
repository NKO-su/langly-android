package com.langly.langly_android.app.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
internal data object ArticleListRoute : NavKey

@Serializable
internal data class ArticleDetailRoute(val id: Long) : NavKey