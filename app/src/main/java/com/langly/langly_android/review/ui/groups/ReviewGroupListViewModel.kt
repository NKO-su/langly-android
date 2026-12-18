package com.langly.langly_android.review.ui.groups

import com.langly.langly_android.review.data.ReviewWordRepository
import com.langly.langly_android.review.data.ReviewGroupCount
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.ExperimentalCoroutinesApi
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.langly.langly_android.core.database.AppDatabase
import com.langly.langly_android.review.data.CreateGroupResult
import com.langly.langly_android.review.data.ReviewGroup
import com.langly.langly_android.review.data.ReviewGroupRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class NameError { EMPTY, DUPLICATE }

class ReviewViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getInstance(application)
    private val repository = ReviewGroupRepository(database.reviewGroupDao())
    private val wordRepository = ReviewWordRepository(database.reviewWordDao())

    private val now = MutableStateFlow(System.currentTimeMillis())

    val groups: StateFlow<List<ReviewGroup>?> = repository.groups
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val counts: StateFlow<Map<Long, ReviewGroupCount>> = now
        .flatMapLatest { wordRepository.counts(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    fun refreshNow() {
        now.value = System.currentTimeMillis()
    }

    private val _nameError = MutableStateFlow<NameError?>(null)
    val nameError: StateFlow<NameError?> = _nameError.asStateFlow()

    fun clearNameError() {
        _nameError.value = null
    }

    fun createGroup(rawName: String, onCreated: () -> Unit) {
        viewModelScope.launch {
            when (repository.create(rawName)) {
                CreateGroupResult.Success -> {
                    _nameError.value = null
                    onCreated()
                }
                CreateGroupResult.EmptyName -> _nameError.value = NameError.EMPTY
                CreateGroupResult.DuplicateName -> _nameError.value = NameError.DUPLICATE
            }
        }
    }
}