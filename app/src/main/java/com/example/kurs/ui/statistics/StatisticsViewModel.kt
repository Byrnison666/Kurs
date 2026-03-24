package com.example.kurs.ui.statistics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kurs.data.repository.MedicationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class StatisticsViewModel @Inject constructor(
    private val repository: MedicationRepository
) : ViewModel() {

    data class StatsData(
        val weekPercent: Float,
        val monthPercent: Float,
        val weekTaken: Int,
        val weekTotal: Int,
        val monthTaken: Int,
        val monthTotal: Int
    )

    val stats: StateFlow<StatsData> = combine(
        repository.getTakenCountForRange(LocalDate.now().minusDays(6), LocalDate.now()),
        repository.getTotalScheduledForRange(LocalDate.now().minusDays(6), LocalDate.now()),
        repository.getTakenCountForRange(LocalDate.now().minusDays(29), LocalDate.now()),
        repository.getTotalScheduledForRange(LocalDate.now().minusDays(29), LocalDate.now())
    ) { weekTaken, weekTotal, monthTaken, monthTotal ->
        StatsData(
            weekPercent = if (weekTotal > 0) weekTaken.toFloat() / weekTotal else 0f,
            monthPercent = if (monthTotal > 0) monthTaken.toFloat() / monthTotal else 0f,
            weekTaken = weekTaken,
            weekTotal = weekTotal,
            monthTaken = monthTaken,
            monthTotal = monthTotal
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        StatsData(0f, 0f, 0, 0, 0, 0)
    )
}
