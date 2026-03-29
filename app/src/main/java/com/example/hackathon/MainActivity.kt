package com.example.hackathon

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.hackathon.ui.assistant.AssistantScreen
import com.example.hackathon.ui.dmv.DmvQuizScreen
import com.example.hackathon.ui.esg.ApiChartScreen
import com.example.hackathon.ui.esg.Co2DescriptionScreen
import com.example.hackathon.ui.home.HomeScreen
import com.example.hackathon.ui.market.*
import com.example.hackathon.ui.food.*
import com.example.hackathon.ui.navigation.Screen
import com.example.hackathon.ui.theme.HackathonTheme
import com.example.hackathon.ui.voice.VoiceCommandManager
import com.example.hackathon.ui.voice.VoiceIntent
import com.example.hackathon.ui.voice.VoiceIntentParser
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var voiceCommandManager: VoiceCommandManager

    @Inject
    lateinit var voiceIntentParser: VoiceIntentParser

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HackathonTheme {
                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route
                
                val voiceCommand by voiceCommandManager.command.collectAsState()
                val voiceError by voiceCommandManager.error.collectAsState()

                // launcher for Google Voice Search dialog
                val voiceLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.StartActivityForResult()
                ) { result ->
                    voiceCommandManager.setIsListening(false)
                    if (result.resultCode == Activity.RESULT_OK) {
                        val data = result.data
                        val results = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                        results?.firstOrNull()?.let { text ->
                            voiceCommandManager.setCommand(text)
                        }
                    }
                }

                // Listen for requests to start voice search
                LaunchedEffect(Unit) {
                    voiceCommandManager.requestVoiceSearch.collectLatest {
                        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                            putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak now...")
                        }
                        voiceCommandManager.setIsListening(true)
                        voiceLauncher.launch(intent)
                    }
                }

                LaunchedEffect(voiceError) {
                    voiceError?.let {
                        Toast.makeText(this@MainActivity, it, Toast.LENGTH_SHORT).show()
                        voiceCommandManager.clearError()
                    }
                }

                LaunchedEffect(voiceCommand) {
                    voiceCommand?.let { text ->
                        val intent = voiceIntentParser.parse(text, currentRoute)
                        
                        when (intent) {
                            is VoiceIntent.ShowGdpGraph -> navController.navigate(Screen.ApiChart.createRoute(0))
                            is VoiceIntent.ShowCo2Graph -> navController.navigate(Screen.ApiChart.createRoute(1))
                            is VoiceIntent.ShowAgriLandGraph -> navController.navigate(Screen.ApiChart.createRoute(2))
                            is VoiceIntent.DescribeCo2 -> navController.navigate(Screen.Co2Description.route)
                            is VoiceIntent.ShowDowChart -> navController.navigate(Screen.DowPieChart.route)
                            is VoiceIntent.ShowMilkChart -> navController.navigate(Screen.MilkPrice.route)
                            is VoiceIntent.ShowGasChart -> navController.navigate(Screen.GasPrice.route)
                            is VoiceIntent.OpenMarketDashboard -> navController.navigate(Screen.MarketResearchDashboard.route)
                            is VoiceIntent.OpenFoodSecurityDashboard -> navController.navigate(Screen.FoodSecurityDashboard.route)
                            is VoiceIntent.OpenDmvAssistant -> navController.navigate(Screen.Assistant.route)
                            is VoiceIntent.GoHome -> {
                                if (currentRoute != Screen.Home.route) {
                                    navController.navigate(Screen.Home.route) {
                                        popUpTo(Screen.Home.route) { inclusive = true }
                                    }
                                }
                            }
                            is VoiceIntent.AskMarketQuestion -> {
                                if (currentRoute != Screen.MarketResearchDashboard.route && 
                                    currentRoute != Screen.FoodSecurityDashboard.route &&
                                    currentRoute != Screen.ReportQa.route) {
                                    navController.navigate(Screen.FoodSecurityDashboard.route)
                                }
                                // The command remains in StateFlow for the local ViewModel to pick up
                            }
                            is VoiceIntent.AskDmvQuestion -> {
                                if (currentRoute != Screen.Assistant.route) {
                                    navController.navigate(Screen.Assistant.route)
                                }
                                // The command remains in StateFlow for the local ViewModel to pick up
                            }
                            is VoiceIntent.CompareFoodSecurityReports -> {
                                if (currentRoute != Screen.FoodSecurityCompare.route) {
                                    navController.navigate(Screen.FoodSecurityCompare.route)
                                }
                            }
                            is VoiceIntent.Unsupported -> {
                                Toast.makeText(this@MainActivity, "This answer is not supported by the current APIs and PDFs provided.", Toast.LENGTH_LONG).show()
                                voiceCommandManager.clearCommand()
                            }
                        }
                        
                        // Clear commands that are purely navigational
                        if (intent !is VoiceIntent.AskMarketQuestion && intent !is VoiceIntent.AskDmvQuestion) {
                            voiceCommandManager.clearCommand()
                        }
                    }
                }
                
                Scaffold { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = Screen.Home.route,
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable(Screen.Home.route) {
                            HomeScreen(
                                onNavigateToDmv = { navController.navigate(Screen.Assistant.route) },
                                onNavigateToMarket = { navController.navigate(Screen.MarketResearchDashboard.route) },
                                onNavigateToFoodSecurity = { navController.navigate(Screen.FoodSecurityDashboard.route) },
                                voiceCommandManager = voiceCommandManager
                            )
                        }
                        
                        // Market & API Screens
                        composable(Screen.MarketResearchDashboard.route) {
                            ApiDashboardScreen(
                                voiceCommandManager = voiceCommandManager,
                                onNavigateToGdp = { navController.navigate(Screen.ApiChart.createRoute(0)) },
                                onNavigateToCo2 = { navController.navigate(Screen.ApiChart.createRoute(1)) },
                                onNavigateToAgri = { navController.navigate(Screen.ApiChart.createRoute(2)) },
                                onNavigateToDow = { navController.navigate(Screen.DowPieChart.route) },
                                onNavigateToMilk = { navController.navigate(Screen.MilkPrice.route) },
                                onNavigateToGas = { navController.navigate(Screen.GasPrice.route) },
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                        composable(Screen.DowPieChart.route) {
                            DowPieChartScreen(onNavigateBack = { navController.popBackStack() })
                        }
                        composable(Screen.MilkPrice.route) {
                            PriceChartScreen("Milk Price Trend", "Avg Price ($)", true) { navController.popBackStack() }
                        }
                        composable(Screen.GasPrice.route) {
                            PriceChartScreen("Gas Price Trend", "Avg Price ($)", false) { navController.popBackStack() }
                        }
                        
                        // Food Security Screens
                        composable(Screen.FoodSecurityDashboard.route) {
                            FoodSecurityDashboardScreen(
                                voiceCommandManager = voiceCommandManager,
                                onNavigateToQa = { navController.navigate(Screen.ReportQa.route) },
                                onNavigateToCompare = { navController.navigate(Screen.FoodSecurityCompare.route) },
                                onNavigateToInsight = { navController.navigate(Screen.ReportInsight.route) },
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                        composable(Screen.FoodSecurityCompare.route) {
                            FoodSecurityCompareScreen(onNavigateBack = { navController.popBackStack() })
                        }
                        composable(Screen.ReportQa.route) {
                            ReportQaScreen(
                                voiceCommandManager = voiceCommandManager,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                        composable(Screen.ReportInsight.route) {
                            ReportInsightScreen(onNavigateBack = { navController.popBackStack() })
                        }

                        // Existing DMV & World Bank Screens
                        composable(Screen.Assistant.route) {
                            AssistantScreen(
                                voiceCommandManager = voiceCommandManager,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                        composable(
                            route = Screen.ApiChart.route,
                            arguments = listOf(navArgument("tabIndex") { type = NavType.IntType; defaultValue = 0 })
                        ) { backStackEntry ->
                            val tabIndex = backStackEntry.arguments?.getInt("tabIndex") ?: 0
                            ApiChartScreen(
                                initialTabIndex = tabIndex,
                                voiceCommandManager = voiceCommandManager,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                        composable(Screen.Co2Description.route) {
                            Co2DescriptionScreen(onNavigateBack = { navController.popBackStack() })
                        }
                        composable(Screen.DmvQuiz.route) {
                            DmvQuizScreen(onNavigateBack = { navController.popBackStack() })
                        }
                    }
                }
            }
        }
    }
}
