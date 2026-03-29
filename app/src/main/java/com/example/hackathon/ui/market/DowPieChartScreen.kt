package com.example.hackathon.ui.market

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.utils.ColorTemplate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DowPieChartScreen(
    viewModel: MarketViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit
) {
    val marketData by viewModel.marketData.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("DOW Top 10 Distribution") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            marketData?.let { data ->
                AndroidView(
                    factory = { context ->
                        PieChart(context).apply {
                            description.isEnabled = false
                            setUsePercentValues(true)
                            setEntryLabelColor(android.graphics.Color.BLACK)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(400.dp),
                    update = { chart ->
                        val entries = data.dowTop10.map { PieEntry(it.value, it.name) }
                        val dataSet = PieDataSet(entries, "DOW Components").apply {
                            colors = ColorTemplate.MATERIAL_COLORS.toList()
                            valueTextColor = android.graphics.Color.BLACK
                            valueTextSize = 12f
                        }
                        chart.data = PieData(dataSet)
                        chart.invalidate()
                    }
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                Text("Component Weighting (%)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            } ?: Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
    }
}
