package com.langly.langly_android.vocab.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.langly.langly_android.core.database.AppDatabase
import com.langly.langly_android.vocab.data.VocabWord
import com.langly.langly_android.vocab.data.joinMeanings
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

    private val dao = AppDatabase.getInstance(application).vocabWordDao()

    private val _state = MutableStateFlow<WordDetailState>(WordDetailState.Loading)
    val state: StateFlow<WordDetailState> = _state

    init {
        viewModelScope.launch {
            val word = dao.getById(wordId)
            _state.value = if (word == null) {
                WordDetailState.NotFound
            } else {
                WordDetailState.Found(word)
            }
        }
    }

    fun save(meaning: String, note: String) {
        val current = (_state.value as? WordDetailState.Found)?.word ?: return
        val newMeaning = joinMeanings(meaning.split("\n"))
        val newNote = note.trim()
        viewModelScope.launch {
            dao.update(current.id, newMeaning, newNote)
            _state.value = WordDetailState.Found(
                current.copy(meaning = newMeaning, note = newNote)
            )
        }
    }

    companion object {
        fun factory(application: Application, wordId: Long) = viewModelFactory {
            initializer { WordDetailViewModel(application, wordId) }
        }
    }
}