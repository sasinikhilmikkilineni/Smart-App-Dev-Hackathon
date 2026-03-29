package com.example.hackathon.data.repository

import android.content.Context
import com.example.hackathon.domain.model.DowEntry
import com.example.hackathon.domain.model.PricePoint
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MarketRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val gson = Gson()

    fun getDowTop10(): List<DowEntry> {
        val jsonString = context.assets.open("dow_top10.json").bufferedReader().use { it.readText() }
        val type = object : TypeToken<List<DowEntry>>() {}.type
        return gson.fromJson(jsonString, type)
    }

    fun getMilkPrices(): List<PricePoint> {
        val jsonString = context.assets.open("milk_prices_monthly.json").bufferedReader().use { it.readText() }
        val type = object : TypeToken<List<PricePoint>>() {}.type
        return gson.fromJson(jsonString, type)
    }

    fun getGasPrices(): List<PricePoint> {
        val jsonString = context.assets.open("gas_prices_monthly.json").bufferedReader().use { it.readText() }
        val type = object : TypeToken<List<PricePoint>>() {}.type
        return gson.fromJson(jsonString, type)
    }
}
