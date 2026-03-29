package com.example.hackathon.ui.esg

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hackathon.data.repository.IndicatorRepositoryImpl
import com.example.hackathon.domain.model.IndicatorData
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EsgViewModel @Inject constructor(
    private val repository: IndicatorRepositoryImpl
) : ViewModel() {

    private val _gdpData = MutableStateFlow<List<IndicatorData>>(emptyList())
    val gdpData: StateFlow<List<IndicatorData>> = _gdpData

    private val _co2Data = MutableStateFlow<List<IndicatorData>>(emptyList())
    val co2Data: StateFlow<List<IndicatorData>> = _co2Data

    private val _agriData = MutableStateFlow<List<IndicatorData>>(emptyList())
    val agriData: StateFlow<List<IndicatorData>> = _agriData

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    init {
        fetchAllData()
    }

    fun fetchAllData() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            launch {
                repository.getGdpGrowth()
                    .catch { _error.value = it.message }
                    .collect { _gdpData.value = it }
            }
            
            launch {
                repository.getCo2Emissions()
                    .catch { _error.value = it.message }
                    .collect { _co2Data.value = it }
            }
            
            launch {
                repository.getAgriculturalLand()
                    .catch { _error.value = it.message }
                    .collect { 
                        _agriData.value = it
                        _isLoading.value = false
                    }
            }
        }
    }
}
