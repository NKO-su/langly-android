package com.langly.langly_android.home.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.langly.langly_android.core.database.AppDatabase
import com.langly.langly_android.home.domain.HeatmapData
import com.langly.langly_android.home.domain.ReviewHeatmap
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import java.time.ZoneId

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.getInstance(application).reviewLogDao()
    private val zone = ZoneId.systemDefault()
    private val today = MutableStateFlow(LocalDate.now(zone))

    val heatmap: StateFlow<HeatmapData?> = today
        .flatMapLatest { date ->
            dao.observeCompleted(ReviewHeatmap.rangeStartMillis(date, zone))
                .map { ReviewHeatmap.build(it, date, zone) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun refreshToday() {
        today.value = LocalDate.now(zone)
    }

    companion object {
        fun factory(application: Application): ViewModelProvider.Factory =
            viewModelFactory {
                initializer { HomeViewModel(application) }
            }
    }
}