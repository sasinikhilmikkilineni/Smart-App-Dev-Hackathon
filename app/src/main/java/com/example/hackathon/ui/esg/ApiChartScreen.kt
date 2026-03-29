package com.example.hackathon.ui.esg

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.hackathon.domain.model.RagResponse
import com.example.hackathon.ui.assistant.RagUiState
import com.example.hackathon.ui.assistant.RagViewModel
import com.example.hackathon.ui.components.LineChartComponent
import com.example.hackathon.ui.voice.VoiceCommandManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApiChartScreen(
    initialTabIndex: Int = 0,
    viewModel: EsgViewModel = hiltViewModel(),
    ragViewModel: RagViewModel = hiltViewModel(),
    voiceCommandManager: VoiceCommandManager,
    onNavigateBack: () -> Unit
) {
    val gdpData by viewModel.gdpData.collectAsState()
    val co2Data by viewModel.co2Data.collectAsState()
    val agriData by viewModel.agriData.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()

    val ragUiState by ragViewModel.uiState.collectAsState()
    val isListening by voiceCommandManager.isListening.collectAsState()
    val command by voiceCommandManager.command.collectAsState()
    val context = LocalContext.current

    var selectedTabIndex by remember { mutableIntStateOf(initialTabIndex) }
    val tabs = listOf("GDP", "CO2", "Agri Land")

    // Update selected tab if initialTabIndex changes via navigation
    LaunchedEffect(initialTabIndex) {
        selectedTabIndex = initialTabIndex
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            voiceCommandManager.startListening()
        }
    }

    LaunchedEffect(command) {
        command?.lowercase()?.let { query ->
            when {
                query.contains("gdp") || query.contains("growth") -> {
                    selectedTabIndex = 0
                }
                query.contains("co2") || query.contains("emission") || query.contains("carbon") -> {
                    selectedTabIndex = 1
                }
                query.contains("agri") || query.contains("land") || query.contains("farm") -> {
                    selectedTabIndex = 2
                }
                query.contains("food security") || query.contains("hunger") || query.contains("undernourishment") -> {
                    ragViewModel.askQuestion(query)
                }
                else -> {
                    // Fallback to RAG for general questions
                    ragViewModel.askQuestion(query)
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("ESG & Food Security Insights") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.RECORD_AUDIO
                        ) == PackageManager.PERMISSION_GRANTED
                    ) {
                        voiceCommandManager.startListening()
                    } else {
                        permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                },
                containerColor = if (isListening) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Mic, contentDescription = "Ask Question")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            TabRow(selectedTabIndex = selectedTabIndex) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTabIndex == index,
                        onClick = { selectedTabIndex = index },
                        text = { Text(title) }
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (isLoading) {
                        CircularProgressIndicator()
                    } else if (error != null) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "Error: $error", color = MaterialTheme.colorScheme.error)
                            Button(onClick = { viewModel.fetchAllData() }) {
                                Text("Retry")
                            }
                        }
                    } else {
                        when (selectedTabIndex) {
                            0 -> LineChartComponent(
                                data = gdpData,
                                label = "GDP Growth (%)",
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp)
                            )
                            1 -> LineChartComponent(
                                data = co2Data,
                                label = "CO2 Emissions (kt)",
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp)
                            )
                            2 -> LineChartComponent(
                                data = agriData,
                                label = "Agricultural Land (%)",
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp)
                            )
                        }
                    }
                }

                AnimatedVisibility(visible = ragUiState !is RagUiState.Idle) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        HorizontalDivider()
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        when (val state = ragUiState) {
                            is RagUiState.Loading -> {
                                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                                }
                            }
                            is RagUiState.Success -> {
                                RagInsightCard(state.response)
                            }
                            is RagUiState.Error -> {
                                Text(state.message, color = MaterialTheme.colorScheme.error)
                            }
                            else -> {}
                        }
                    }
                }

                if (ragUiState is RagUiState.Idle) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.outline
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "Ask about GDP, CO2, or Agricultural Land to see graphs, or ask about Food Security for detailed insights.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.outline,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RagInsightCard(response: RagResponse) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Food Security Insight:",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = response.generatedAnswer,
                style = MaterialTheme.typography.bodyMedium
            )
            
            if (response.context.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Sources: ${response.context.joinToString { it.source }}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.outline
                )
            }
        }
    }
}
