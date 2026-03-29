package com.example.hackathon.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.hackathon.domain.model.IndicatorType
import kotlinx.coroutines.flow.Flow

@Dao
interface IndicatorDao {
    @Query("SELECT * FROM indicators WHERE type = :type ORDER BY year ASC")
    fun getIndicatorsByType(type: IndicatorType): Flow<List<IndicatorEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIndicators(indicators: List<IndicatorEntity>)

    @Query("DELETE FROM indicators WHERE type = :type")
    suspend fun deleteIndicatorsByType(type: IndicatorType)
}
