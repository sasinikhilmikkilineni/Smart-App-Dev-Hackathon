package com.example.hackathon.domain.model

data class IndicatorData(
    val year: String,
    val value: Double,
    val type: IndicatorType
)

enum class IndicatorType {
    GDP, CO2, AGRI_LAND
}
