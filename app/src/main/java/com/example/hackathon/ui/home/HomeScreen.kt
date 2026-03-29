package com.example.hackathon.ui.home

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.hackathon.ui.voice.VoiceCommandManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToDmv: () -> Unit,
    onNavigateToMarket: () -> Unit,
    onNavigateToFoodSecurity: () -> Unit,
    voiceCommandManager: VoiceCommandManager
) {
    val context = LocalContext.current
    val isListening by voiceCommandManager.isListening.collectAsState()
    val partialCommand by voiceCommandManager.partialCommand.collectAsState()
    val recognizedCommand by voiceCommandManager.command.collectAsState()
    
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            voiceCommandManager.startListening()
        }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.RECORD_AUDIO
                        ) == PackageManager.PERMISSION_GRANTED
                    ) {
                        if (isListening) {
                            voiceCommandManager.stopListening()
                        } else {
                            voiceCommandManager.startListening()
                        }
                    } else {
                        permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                },
                containerColor = if (isListening) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Mic, contentDescription = "Voice Search")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "VoiceNavigator",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                ),
                modifier = Modifier.padding(bottom = 24.dp)
            )

            // Show real-time partial results or final command
            val displayText = partialCommand ?: recognizedCommand
            if (displayText != null) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (partialCommand != null) 
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f) 
                            else MaterialTheme.colorScheme.surfaceVariant
                    ),
                    modifier = Modifier.padding(bottom = 24.dp).fillMaxWidth()
                ) {
                    Text(
                        text = if (partialCommand != null) "\"$displayText...\"" else "Heard: \"$displayText\"",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            HomeButton(
                text = "California DMV Assistant",
                icon = Icons.Default.Description,
                onClick = onNavigateToDmv,
                color = MaterialTheme.colorScheme.primaryContainer
            )

            Spacer(modifier = Modifier.height(20.dp))

            HomeButton(
                text = "Market Research",
                icon = Icons.Default.BarChart,
                onClick = onNavigateToMarket,
                color = MaterialTheme.colorScheme.secondaryContainer
            )

            Spacer(modifier = Modifier.height(20.dp))

            HomeButton(
                text = "Food Security",
                icon = Icons.Default.Restaurant,
                onClick = onNavigateToFoodSecurity,
                color = MaterialTheme.colorScheme.tertiaryContainer
            )
            
            Spacer(modifier = Modifier.height(48.dp))
            
            Text(
                text = "Try saying: \"Show GDP graph\" or \"Food security dashboard\"",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.outline,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            
            if (isListening) {
                Spacer(modifier = Modifier.height(16.dp))
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                Text("Listening...", style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
fun HomeButton(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    color: Color
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(90.dp),
        shape = MaterialTheme.shapes.large,
        colors = ButtonDefaults.buttonColors(
            containerColor = color,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(36.dp)
            )
            Spacer(modifier = Modifier.width(20.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
