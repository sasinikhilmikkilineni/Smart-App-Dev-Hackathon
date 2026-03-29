package com.example.hackathon.ui.market

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hackathon.data.repository.MarketRepository
import com.example.hackathon.domain.model.DowEntry
import com.example.hackathon.domain.model.PricePoint
import com.example.hackathon.domain.model.MarketData
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MarketViewModel @Inject constructor(
    private val repository: MarketRepository
) : ViewModel() {

    private val _marketData = MutableStateFlow<MarketData?>(null)
    val marketData: StateFlow<MarketData?> = _marketData

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    init {
        loadAllData()
    }

    private fun loadAllData() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val dow = repository.getDowTop10()
                val milk = repository.getMilkPrices()
                val gas = repository.getGasPrices()
                _marketData.value = MarketData(dow, milk, gas)
            } catch (e: Exception) {
                // Handle error
            } finally {
                _isLoading.value = false
            }
        }
    }
}
