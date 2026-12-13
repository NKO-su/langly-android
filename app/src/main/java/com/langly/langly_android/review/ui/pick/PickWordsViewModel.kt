package com.langly.langly_android.review.ui.pick

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.langly.langly_android.core.database.AppDatabase
import com.langly.langly_android.review.data.ReviewWordRepository
import com.langly.langly_android.vocab.data.VocabRepository
import com.langly.langly_android.vocab.data.VocabWord
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PickWordsViewModel(
    application: Application,
    private val groupId: Long
) : AndroidViewModel(application) {

    private val database = AppDatabase.getInstance(application)
    private val repository = VocabRepository(database.vocabWordDao())
    private val wordRepository = ReviewWordRepository(database.reviewWordDao())

    val words: StateFlow<List<VocabWord>?> = combine(
        repository.words,
        wordRepository.usedSourceWordIds
    ) { all, used -> all.filter { it.id !in used } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _selected = MutableStateFlow<Set<Long>>(emptySet())
    val selected: StateFlow<Set<Long>> = _selected.asStateFlow()

    private var confirming = false

    fun toggle(id: Long) {
        _selected.value = if (id in _selected.value) _selected.value - id else _selected.value + id
    }

    fun confirm(onDone: () -> Unit) {
        if (confirming || _selected.value.isEmpty()) return
        confirming = true
        viewModelScope.launch {
            wordRepository.addWords(groupId, _selected.value.toList())
            onDone()
        }
    }

    companion object {
        fun factory(application: Application, groupId: Long): ViewModelProvider.Factory =
            viewModelFactory {
                initializer { PickWordsViewModel(application, groupId) }
            }
    }
}