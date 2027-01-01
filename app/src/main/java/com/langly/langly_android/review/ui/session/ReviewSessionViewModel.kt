package com.langly.langly_android.review.ui.session

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.langly.langly_android.core.database.AppDatabase
import com.langly.langly_android.review.data.ReviewWord
import com.langly.langly_android.review.data.ReviewWordItem
import com.langly.langly_android.review.data.ReviewWordRepository
import com.langly.langly_android.review.domain.FsrsCard
import com.langly.langly_android.review.domain.FsrsScheduler
import com.langly.langly_android.review.domain.LEARN_AHEAD_MILLIS
import com.langly.langly_android.review.domain.ReviewQueue
import com.langly.langly_android.review.domain.SessionCard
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

    private val scheduler = FsrsScheduler()
    private var queue: ReviewQueue? = null
    private var current: SessionCard? = null
    private var grading = false

    private val _state = MutableStateFlow<SessionUiState>(SessionUiState.Loading)
    val state: StateFlow<SessionUiState> = _state.asStateFlow()

    init {
        load()
    }

    private fun load() {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val cards = repository.dueWords(groupId, now, now + LEARN_AHEAD_MILLIS)
                .shuffled()
                .mapNotNull { item ->
                    repository.find(item.id)?.let { SessionCard(item, it.toFsrsCard()) }
                }
            if (cards.isEmpty()) {
                _state.value = SessionUiState.Empty
            } else {
                queue = ReviewQueue(cards)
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
        val card = current ?: return
        if (_state.value !is SessionUiState.Revealed) return
        if (grading) return
        grading = true

        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val next = scheduler.next(card.schedule, level, now)
            val finished = activeQueue.update(card, next)
            repository.find(card.item.id)?.let { word ->
                repository.update(word.withSchedule(next))
                repository.logGrade(card.item.id, level, now, completed = finished)
            }
            showNext()
            grading = false
        }
    }

    private fun showNext() {
        val activeQueue = queue ?: return
        val card = activeQueue.next(System.currentTimeMillis())
        current = card
        _state.value = if (card == null) {
            SessionUiState.Finished
        } else {
            SessionUiState.Asking(card.item, activeQueue.remaining)
        }
    }

    private fun ReviewWord.toFsrsCard() = FsrsCard(
        dueAt = dueAt,
        state = state,
        step = step,
        stability = stability,
        difficulty = difficulty,
        lastReviewAt = lastReviewAt
    )

    private fun ReviewWord.withSchedule(schedule: FsrsCard) = copy(
        dueAt = schedule.dueAt,
        state = schedule.state,
        step = schedule.step,
        stability = schedule.stability,
        difficulty = schedule.difficulty,
        lastReviewAt = schedule.lastReviewAt
    )

    companion object {
        fun factory(application: Application, groupId: Long): ViewModelProvider.Factory =
            viewModelFactory {
                initializer { ReviewSessionViewModel(application, groupId) }
            }
    }
}