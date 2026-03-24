package com.example.kurs.ui.add

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kurs.data.model.DoseType
import com.example.kurs.data.model.Medication
import com.example.kurs.data.repository.MedicationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddMedicationViewModel @Inject constructor(
    private val repository: MedicationRepository
) : ViewModel() {

    var name by mutableStateOf("")
    var type by mutableStateOf(DoseType.TABLET)
    var dosage by mutableStateOf("")
    var timesPerDay by mutableIntStateOf(1)
    var startTimeHour by mutableIntStateOf(8)
    var startTimeMinute by mutableIntStateOf(0)
    // Выбранные дни недели (1=Пн..7=Вс). Пустой набор = каждый день.
    var selectedDays by mutableStateOf<Set<Int>>(emptySet())

    private val _saved = MutableSharedFlow<Unit>()
    val saved = _saved.asSharedFlow()

    val isValid: Boolean get() = name.isNotBlank() && dosage.isNotBlank()

    fun save() = viewModelScope.launch {
        if (!isValid) return@launch
        val medication = Medication(
            name = name.trim(),
            type = type,
            dosage = dosage.trim(),
            timesPerDay = timesPerDay,
            startTimeMinutes = startTimeHour * 60 + startTimeMinute,
            scheduledDays = selectedDays.sorted().joinToString(",")
        )
        repository.addMedication(medication)
        _saved.emit(Unit)
    }
}
