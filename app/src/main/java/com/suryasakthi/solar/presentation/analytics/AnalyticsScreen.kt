package com.suryasakthi.solar.presentation.analytics

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.patrykandpatrick.vico.compose.axis.axisLabelComponent
import com.patrykandpatrick.vico.compose.axis.horizontal.rememberBottomAxis
import com.patrykandpatrick.vico.compose.axis.vertical.rememberStartAxis
import com.patrykandpatrick.vico.compose.chart.Chart
import com.patrykandpatrick.vico.compose.chart.column.columnChart
import com.patrykandpatrick.vico.compose.chart.line.lineChart
import com.patrykandpatrick.vico.compose.component.shape.shader.verticalGradient
import com.patrykandpatrick.vico.compose.m3.style.m3ChartStyle
import com.patrykandpatrick.vico.compose.style.ProvideChartStyle
import com.patrykandpatrick.vico.compose.style.currentChartStyle
import com.patrykandpatrick.vico.core.entry.ChartEntryModelProducer
import com.patrykandpatrick.vico.core.entry.entryOf
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(
    viewModel: AnalyticsViewModel = hiltViewModel(),
    onAddReading: () -> Unit = {},
    onBack: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    
    val primaryYellow = Color(0xFFFFD600)
    val darkBg = Color(0xFF121212)
    val cardBg = Color(0xFF1E1E1E)

    ProvideChartStyle(chartStyle = m3ChartStyle()) {
        Scaffold(
            containerColor = darkBg,
            topBar = {
                CenterAlignedTopAppBar(
                    title = { Text("Performance Analytics", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White) },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                        }
                    },
                    actions = {
                        IconButton(onClick = { /* Export PDF */ }) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = "Export Report", tint = primaryYellow)
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = darkBg)
                )
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = onAddReading,
                    containerColor = primaryYellow,
                    contentColor = Color.Black
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Reading")
                }
            }
        ) { padding ->
            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = primaryYellow)
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentPadding = PaddingValues(20.dp),
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    item { SummarySection(uiState, primaryYellow) }
                    item { RealTimeMonitoringCard(uiState.realTimePowerFlow, primaryYellow, cardBg) }
                    
                    item {
                        AnalyticsGraphCard(
                            title = "Solar Gen vs Consumption",
                            subtitle = "Last 7 entries (kWh)"
                        ) {
                            DailyUsageChart(uiState.solarHistory, primaryYellow)
                        }
                    }

                    item {
                        AnalyticsGraphCard(
                            title = "Weekly Performance",
                            subtitle = "Historical generation trend"
                        ) {
                            WeeklyComparisonChart(uiState.solarHistory, primaryYellow)
                        }
                    }

                    item { ApplianceConsumptionCard(uiState.appliances, primaryYellow, cardBg) }
                    item { AIInsightsSection(uiState.smartInsights, primaryYellow) }
                    item { EnvironmentalImpactSection(uiState) }
                    
                    item {
                        Button(
                            onClick = { /* Export CSV */ },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = primaryYellow, contentColor = Color.Black),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("Share Analytics Report", fontWeight = FontWeight.Bold)
                        }
                    }
                    item { Spacer(modifier = Modifier.height(80.dp)) }
                }
            }
        }
    }
}

@Composable
fun SummarySection(state: AnalyticsUiState, primaryYellow: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AnalyticsCard("Generated", "${String.format("%.1f", state.totalGenerated)} kWh", Icons.Default.WbSunny, primaryYellow, Modifier.weight(1f))
            AnalyticsCard("Consumed", "${String.format("%.1f", state.totalConsumed)} kWh", Icons.Default.Bolt, Color(0xFF64B5F6), Modifier.weight(1f))
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AnalyticsCard("Exported", "${String.format("%.1f", state.totalExported)} kWh", Icons.Default.Upload, Color(0xFF4CAF50), Modifier.weight(1f))
            AnalyticsCard("Savings", "₹${String.format("%.0f", state.totalSavings)}", Icons.Default.Payments, Color(0xFFFFB74D), Modifier.weight(1f))
        }
    }
}

@Composable
fun AnalyticsCard(title: String, value: String, icon: ImageVector, color: Color, modifier: Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.height(12.dp))
            Text(value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text(title, fontSize = 12.sp, color = Color.Gray)
        }
    }
}

@Composable
fun AnalyticsGraphCard(title: String, subtitle: String, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(title, fontWeight = FontWeight.Bold, color = Color.White)
            Text(subtitle, color = Color.Gray, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(20.dp))
            content()
        }
    }
}

@Composable
fun RealTimeMonitoringCard(powerFlow: Double, primaryYellow: Color, cardBg: Color) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(8.dp).background(Color.Green, CircleShape))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Real-time Power Flow", fontWeight = FontWeight.Bold, color = Color.White)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("${String.format("%.2f", powerFlow)} kW", fontSize = 32.sp, fontWeight = FontWeight.Black, color = primaryYellow)
                    Text("Current Solar Production", color = Color.Gray, fontSize = 12.sp)
                }
                Icon(Icons.Default.Waves, contentDescription = null, tint = primaryYellow.copy(alpha = 0.3f), modifier = Modifier.size(64.dp))
            }
        }
    }
}

