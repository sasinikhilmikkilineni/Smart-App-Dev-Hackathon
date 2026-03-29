package com.example.hackathon.ui.market

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.hackathon.ui.assistant.RagUiState
import com.example.hackathon.ui.assistant.RagViewModel
import com.example.hackathon.ui.voice.VoiceCommandManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApiDashboardScreen(
    viewModel: RagViewModel = hiltViewModel(),
    voiceCommandManager: VoiceCommandManager,
    onNavigateToGdp: () -> Unit,
    onNavigateToCo2: () -> Unit,
    onNavigateToAgri: () -> Unit,
    onNavigateToDow: () -> Unit,
    onNavigateToMilk: () -> Unit,
    onNavigateToGas: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val isListening by voiceCommandManager.isListening.collectAsState()
    val command by voiceCommandManager.command.collectAsState()
    val context = LocalContext.current

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            voiceCommandManager.startListening()
        }
    }

    LaunchedEffect(command) {
        command?.let { query ->
            viewModel.askQuestion(query)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Market Research Assistant") },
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
                Icon(Icons.Default.Mic, contentDescription = "Ask Market")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Quick Navigation",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NavCard("GDP", Icons.Default.BarChart, Modifier.weight(1f), onNavigateToGdp)
                NavCard("CO2", Icons.Default.ShowChart, Modifier.weight(1f), onNavigateToCo2)
                NavCard("Agri", Icons.Default.PieChart, Modifier.weight(1f), onNavigateToAgri)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NavCard("DOW", Icons.Default.PieChart, Modifier.weight(1f), onNavigateToDow)
                NavCard("Milk", Icons.Default.ShowChart, Modifier.weight(1f), onNavigateToMilk)
                NavCard("Gas", Icons.Default.BarChart, Modifier.weight(1f), onNavigateToGas)
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (uiState is RagUiState.Idle) {
                Text(
                    "Tap the microphone and ask about GDP, CO2, or Agricultural Land distribution.",
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.outline
                )
            }

            when (val state = uiState) {
                is RagUiState.Loading -> CircularProgressIndicator()
                is RagUiState.Success -> {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Query: \"${state.response.query}\"", fontWeight = FontWeight.Bold)
                            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
                            Text(state.response.generatedAnswer)
                        }
                    }
                }
                is RagUiState.Error -> Text(state.message, color = MaterialTheme.colorScheme.error)
                else -> {}
            }
        }
    }
}

@Composable
fun NavCard(title: String, icon: ImageVector, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = modifier.height(80.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = null)
            Text(title, style = MaterialTheme.typography.labelMedium)
        }
    }
}
