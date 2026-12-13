package com.langly.langly_android.vocab.data

import kotlinx.coroutines.flow.Flow

class VocabRepository(private val dao: VocabWordDao) {

    val words: Flow<List<VocabWord>> = dao.getAll()

    fun search(query: String): Flow<List<VocabWord>> = dao.search(query)

    suspend fun find(id: Long): VocabWord? = dao.getById(id)

    suspend fun countByWord(word: String): Int = dao.countByWord(word)

    suspend fun add(word: VocabWord): Long = dao.insert(word)

    suspend fun restore(words: List<VocabWord>) = dao.insertAll(words)

    suspend fun update(id: Long, meaning: String, note: String) = dao.update(id, meaning, note)

    suspend fun delete(id: Long) = dao.delete(id)

    suspend fun deleteByIds(ids: List<Long>) = dao.deleteByIds(ids)
}