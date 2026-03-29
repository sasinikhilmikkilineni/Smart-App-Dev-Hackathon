package com.example.hackathon.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.hackathon.domain.model.IndicatorType

@Entity(tableName = "indicators")
data class IndicatorEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val year: String,
    val value: Double,
    val type: IndicatorType
)
