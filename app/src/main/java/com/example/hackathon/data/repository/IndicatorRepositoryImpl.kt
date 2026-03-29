package com.example.hackathon.data.repository

import com.example.hackathon.data.local.IndicatorDao
import com.example.hackathon.data.local.IndicatorEntity
import com.example.hackathon.data.remote.WorldBankApiService
import com.example.hackathon.domain.model.IndicatorData
import com.example.hackathon.domain.model.IndicatorType
import com.google.gson.JsonArray
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class IndicatorRepositoryImpl @Inject constructor(
    private val apiService: WorldBankApiService,
    private val indicatorDao: IndicatorDao
) {
    fun getGdpGrowth(): Flow<List<IndicatorData>> = flow {
        // Try to emit from cache first
        val cached = indicatorDao.getIndicatorsByType(IndicatorType.GDP).first()
        if (cached.isNotEmpty()) {
            emit(cached.map { it.toDomain() })
        }

        try {
            val response = apiService.getGdpGrowth()
            val data = parseWorldBankResponse(response, IndicatorType.GDP)
            indicatorDao.deleteIndicatorsByType(IndicatorType.GDP)
            indicatorDao.insertIndicators(data.map { it.toEntity() })
            emit(data)
        } catch (e: Exception) {
            if (cached.isEmpty()) throw e
        }
    }

    fun getCo2Emissions(): Flow<List<IndicatorData>> = flow {
        val cached = indicatorDao.getIndicatorsByType(IndicatorType.CO2).first()
        if (cached.isNotEmpty()) {
            emit(cached.map { it.toDomain() })
        }

        try {
            val response = apiService.getCo2Emissions()
            val data = parseWorldBankResponse(response, IndicatorType.CO2)
            indicatorDao.deleteIndicatorsByType(IndicatorType.CO2)
            indicatorDao.insertIndicators(data.map { it.toEntity() })
            emit(data)
        } catch (e: Exception) {
            if (cached.isEmpty()) throw e
        }
    }

    fun getAgriculturalLand(): Flow<List<IndicatorData>> = flow {
        val cached = indicatorDao.getIndicatorsByType(IndicatorType.AGRI_LAND).first()
        if (cached.isNotEmpty()) {
            emit(cached.map { it.toDomain() })
        }

        try {
            val response = apiService.getAgriculturalLand()
            val data = parseWorldBankResponse(response, IndicatorType.AGRI_LAND)
            indicatorDao.deleteIndicatorsByType(IndicatorType.AGRI_LAND)
            indicatorDao.insertIndicators(data.map { it.toEntity() })
            emit(data)
        } catch (e: Exception) {
            if (cached.isEmpty()) throw e
        }
    }

    private fun parseWorldBankResponse(jsonArray: JsonArray, type: IndicatorType): List<IndicatorData> {
        val dataList = mutableListOf<IndicatorData>()
        if (jsonArray.size() > 1) {
            val dataElements = jsonArray.get(1).asJsonArray
            for (element in dataElements) {
                val obj = element.asJsonObject
                val value = if (obj.get("value").isJsonNull) null else obj.get("value").asDouble
                val date = obj.get("date").asString
                if (value != null) {
                    dataList.add(IndicatorData(date, value, type))
                }
            }
        }
        return dataList.sortedBy { it.year }
    }

    private fun IndicatorEntity.toDomain() = IndicatorData(year, value, type)
    private fun IndicatorData.toEntity() = IndicatorEntity(year = year, value = value, type = type)
}
