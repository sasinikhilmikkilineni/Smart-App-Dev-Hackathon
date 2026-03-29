package com.example.hackathon.data.local

import androidx.room.TypeConverter
import com.example.hackathon.domain.model.IndicatorType

class Converters {
    @TypeConverter
    fun fromIndicatorType(value: IndicatorType): String {
        return value.name
    }

    @TypeConverter
    fun toIndicatorType(value: String): IndicatorType {
        return IndicatorType.valueOf(value)
    }
}
