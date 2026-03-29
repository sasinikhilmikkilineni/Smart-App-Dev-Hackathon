package com.example.hackathon.ui.voice

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VoiceIntentParser @Inject constructor() {

    fun parse(text: String, currentRoute: String?): VoiceIntent {
        val cmd = text.lowercase()
        
        // 1. Check for specific Graph/Feature Commands first
        return when {
            cmd.contains("gdp") && (cmd.contains("graph") || cmd.contains("chart") || cmd.contains("show")) -> 
                VoiceIntent.ShowGdpGraph
            
            cmd.contains("co2") && (cmd.contains("graph") || cmd.contains("chart") || cmd.contains("show")) -> 
                VoiceIntent.ShowCo2Graph
            
            (cmd.contains("agri") || cmd.contains("land")) && (cmd.contains("graph") || cmd.contains("chart") || cmd.contains("show")) -> 
                VoiceIntent.ShowAgriLandGraph
            
            cmd.contains("describe co2") || cmd.contains("co2 info") -> 
                VoiceIntent.DescribeCo2

            (cmd.contains("dow") || cmd.contains("stock")) && (cmd.contains("chart") || cmd.contains("show") || cmd.contains("pie")) -> 
                VoiceIntent.ShowDowChart

            cmd.contains("milk") && (cmd.contains("price") || cmd.contains("show") || cmd.contains("chart")) -> 
                VoiceIntent.ShowMilkChart

            cmd.contains("gas") && (cmd.contains("price") || cmd.contains("show") || cmd.contains("chart")) -> 
                VoiceIntent.ShowGasChart

            (cmd.contains("market") || cmd.contains("economy")) && (cmd.contains("dashboard") || cmd.contains("research") || cmd.contains("open")) -> 
                VoiceIntent.OpenMarketDashboard

            (cmd.contains("food") || cmd.contains("security")) && (cmd.contains("dashboard") || cmd.contains("open") || cmd.contains("assistant")) -> 
                VoiceIntent.OpenFoodSecurityDashboard

            (cmd.contains("dmv") || cmd.contains("handbook") || cmd.contains("license")) && (cmd.contains("open") || cmd.contains("assistant") || cmd.contains("help")) -> 
                VoiceIntent.OpenDmvAssistant

            cmd.contains("home") || cmd.contains("main screen") || cmd.contains("go back home") -> 
                VoiceIntent.GoHome

            // 2. If it's not a direct command, treat as a Question for the ACTIVE assistant
            else -> {
                routeQuestion(cmd, currentRoute)
            }
        }
    }

    private fun routeQuestion(query: String, currentRoute: String?): VoiceIntent {
        // Determine which assistant should handle the question based on current screen or content
        return when {
            // If we are in DMV screens or the question is clearly about DMV
            currentRoute?.contains("assistant") == true || 
            query.contains("license") || query.contains("bac") || query.contains("driving") || 
            query.contains("dmv") || query.contains("road") || query.contains("sign") -> {
                VoiceIntent.AskDmvQuestion(query)
            }
            
            // If the question is about comparisons
            query.contains("compare") && (query.contains("2023") || query.contains("2024")) -> {
                VoiceIntent.CompareFoodSecurityReports(query)
            }

            // Default to Market/Food Security Assistant
            else -> {
                VoiceIntent.AskMarketQuestion(query)
            }
        }
    }
}
