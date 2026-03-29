package com.example.hackathon.data.repository

import android.content.Context
import android.util.Log
import com.example.hackathon.domain.model.KnowledgeChunk
import com.example.hackathon.domain.model.RagResponse
import com.example.hackathon.domain.model.AssistantResult
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.firstOrNull
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RagRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val indicatorRepository: IndicatorRepositoryImpl,
    private val marketRepository: MarketRepository,
    private val dmvRepository: DmvRepository
) {
    private val gson = Gson()
    private val TAG = "RagOrchestrator"
    
    private fun getKnowledgeBase(fileName: String): List<KnowledgeChunk> {
        return try {
            val jsonString = context.assets.open(fileName).bufferedReader().use { it.readText() }
            val type = object : TypeToken<Map<String, List<KnowledgeChunk>>>() {}.type
            val map: Map<String, List<KnowledgeChunk>> = gson.fromJson(jsonString, type)
            map["chunks"] ?: emptyList()
        } catch (e: Exception) {
            Log.e(TAG, "Error loading knowledge base: $fileName", e)
            emptyList()
        }
    }

    suspend fun performMarketRagQuery(query: String?): RagResponse {
        if (query == null) {
            return RagResponse("", emptyList(), "Please provide a valid question.", emptyList())
        }
        
        Log.d(TAG, "Market/Food RAG Query: $query")
        val queryLower = query.lowercase()
        
        val knowledgeBase = mutableListOf<KnowledgeChunk>()
        
        try {
            // 1. Add World Bank API Data
            if (queryLower.contains("gdp") || queryLower.contains("growth")) {
                indicatorRepository.getGdpGrowth().firstOrNull()?.lastOrNull()?.let { latest ->
                    knowledgeBase.add(KnowledgeChunk("api_gdp", "World Bank API", latest.year, "GDP Growth", listOf("Economy"), 
                        "The latest global GDP growth rate in ${latest.year} is ${String.format(Locale.US, "%.2f", latest.value)}%."))
                }
            }
            if (queryLower.contains("co2") || queryLower.contains("emission")) {
                indicatorRepository.getCo2Emissions().firstOrNull()?.lastOrNull()?.let { latest ->
                    knowledgeBase.add(KnowledgeChunk("api_co2", "World Bank API", latest.year, "CO2 Emissions", listOf("Environment"), 
                        "The latest agricultural CO2 emissions recorded in ${latest.year} is ${String.format(Locale.US, "%.2f", latest.value)} kt."))
                }
            }
            if (queryLower.contains("agri") || queryLower.contains("land")) {
                indicatorRepository.getAgriculturalLand().firstOrNull()?.lastOrNull()?.let { latest ->
                    knowledgeBase.add(KnowledgeChunk("api_agri", "World Bank API", latest.year, "Agricultural Land", listOf("Agriculture"), 
                        "The latest global agricultural land percentage in ${latest.year} is ${String.format(Locale.US, "%.2f", latest.value)}%."))
                }
            }
            
            // 2. Add Market Research Data (DOW, Milk, Gas)
            if (queryLower.contains("dow") || queryLower.contains("stock") || queryLower.contains("company") || queryLower.contains("market")) {
                marketRepository.getDowTop10().forEach { entry ->
                    knowledgeBase.add(KnowledgeChunk("dow_${entry.name}", "DOW 30 Data", "2024", entry.name, listOf("Market", "Stocks"),
                        "${entry.name} is one of the top 10 stocks in the DOW, with a value of ${entry.value}."))
                }
            }
            
            if (queryLower.contains("milk") || queryLower.contains("gas") || queryLower.contains("price")) {
                marketRepository.getMilkPrices().lastOrNull()?.let { latest ->
                    knowledgeBase.add(KnowledgeChunk("milk_price", "Market Data", "2024", "Milk Price", listOf("Prices"),
                        "As of ${latest.date}, the average milk price is $${latest.price}."))
                }
                marketRepository.getGasPrices().lastOrNull()?.let { latest ->
                    knowledgeBase.add(KnowledgeChunk("gas_price", "Market Data", "2024", "Gas Price", listOf("Prices"),
                        "As of ${latest.date}, the average gas price is $${latest.price}."))
                }
            }

            // 3. Add PDF Chunks (Food Security 2023 & 2024)
            knowledgeBase.addAll(getKnowledgeBase("food_security_data.json"))
            knowledgeBase.addAll(getKnowledgeBase("report_chunks.json"))
            
        } catch (e: Exception) {
            Log.e(TAG, "Error building knowledge base", e)
        }

        return processRetrieval(query, knowledgeBase)
    }

    suspend fun performDmvRagQuery(query: String?): AssistantResult? {
        if (query == null) return null
        Log.d(TAG, "DMV RAG Query: $query")
        delay(5000) // 5 seconds latency for DMV
        return dmvRepository.searchHandbook(query)
    }

    private suspend fun processRetrieval(query: String, knowledgeBase: List<KnowledgeChunk>): RagResponse {
        val queryLower = query.lowercase()
        delay(2000) // Increased retrieval delay
        
        val queryWords = queryLower.split(" ").filter { it.length > 3 }
        val scoredChunks = knowledgeBase.map { chunk ->
            var score = 0
            queryWords.forEach { word ->
                val text = chunk.text?.lowercase() ?: ""
                val title = chunk.title?.lowercase() ?: ""
                if (text.contains(word)) score += 2
                if (title.contains(word)) score += 3
            }
            chunk to score
        }.filter { it.second > 0 }
         .sortedByDescending { it.second }
         .map { it.first }
         .take(5)

        delay(3000) // Increased generation delay (Total 5 seconds)
        val generatedAnswer = if (scoredChunks.isNotEmpty()) {
            val contextText = scoredChunks.joinToString("\n\n") { "[${it.source}]: ${it.text}" }
            "Based on the mandatory sources, here is what I found:\n\n$contextText"
        } else {
            "This answer is not supported by the current APIs and PDFs provided."
        }

        return RagResponse(query, scoredChunks, generatedAnswer, scoredChunks.map { it.source }.distinct())
    }
}
