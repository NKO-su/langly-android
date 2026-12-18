package com.langly.langly_android.review.ui.detail

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.langly.langly_android.core.database.AppDatabase
import com.langly.langly_android.review.data.ReviewGroup
import com.langly.langly_android.review.data.ReviewGroupRepository
import com.langly.langly_android.review.data.ReviewWordItem
import com.langly.langly_android.review.data.ReviewWordRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ReviewGroupDetailViewModel(
    application: Application,
    private val groupId: Long
) : AndroidViewModel(application) {

    private val database = AppDatabase.getInstance(application)
    private val groupRepository = ReviewGroupRepository(database.reviewGroupDao())
    private val wordRepository = ReviewWordRepository(database.reviewWordDao())

    val group: StateFlow<ReviewGroup?> = groupRepository.group(groupId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val words: StateFlow<List<ReviewWordItem>?> = wordRepository.wordsOf(groupId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val now = MutableStateFlow(System.currentTimeMillis())

    val dueCount: StateFlow<Int?> = combine(words, now) { list, time ->
        list?.count { it.dueAt <= time }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private var deleting = false

    fun refreshNow() {
        now.value = System.currentTimeMillis()
    }

    fun removeWord(id: Long) {
        viewModelScope.launch {
            wordRepository.remove(id)
        }
    }

    fun deleteGroup(onDeleted: () -> Unit) {
        if (deleting) return
        deleting = true
        viewModelScope.launch {
            groupRepository.delete(groupId)
            onDeleted()
        }
    }

    companion object {
        fun factory(application: Application, groupId: Long): ViewModelProvider.Factory =
            viewModelFactory {
                initializer { ReviewGroupDetailViewModel(application, groupId) }
            }
    }
}