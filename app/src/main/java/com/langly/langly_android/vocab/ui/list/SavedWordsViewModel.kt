package com.langly.langly_android.vocab.ui.list

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.langly.langly_android.core.database.AppDatabase
import com.langly.langly_android.vocab.data.VocabRepository
import com.langly.langly_android.vocab.data.VocabWord
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val UNDO_MILLIS = 4_000L

@OptIn(ExperimentalCoroutinesApi::class)
class SavedWordsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = VocabRepository(
        AppDatabase.getInstance(application).vocabWordDao()
    )

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query

    val words: StateFlow<List<VocabWord>?> = _query
        .flatMapLatest { q ->
            if (q.isBlank()) repository.words else repository.search(q.trim())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _selectedIds = MutableStateFlow<Set<Long>>(emptySet())
    val selectedIds: StateFlow<Set<Long>> = _selectedIds

    val selectedCount: StateFlow<Int> = combine(words, _selectedIds) { list, ids ->
        list?.count { it.id in ids } ?: 0
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    private val _deletedWords = MutableStateFlow<List<VocabWord>>(emptyList())
    val deletedWords: StateFlow<List<VocabWord>> = _deletedWords

    private var undoJob: Job? = null

    fun onQueryChange(newQuery: String) {
        _query.value = newQuery
    }

    fun toggleSelected(id: Long) {
        _selectedIds.update { if (id in it) it - id else it + id }
    }

    fun clearSelection() {
        _selectedIds.value = emptySet()
    }

    fun deleteSelected() {
        val ids = _selectedIds.value
        val targets = words.value.orEmpty().filter { it.id in ids }
        if (targets.isEmpty()) return
        val targetIds = targets.map { it.id }
        viewModelScope.launch {
            repository.deleteByIds(targetIds)
            _selectedIds.update { it - targetIds.toSet() }
            showUndo(targets)
        }
    }

    fun undoDelete() {
        val restored = _deletedWords.value
        if (restored.isEmpty()) return
        undoJob?.cancel()
        _deletedWords.value = emptyList()
        viewModelScope.launch { repository.restore(restored) }
    }

    private fun showUndo(deleted: List<VocabWord>) {
        undoJob?.cancel()
        _deletedWords.value = deleted
        undoJob = viewModelScope.launch {
            delay(UNDO_MILLIS)
            _deletedWords.value = emptyList()
        }
    }

    fun updateWord(id: Long, meaning: String, note: String) {
        viewModelScope.launch { repository.update(id, meaning.trim(), note.trim()) }
    }

    fun deleteWord(id: Long) {
        _selectedIds.update { it - id }
        viewModelScope.launch { repository.delete(id) }
    }
}