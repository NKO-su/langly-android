package com.langly.langly_android.vocab.ui.detail

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.langly.langly_android.core.database.AppDatabase
import com.langly.langly_android.vocab.data.VocabRepository
import com.langly.langly_android.vocab.data.VocabWord
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed interface WordDetailState {
    data object Loading : WordDetailState
    data class Found(val word: VocabWord) : WordDetailState
    data object NotFound : WordDetailState
}

class WordDetailViewModel(
    application: Application,
    wordId: Long
) : AndroidViewModel(application) {

    private val repository = VocabRepository(
        AppDatabase.getInstance(application).vocabWordDao()
    )

    private val _state = MutableStateFlow<WordDetailState>(WordDetailState.Loading)
    val state: StateFlow<WordDetailState> = _state

    init {
        viewModelScope.launch {
            val word = repository.find(wordId)
            _state.value = if (word == null) {
                WordDetailState.NotFound
            } else {
                WordDetailState.Found(word)
            }
        }
    }

    fun save(note: String) {
        val current = (_state.value as? WordDetailState.Found)?.word ?: return
        val newNote = note.trim()
        viewModelScope.launch {
            repository.update(current.id, current.meaning, newNote)
            _state.value = WordDetailState.Found(current.copy(note = newNote))
        }
    }

    companion object {
        fun factory(application: Application, wordId: Long) = viewModelFactory {
            initializer { WordDetailViewModel(application, wordId) }
        }
    }
}