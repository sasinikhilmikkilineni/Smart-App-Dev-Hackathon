package com.example.hackathon.ui.market

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PriceChartScreen(
    title: String,
    label: String,
    isMilk: Boolean,
    viewModel: MarketViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit
) {
    val marketData by viewModel.marketData.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) },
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
                .padding(16.dp)
        ) {
            marketData?.let { data ->
                val prices = if (isMilk) data.milkPrices else data.gasPrices
                
                AndroidView(
                    factory = { context ->
                        LineChart(context).apply {
                            description.isEnabled = false
                            xAxis.position = XAxis.XAxisPosition.BOTTOM
                            xAxis.granularity = 1f
                            axisRight.isEnabled = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(400.dp),
                    update = { chart ->
                        val entries = prices.mapIndexed { index, pricePoint ->
                            Entry(index.toFloat(), pricePoint.price)
                        }
                        
                        val dataSet = LineDataSet(entries, label).apply {
                            color = android.graphics.Color.BLUE
                            setCircleColor(android.graphics.Color.BLUE)
                            lineWidth = 2f
                            circleRadius = 4f
                            setDrawCircleHole(false)
                            valueTextSize = 10f
                        }
                        
                        chart.xAxis.valueFormatter = IndexAxisValueFormatter(prices.map { it.date })
                        chart.data = LineData(dataSet)
                        chart.invalidate()
                    }
                )
            } ?: Box(modifier = Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                CircularProgressIndicator()
            }
        }
    }
}
