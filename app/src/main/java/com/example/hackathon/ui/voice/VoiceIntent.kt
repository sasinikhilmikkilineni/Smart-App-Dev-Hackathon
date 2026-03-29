package com.example.hackathon.ui.voice

sealed class VoiceIntent {
    object ShowGdpGraph : VoiceIntent()
    object ShowCo2Graph : VoiceIntent()
    object ShowAgriLandGraph : VoiceIntent()
    object DescribeCo2 : VoiceIntent()
    object ShowDowChart : VoiceIntent()
    object ShowMilkChart : VoiceIntent()
    object ShowGasChart : VoiceIntent()
    object OpenMarketDashboard : VoiceIntent()
    object OpenFoodSecurityDashboard : VoiceIntent()
    object OpenDmvAssistant : VoiceIntent()
    object GoHome : VoiceIntent()
    data class AskMarketQuestion(val question: String) : VoiceIntent()
    data class AskDmvQuestion(val question: String) : VoiceIntent()
    data class CompareFoodSecurityReports(val question: String) : VoiceIntent()
    data class Unsupported(val raw: String) : VoiceIntent()
}
