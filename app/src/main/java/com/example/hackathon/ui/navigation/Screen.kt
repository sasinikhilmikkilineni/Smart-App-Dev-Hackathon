package com.example.hackathon.ui.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Home : Screen("home")
    object DmvHandbook : Screen("dmv_handbook")
    object DmvQuiz : Screen("dmv_quiz")
    object DmvQuizResult : Screen("dmv_quiz_result")
    object DmvProgress : Screen("dmv_progress")
    object EsgDashboard : Screen("esg_dashboard")
    object ApiChart : Screen("api_chart/{tabIndex}") {
        fun createRoute(tabIndex: Int) = "api_chart/$tabIndex"
    }
    object Co2Description : Screen("co2_description")
    object Assistant : Screen("assistant")
    object RagAssistant : Screen("rag_assistant")
    object Settings : Screen("settings")
    
    // New Screens for Market Research and Food Security
    object MarketResearchDashboard : Screen("market_research_dashboard")
    object DowPieChart : Screen("dow_pie_chart")
    object MilkPrice : Screen("milk_price")
    object GasPrice : Screen("gas_price")
    object FoodSecurityDashboard : Screen("food_security_dashboard")
    object FoodSecurityCompare : Screen("food_security_compare")
    object ReportQa : Screen("report_qa")
    object ReportInsight : Screen("report_insight")
}
