package com.langly.langly_android.home.ui

import android.app.Application
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import com.langly.langly_android.home.domain.HeatmapDay
import java.time.format.DateTimeFormatter

private val CellSize = 14.dp
private val CellGap = 3.dp
private val DateFormat = DateTimeFormatter.ofPattern("dd/MM/yyyy")

@Composable
fun HomeScreen(modifier: Modifier = Modifier) {
    val application = LocalContext.current.applicationContext as Application
    val viewModel: HomeViewModel = viewModel(factory = HomeViewModel.factory(application))
    val data by viewModel.heatmap.collectAsState()
    var selected by remember { mutableStateOf<HeatmapDay?>(null) }

    LifecycleResumeEffect(viewModel) {
        viewModel.refreshToday()
        onPauseOrDispose { }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("Thống kê ôn tập", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(12.dp))

        val current = data
        if (current == null) {
            Text("Đang tải...")
        } else {
            Text(
                "${current.total} lượt từ ôn xong trong ${current.activeDays} ngày ",
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(12.dp))

            LazyRow(
                reverseLayout = true,
                horizontalArrangement = Arrangement.spacedBy(CellGap),
                contentPadding = PaddingValues(0.dp)
            ) {
                items(current.weeks.reversed()) { week ->
                    Column(verticalArrangement = Arrangement.spacedBy(CellGap)) {
                        week.forEach { day -> HeatCell(day) { selected = it } }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            selected?.let { day ->
                Text(
                    "${day.date.format(DateFormat)}: ${day.count} từ đã ôn xong",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
private fun HeatCell(day: HeatmapDay?, onClick: (HeatmapDay) -> Unit) {
    val base = MaterialTheme.colorScheme.primary
    val color = when {
        day == null -> Color.Transparent
        day.level == 0 -> MaterialTheme.colorScheme.surfaceVariant
        else -> base.copy(alpha = 0.25f + 0.25f * (day.level - 1))
    }
    val modifier = Modifier
        .size(CellSize)
        .clip(RoundedCornerShape(3.dp))
        .background(color)
    if (day == null) {
        Box(modifier)
    } else {
        Box(modifier.clickable { onClick(day) })
    }
}