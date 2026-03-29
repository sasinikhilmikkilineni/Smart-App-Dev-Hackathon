package com.example.hackathon.data.remote

import com.google.gson.JsonArray
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface WorldBankApiService {
    @GET("country/{country}/indicator/NY.GDP.MKTP.KD.ZG")
    suspend fun getGdpGrowth(
        @Path("country") country: String = "WLD",
        @Query("format") format: String = "json",
        @Query("per_page") perPage: Int = 50
    ): JsonArray

    @GET("country/{country}/indicator/EN.GHG.CO2.AG.MT.CE.AR5")
    suspend fun getCo2Emissions(
        @Path("country") country: String = "WLD",
        @Query("format") format: String = "json",
        @Query("per_page") perPage: Int = 50
    ): JsonArray

    @GET("country/{country}/indicator/AG.LND.AGRI.ZS")
    suspend fun getAgriculturalLand(
        @Path("country") country: String = "WLD",
        @Query("format") format: String = "json",
        @Query("per_page") perPage: Int = 50
    ): JsonArray
}
