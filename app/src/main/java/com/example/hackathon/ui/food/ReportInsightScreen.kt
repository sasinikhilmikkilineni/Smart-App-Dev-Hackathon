package com.example.hackathon.ui.food

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportInsightScreen(onNavigateBack: () -> Unit) {
    val insights = listOf(
        InsightItem("Global Malnutrition", "Over 2 billion people suffer from micronutrient deficiencies globally.", Icons.Default.Info),
        InsightItem("Wasted Food", "Roughly one-third of all food produced for human consumption is lost or wasted.", Icons.Default.Info),
        InsightItem("Climate Impact", "Climate change is a primary driver of global hunger, affecting crop yields.", Icons.Default.Info),
        InsightItem("Economic Access", "Poverty remains the single most important cause of food insecurity.", Icons.Default.Info)
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Global Insights") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    "Key Malnutrition & Hunger Stats",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
            items(insights) { insight ->
                InsightCard(insight)
            }
        }
    }
}

data class InsightItem(val title: String, val description: String, val icon: ImageVector)

@Composable
fun InsightCard(insight: InsightItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(insight.icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(insight.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(insight.description, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
