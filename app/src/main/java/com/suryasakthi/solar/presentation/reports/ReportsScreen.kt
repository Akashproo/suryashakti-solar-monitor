package com.suryasakthi.solar.presentation.reports

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.suryasakthi.solar.presentation.theme.*
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(
    viewModel: ReportsViewModel = hiltViewModel(),
    onBack: () -> Unit = {},
    onManageClick: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        containerColor = Color(0xFF0D0D0D),
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Performance Reports", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { padding ->
        if (uiState.isLoading) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = SolarYellowAction)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                contentPadding = PaddingValues(bottom = 32.dp)
            ) {
                item {
                    Text(
                        text = "ಸೂರ್ಯ ಶಕ್ತಿ Performance",
                        color = SolarYellowAction,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Detailed analysis of your solar system",
                        color = Color.Gray,
                        fontSize = 14.sp
                    )
                }

                item {
                    PerformanceCard(
                        totalEnergy = uiState.totalEnergyGenerated,
                        progress = uiState.generationTargetMet
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Efficiency Metrics", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text(
                            "Sync Now",
                            color = SolarYellowAction,
                            fontSize = 14.sp,
                            modifier = Modifier.clickable { onManageClick() }
                        )
                    }
                }

                item {
                    MetricRow(
                        MetricItem("Active Time", "6.5 hrs", Icons.Default.Schedule, Color(0xFF4CAF50)),
                        MetricItem("Grid Status", "Stable", Icons.Default.Wifi, Color(0xFF2196F3))
                    )
                }

                item {
                    SavingsReportCard(uiState.totalEnergyGenerated * 7.5)
                }
            }
        }
    }
}

@Composable
fun PerformanceCard(totalEnergy: Double, progress: Float) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text(
                        text = String.format(Locale.getDefault(), "%.1f kWh", totalEnergy),
                        color = SolarYellowAction,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text("Total Energy Generated", color = Color.Gray, fontSize = 12.sp)
                }
                Box(
                    modifier = Modifier
                        .background(SolarYellowAction.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text("Target: 1000", color = SolarYellowAction, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text("Monthly Goal Progress", color = Color.White, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(10.dp),
                color = SolarYellowAction,
                trackColor = Color.Gray.copy(alpha = 0.2f),
                strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "${(progress * 100).toInt()}% towards your goal",
                color = Color.Gray,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
fun MetricRow(item1: MetricItem, item2: MetricItem) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        MetricCard(item1, Modifier.weight(1f))
        MetricCard(item2, Modifier.weight(1f))
    }
}

@Composable
fun MetricCard(item: MetricItem, modifier: Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Icon(item.icon, contentDescription = null, tint = item.color, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.height(12.dp))
            Text(item.label, color = Color.Gray, fontSize = 12.sp)
            Text(item.value, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun SavingsReportCard(estimatedSavings: Double) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF141E0D))
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("Estimated Savings", color = Color.White, fontSize = 16.sp)
                Text(
                    text = String.format(Locale.getDefault(), "₹%.2f", estimatedSavings),
                    color = SolarYellowAction,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Icon(Icons.Default.TrendingUp, contentDescription = null, tint = Color(0xFF4CAF50), modifier = Modifier.size(32.dp))
        }
    }
}

data class MetricItem(val label: String, val value: String, val icon: ImageVector, val color: Color)
