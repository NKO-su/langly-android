package com.langly.langly_android.article.data

import com.langly.langly_android.core.network.RetrofitInstance

class ArticleRepository(
    private val api: ArticleApi = RetrofitInstance.retrofit.create(ArticleApi::class.java)
) {

    suspend fun getArticles(cursor: Long?, category: ArticleCategory?): ArticlePageResponse =
        api.getArticles(cursor = cursor, category = category)

    suspend fun getArticle(id: Long): ArticleDetail = api.getArticle(id)
}