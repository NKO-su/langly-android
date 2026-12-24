package com.langly.langly_android.review.ui.session

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.langly.langly_android.core.database.AppDatabase
import com.langly.langly_android.review.data.ReviewWordItem
import com.langly.langly_android.review.data.ReviewWordRepository
import com.langly.langly_android.review.domain.ReviewQueue
import com.langly.langly_android.review.domain.ReviewSchedule
import com.langly.langly_android.review.domain.SessionCard
import com.langly.langly_android.review.domain.Sm2Scheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface SessionUiState {
    data object Loading : SessionUiState
    data object Empty : SessionUiState
    data class Asking(val item: ReviewWordItem, val remaining: Int) : SessionUiState
    data class Revealed(
        val item: ReviewWordItem,
        val typed: String,
        val remaining: Int
    ) : SessionUiState
    data object Finished : SessionUiState
}

class ReviewSessionViewModel(
    application: Application,
    private val groupId: Long
) : AndroidViewModel(application) {

    private val repository = ReviewWordRepository(
        AppDatabase.getInstance(application).reviewWordDao()
    )

    private var queue: ReviewQueue? = null
    private var grading = false

    private val _state = MutableStateFlow<SessionUiState>(SessionUiState.Loading)
    val state: StateFlow<SessionUiState> = _state.asStateFlow()

    init {
        load()
    }

    private fun load() {
        viewModelScope.launch {
            val items = repository.dueWords(groupId, System.currentTimeMillis())
            if (items.isEmpty()) {
                _state.value = SessionUiState.Empty
            } else {
                queue = ReviewQueue(items.shuffled())
                showNext()
            }
        }
    }

    fun reveal(typed: String) {
        val asking = _state.value as? SessionUiState.Asking ?: return
        _state.value = SessionUiState.Revealed(asking.item, typed, asking.remaining)
    }

    fun grade(level: Int) {
        val activeQueue = queue ?: return
        val revealed = _state.value as? SessionUiState.Revealed ?: return
        if (grading) return
        grading = true

        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val left = activeQueue.rate(level)
            repository.logGrade(revealed.item.id, level, now, completed = left != null)
            if (left != null) reschedule(left, now)
            showNext()
            grading = false
        }
    }

    private suspend fun reschedule(card: SessionCard, now: Long) {
        val firstLevel = card.firstLevel ?: return
        val word = repository.find(card.item.id) ?: return
        val next = Sm2Scheduler.next(
            old = ReviewSchedule(word.easeFactor, word.intervalDays, word.repetitions, word.dueAt),
            firstLevel = firstLevel,
            now = now
        )
        repository.update(
            word.copy(
                easeFactor = next.easeFactor,
                intervalDays = next.intervalDays,
                repetitions = next.repetitions,
                dueAt = next.dueAt
            )
        )
    }

    private fun showNext() {
        val card = queue?.current
        _state.value = if (card == null) {
            SessionUiState.Finished
        } else {
            SessionUiState.Asking(card.item, queue?.remaining ?: 0)
        }
    }

    companion object {
        fun factory(application: Application, groupId: Long): ViewModelProvider.Factory =
            viewModelFactory {
                initializer { ReviewSessionViewModel(application, groupId) }
            }
    }
}