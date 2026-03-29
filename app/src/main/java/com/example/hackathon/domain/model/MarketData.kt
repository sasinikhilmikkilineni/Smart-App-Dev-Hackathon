package com.example.hackathon.domain.model

data class MarketData(
    val dowTop10: List<DowEntry>,
    val milkPrices: List<PricePoint>,
    val gasPrices: List<PricePoint>
)

data class DowEntry(
    val name: String,
    val value: Float
)

data class PricePoint(
    val date: String,
    val price: Float
)
