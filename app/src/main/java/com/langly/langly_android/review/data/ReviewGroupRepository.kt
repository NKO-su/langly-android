package com.langly.langly_android.review.data

import android.database.sqlite.SQLiteConstraintException
import kotlinx.coroutines.flow.Flow

sealed interface CreateGroupResult {
    data object Success : CreateGroupResult
    data object EmptyName : CreateGroupResult
    data object DuplicateName : CreateGroupResult
}

class ReviewGroupRepository(private val dao: ReviewGroupDao) {

    val groups: Flow<List<ReviewGroup>> = dao.observeAll()

    fun group(id: Long): Flow<ReviewGroup?> = dao.observeById(id)

    suspend fun create(rawName: String): CreateGroupResult {
        val name = rawName.trim()
        if (name.isEmpty()) return CreateGroupResult.EmptyName

        val group = ReviewGroup(
            name = name,
            nameKey = name.lowercase(),
            createdAt = System.currentTimeMillis()
        )

        return try {
            dao.insert(group)
            CreateGroupResult.Success
        } catch (e: SQLiteConstraintException) {
            CreateGroupResult.DuplicateName
        }
    }

    suspend fun delete(id: Long) = dao.deleteById(id)
}