package com.example.kurs.data.repository

import com.example.kurs.data.db.DoseLogDao
import com.example.kurs.data.db.MedicationDao
import com.example.kurs.data.model.DoseLog
import com.example.kurs.data.model.DoseStatus
import com.example.kurs.data.model.Medication
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import javax.inject.Inject

class MedicationRepository @Inject constructor(
    private val medicationDao: MedicationDao,
    private val doseLogDao: DoseLogDao
) {
    fun getActiveMedications(): Flow<List<Medication>> = medicationDao.getActiveMedications()

    fun getAllMedications(): Flow<List<Medication>> = medicationDao.getAllMedications()

    suspend fun addMedication(medication: Medication): Long {
        val id = medicationDao.insert(medication)
        generateDosesForMedication(medication.copy(id = id), LocalDate.now(), 30)
        return id
    }

    suspend fun generateDosesForMedication(med: Medication, from: LocalDate, days: Int) {
        val doses = mutableListOf<DoseLog>()
        val today = LocalDate.now()
        val scheduledDaySet: Set<Int>? = if (med.scheduledDays.isBlank()) null
            else med.scheduledDays.split(",").mapNotNull { it.trim().toIntOrNull() }.toSet()
        repeat(days) { dayOffset ->
            val date = from.plusDays(dayOffset.toLong())
            if (scheduledDaySet != null && date.dayOfWeek.value !in scheduledDaySet) return@repeat
            val intervalMinutes = if (med.timesPerDay > 1) (24 * 60) / med.timesPerDay else 0
            repeat(med.timesPerDay) { doseIndex ->
                val timeMinutes = med.startTimeMinutes + doseIndex * intervalMinutes
                doses.add(
                    DoseLog(
                        medicationId = med.id,
                        scheduledDateEpochDay = date.toEpochDay(),
                        scheduledTimeMinutes = timeMinutes % (24 * 60),
                        status = if (date.isBefore(today)) DoseStatus.MISSED else DoseStatus.UPCOMING
                    )
                )
            }
        }
        doseLogDao.insertAll(doses)
    }

    fun getDosesForDay(date: LocalDate): Flow<List<DoseLog>> =
        doseLogDao.getDosesForDay(date.toEpochDay())

    fun getDosesForRange(from: LocalDate, to: LocalDate): Flow<List<DoseLog>> =
        doseLogDao.getDosesForRange(from.toEpochDay(), to.toEpochDay())

    suspend fun markDoseTaken(doseId: Long) =
        doseLogDao.updateStatus(doseId, DoseStatus.TAKEN, System.currentTimeMillis())

    suspend fun markDoseMissed(doseId: Long) =
        doseLogDao.updateStatus(doseId, DoseStatus.MISSED, null)

    fun getTakenCountForRange(from: LocalDate, to: LocalDate): Flow<Int> =
        doseLogDao.getTakenCountForRange(from.toEpochDay(), to.toEpochDay())

    fun getTotalScheduledForRange(from: LocalDate, to: LocalDate): Flow<Int> =
        doseLogDao.getTotalScheduledForRange(from.toEpochDay(), to.toEpochDay())

    suspend fun deactivateMedication(id: Long) = medicationDao.deactivate(id)
}
