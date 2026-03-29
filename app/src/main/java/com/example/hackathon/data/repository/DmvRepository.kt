package com.example.hackathon.data.repository

import android.content.Context
import android.util.Log
import com.example.hackathon.domain.model.AssistantResult
import com.example.hackathon.domain.model.HandbookTopic
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

data class DmvDataWrapper(
    @SerializedName("handbook") val handbook: List<HandbookTopic>
)

@Singleton
class DmvRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val gson = Gson()
    private val TAG = "DmvRepository"

    private var cachedHandbook: List<HandbookTopic>? = null

    private fun loadData(): DmvDataWrapper? {
        return try {
            val jsonString = readJsonFromAssets("dmv_data.json")
            gson.fromJson(jsonString, DmvDataWrapper::class.java)
        } catch (e: Exception) {
            Log.e(TAG, "Error loading DMV data", e)
            null
        }
    }

    fun getHandbookTopics(): List<HandbookTopic> {
        if (cachedHandbook != null) return cachedHandbook!!
        val data = loadData()
        val handbook = data?.handbook ?: emptyList()
        cachedHandbook = handbook
        Log.d(TAG, "Loaded ${handbook.size} topics from handbook")
        return handbook
    }

    /**
     * Performs a thorough search of the handbook content.
     * Mimics a RAG retrieval system by scoring topics based on keyword matches,
     * proximity, and specific domain importance (like BAC or Speed Limits).
     */
    fun searchHandbook(query: String): AssistantResult? {
        val topics = getHandbookTopics()
        val queryLower = query.lowercase().trim()
        
        Log.d(TAG, "Thorough search for: $queryLower")

        // Refined stop words - kept terms like 'minimum', 'limit', 'drive', 'percentage'
        val stopWords = setOf("the", "and", "a", "to", "in", "is", "of", "for", "with", "on", "at", "by", "what", "how", "tell", "me", "about")
        
        val queryKeywords = queryLower.split(Regex("\\s+"))
            .filter { it.length > 2 && it !in stopWords }
            .map { it.replace(Regex("[^a-z0-9]"), "") }

        if (queryKeywords.isEmpty()) {
            val simpleMatch = topics.find { it.content.lowercase().contains(queryLower) }
            return simpleMatch?.let { 
                AssistantResult(
                    topic = it, 
                    matchedText = "Based on the California Driver Handbook (Page ${it.page}):\n\n${it.content}"
                ) 
            }
        }

        // Weighted Scoring Algorithm
        val scoredResults = topics.map { topic ->
            var score = 0.0
            val contentLower = topic.content.lowercase()
            val titleLower = topic.title.lowercase()
            
            // 1. Keyword Overlap Scoring
            queryKeywords.forEach { keyword ->
                if (titleLower.contains(keyword)) score += 15.0
                if (contentLower.contains(keyword)) {
                    score += 5.0
                    if (contentLower.contains(Regex("\\b$keyword\\b"))) score += 5.0 // Word boundary bonus
                }
            }
            
            // 2. Phrase Match Bonus (for "minimum percentage", "speed limit", etc.)
            if (contentLower.contains(queryLower)) score += 50.0
            
            // 3. Domain Specific Boosts (CRITICAL FOR BAC NUMBERS)
            if (queryLower.contains("alcohol") || queryLower.contains("bac") || queryLower.contains("percentage") || queryLower.contains("legal")) {
                if (titleLower.contains("alcohol") || titleLower.contains("bac")) score += 40.0
                
                // CRITICAL: Boost the section with the ACTUAL percentages/numbers
                if (contentLower.contains("0.08%") || contentLower.contains("0.01%") || contentLower.contains("0.04%")) {
                    score += 80.0
                }
                
                // Specific phrase matches for legality
                if (contentLower.contains("illegal") || contentLower.contains("limit")) {
                    score += 20.0
                }
            }
            
            if (queryLower.contains("speed") || queryLower.contains("limit")) {
                if (titleLower.contains("speed")) score += 30.0
                if (contentLower.contains("mph")) score += 15.0
            }

            topic to score
        }.filter { it.second > 0 }
         .sortedByDescending { it.second }

        val bestMatch = scoredResults.firstOrNull()?.first

        return bestMatch?.let {
            Log.d(TAG, "Best match found: ${it.title} (Score: ${scoredResults.first().second})")
            AssistantResult(
                topic = it,
                matchedText = "According to the California Driver Handbook, ${it.section} (Page ${it.page}):\n\n${it.content}"
            )
        }
    }

    private fun readJsonFromAssets(fileName: String): String {
        return try {
            context.assets.open(fileName).bufferedReader().use { it.readText() }
        } catch (e: Exception) {
            Log.e(TAG, "Could not read asset $fileName", e)
            ""
        }
    }
}
