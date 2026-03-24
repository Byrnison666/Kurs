package com.example.kurs.data.db

import androidx.room.TypeConverter
import com.example.kurs.data.model.DoseStatus
import com.example.kurs.data.model.DoseType

class Converters {
    @TypeConverter
    fun fromDoseType(value: DoseType): String = value.name

    @TypeConverter
    fun toDoseType(value: String): DoseType = DoseType.valueOf(value)

    @TypeConverter
    fun fromDoseStatus(value: DoseStatus): String = value.name

    @TypeConverter
    fun toDoseStatus(value: String): DoseStatus = DoseStatus.valueOf(value)
}
