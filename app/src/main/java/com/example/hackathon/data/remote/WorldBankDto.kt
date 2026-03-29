package com.example.hackathon.data.remote

import com.google.gson.annotations.SerializedName

data class WorldBankResponse(
    val metadata: WorldBankMetadata? = null,
    val data: List<WorldBankIndicator>? = null
)

data class WorldBankMetadata(
    val page: Int,
    val pages: Int,
    val perPage: String,
    val total: Int
)

data class WorldBankIndicator(
    val indicator: IndicatorInfo,
    val country: CountryInfo,
    val value: Double?,
    val date: String
)

data class IndicatorInfo(
    val id: String,
    val value: String
)

data class CountryInfo(
    val id: String,
    val value: String
)