@Composable
fun DailyUsageChart(history: List<com.suryasakthi.solar.domain.model.SolarData>, primaryYellow: Color) {
    val modelProducer = remember { ChartEntryModelProducer() }
    LaunchedEffect(history) {
        if (history.isNotEmpty()) {
            val genEntries = history.takeLast(7).mapIndexed { index, data -> entryOf(index.toFloat(), data.energyKwh.toFloat()) }
            val conEntries = history.takeLast(7).mapIndexed { index, data -> entryOf(index.toFloat(), data.energyConsumedKwh.toFloat()) }
            modelProducer.setEntries(genEntries, conEntries)
        }
    }

    Column {
        Chart(
            chart = lineChart(),
            chartModelProducer = modelProducer,
            startAxis = rememberStartAxis(
                label = axisLabelComponent(color = Color.White, textSize = 10.sp)
            ),
            bottomAxis = rememberBottomAxis(
                label = axisLabelComponent(color = Color.White, textSize = 10.sp)
            ),
            modifier = Modifier.fillMaxWidth().height(200.dp)
        )
        
        Row(modifier = Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.Center) {
            LegendItem("Solar", primaryYellow)
            Spacer(modifier = Modifier.width(16.dp))
            LegendItem("Usage", Color(0xFF64B5F6))
        }
    }
}

@Composable
fun WeeklyComparisonChart(history: List<com.suryasakthi.solar.domain.model.SolarData>, primaryYellow: Color) {
    val modelProducer = remember { ChartEntryModelProducer() }
    LaunchedEffect(history) {
        if (history.isNotEmpty()) {
            val entries = history.takeLast(7).mapIndexed { index, data -> entryOf(index.toFloat(), data.energyKwh.toFloat()) }
            modelProducer.setEntries(entries)
        }
    }

    Chart(
        chart = columnChart(),
        chartModelProducer = modelProducer,
        startAxis = rememberStartAxis(
            label = axisLabelComponent(color = Color.White, textSize = 10.sp)
        ),
        bottomAxis = rememberBottomAxis(
            label = axisLabelComponent(color = Color.White, textSize = 10.sp)
        ),
        modifier = Modifier.fillMaxWidth().height(180.dp)
    )
}

@Composable
fun ApplianceConsumptionCard(appliances: List<com.suryasakthi.solar.domain.model.Appliance>, primaryYellow: Color, cardBg: Color) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text("Appliance Breakdown", fontWeight = FontWeight.Bold, color = Color.White)
            Spacer(modifier = Modifier.height(24.dp))
            val totalEnergy = appliances.sumOf { it.energyConsumedKwh }.coerceAtLeast(0.1)
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(120.dp), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        var startAngle = -90f
                        val colors = listOf(primaryYellow, Color(0xFF64B5F6), Color(0xFF81C784), Color(0xFFFFD54F), Color(0xFFE57373))
                        if (appliances.isEmpty()) {
                            drawArc(Color.Gray.copy(alpha = 0.2f), 0f, 360f, false, style = Stroke(20.dp.toPx()))
                        } else {
                            appliances.sortedByDescending { it.energyConsumedKwh }.take(5).forEachIndexed { index, appliance ->
                                val sweep = (appliance.energyConsumedKwh / totalEnergy * 360f).toFloat()
                                drawArc(colors[index % colors.size], startAngle, sweep, false, style = Stroke(20.dp.toPx(), cap = StrokeCap.Round))
                                startAngle += sweep
                            }
                        }
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Top 5", fontSize = 10.sp, color = Color.Gray)
                        Text("${appliances.size}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
                
                Spacer(modifier = Modifier.width(24.dp))
                
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val colors = listOf(primaryYellow, Color(0xFF64B5F6), Color(0xFF81C784), Color(0xFFFFD54F), Color(0xFFE57373))
                    if (appliances.isEmpty()) {
                        Text("No appliances added", color = Color.Gray, fontSize = 12.sp)
                    } else {
                        appliances.sortedByDescending { it.energyConsumedKwh }.take(4).forEachIndexed { index, appliance ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(8.dp).background(colors[index % colors.size], CircleShape))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(appliance.name, color = Color.White, fontSize = 12.sp, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AIInsightsSection(insights: List<String>, primaryYellow: Color) {
    Column {
        Text("AI Insights", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 18.sp)
        Spacer(modifier = Modifier.height(16.dp))
        insights.forEach { insight ->
            Surface(
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                shape = RoundedCornerShape(16.dp),
                color = Color.White.copy(alpha = 0.05f),
                border = BorderStroke(1.dp, primaryYellow.copy(alpha = 0.2f))
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = primaryYellow, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(insight, color = Color.White, fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
fun EnvironmentalImpactSection(state: AnalyticsUiState) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = Color(0xFF2E7D32).copy(alpha = 0.1f),
        border = BorderStroke(1.dp, Color(0xFF2E7D32).copy(alpha = 0.3f))
    ) {
        Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Eco, null, tint = Color(0xFF4CAF50), modifier = Modifier.size(48.dp))
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text("${String.format("%.1f", state.co2ReducedKg)}kg CO₂ Saved", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                val trees = (state.co2ReducedKg / 20).toInt().coerceAtLeast(1)
                Text("Equivalent to $trees trees planted", color = Color(0xFF4CAF50), fontSize = 14.sp)
            }
        }
    }
}

@Composable
fun LegendItem(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(10.dp).background(color, CircleShape))
        Spacer(modifier = Modifier.width(8.dp))
        Text(label, color = Color.White, fontSize = 10.sp)
    }
}
