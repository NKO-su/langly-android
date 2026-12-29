package com.langly.langly_android.article.data

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface ArticleApi {

    @GET("api/articles")
    suspend fun getArticles(
        @Query("cursor") cursor: Long?,
        @Query("size") size: Int = 10,
        @Query("category") category: ArticleCategory? = null
    ): ArticlePageResponse

    @GET("api/articles/{id}")
    suspend fun getArticle(@Path("id") id: Long): ArticleDetail
}