package com.suryasakthi.solar.presentation.suggestions

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.suryasakthi.solar.presentation.theme.SolarYellow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PeakSuggestionScreen() {
    Scaffold(
        containerColor = Color(0xFF121212),
        topBar = {
            TopAppBar(
                title = { Text("AI Suggestions", color = Color.White, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            contentPadding = PaddingValues(
                top = padding.calculateTopPadding() + 20.dp,
                bottom = padding.calculateBottomPadding() + 40.dp,
                start = 20.dp,
                end = 20.dp
            )
        ) {
            // High Sun Banner
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9).copy(alpha = 0.1f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Optimal Sun Detection ☀️", color = Color(0xFF81C784), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text("Current output is 2.4kW. Good for high loads.", color = Color.Gray, fontSize = 12.sp)
                        }
                        Icon(Icons.Default.FlashOn, contentDescription = null, tint = Color(0xFF81C784))
                    }
                }
            }

            // recommended Actions
            item {
                Text("AI Energy Planner", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }

            item {
                ActionCard(title = "Heavy Load: Washing Machine", time = "11:00 AM - 1:00 PM", icon = Icons.Default.Kitchen, color = Color(0xFF2196F3))
            }
            item {
                ActionCard(title = "Optimize: Battery Charging", time = "12:00 PM - 3:00 PM", icon = Icons.Default.BatteryChargingFull, color = Color(0xFF4CAF50))
            }
            item {
                ActionCard(title = "Maintain: Water Heater", time = "02:00 PM - 4:00 PM", icon = Icons.Default.HotTub, color = Color(0xFFFF9800))
            }

            // AI Suggestion Box
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = SolarYellow)
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text("Tomorrow's Prediction", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("Cloudy skies expected. Discharge battery minimally tonight.", color = Color.Gray, fontSize = 12.sp)
                        }
                    }
                }
            }
            
            item { Spacer(modifier = Modifier.height(20.dp)) }
        }
    }
}

@Composable
fun ActionCard(title: String, time: String, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(44.dp).background(color.copy(alpha = 0.2f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(time, color = Color.Gray, fontSize = 12.sp)
            }
        }
    }
}
