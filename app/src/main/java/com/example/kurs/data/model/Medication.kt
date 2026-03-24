package com.example.kurs.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "medications")
data class Medication(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: DoseType,
    val dosage: String,
    val timesPerDay: Int,
    val startTimeMinutes: Int,
    val isActive: Boolean = true,
    // Дни недели через запятую: "1,2,3,4,5,6,7" (1=Пн..7=Вс). Пусто = каждый день.
    val scheduledDays: String = ""
)
