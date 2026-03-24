package com.example.kurs.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kurs.data.model.DoseLog
import com.example.kurs.data.model.DoseStatus
import com.example.kurs.data.model.Medication
import com.example.kurs.data.repository.MedicationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: MedicationRepository
) : ViewModel() {

    data class DoseItem(
        val doseLog: DoseLog,
        val medication: Medication,
        val status: DoseStatus
    )

    private val _today = MutableStateFlow(LocalDate.now())

    val todayDoses: StateFlow<List<DoseItem>> = combine(
        _today,
        repository.getActiveMedications()
    ) { today, meds ->
        today to meds
    }.flatMapLatest { (today, meds) ->
        repository.getDosesForDay(today).map { doses ->
            doses.mapNotNull { dose ->
                val med = meds.find { it.id == dose.medicationId } ?: return@mapNotNull null
                val currentStatus = computeStatus(dose)
                DoseItem(dose, med, currentStatus)
            }.sortedBy { it.doseLog.scheduledTimeMinutes }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private fun computeStatus(dose: DoseLog): DoseStatus {
        if (dose.status == DoseStatus.TAKEN) return DoseStatus.TAKEN
        val nowMinutes = LocalTime.now().hour * 60 + LocalTime.now().minute
        val doseDate = LocalDate.ofEpochDay(dose.scheduledDateEpochDay)
        return if (dose.scheduledTimeMinutes < nowMinutes && LocalDate.now() == doseDate) {
            DoseStatus.MISSED
        } else {
            dose.status
        }
    }

    fun markTaken(doseId: Long) = viewModelScope.launch {
        repository.markDoseTaken(doseId)
    }

    fun markMissed(doseId: Long) = viewModelScope.launch {
        repository.markDoseMissed(doseId)
    }
}
