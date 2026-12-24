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
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import java.time.ZoneId

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.getInstance(application).reviewLogDao()
    private val zone = ZoneId.systemDefault()
    private val today = LocalDate.now(zone)

    val heatmap: StateFlow<HeatmapData?> = dao
        .observeCompleted(ReviewHeatmap.rangeStartMillis(today, zone))
        .map { ReviewHeatmap.build(it, today, zone) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    companion object {
        fun factory(application: Application): ViewModelProvider.Factory =
            viewModelFactory {
                initializer { HomeViewModel(application) }
            }
    }
}