package com.suryasakthi.solar.presentation.ai

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.suryasakthi.solar.presentation.dashboard.DashboardViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiAssistantScreen(
    viewModel: AiAssistantViewModel = hiltViewModel(),
    dashboardViewModel: DashboardViewModel = hiltViewModel()
) {
    val uiState by dashboardViewModel.uiState.collectAsState()
    val chatMessages by viewModel.messages.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    
    val primaryYellow = Color(0xFFFFD600)
    val darkBg = Color(0xFF121212)
    val cardBg = Color(0xFF1E1E1E)
    val lightGray = Color(0xFFBDBDBD)

    var userText by remember { mutableStateOf("") }

    val recommendations = remember(uiState) {
        mutableListOf<Pair<String, ImageVector>>().apply {
            if (uiState.weatherCondition == "Sunny" && uiState.batteryLevel > 80) {
                add("High sunlight & full battery. Ideal time to use heavy appliances." to Icons.Default.Lightbulb)
            }
            if (uiState.batteryLevel < 30) {
                add("Battery level is low. Consider reducing grid usage tonight." to Icons.Default.Warning)
            }
            if (uiState.todayEnergyKwh > uiState.energyConsumedKwh) {
                add("You exported extra energy today. Excellent solar efficiency!" to Icons.Default.CloudDone)
            }
            if (uiState.gridUsagePercentage > 50) {
                add("High grid dependency detected. Check for heavy loads." to Icons.Default.ElectricBolt)
            }
            if (this.isEmpty()) {
                add("System is running optimally. No immediate actions required." to Icons.Default.CheckCircle)
            }
        }
    }

    Scaffold(
        containerColor = darkBg,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Solar AI Assistant ☀️", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text("Your Smart Energy Advisor", fontSize = 12.sp, color = primaryYellow)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = darkBg)
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            LazyColumn(
                modifier = Modifier.weight(1f).padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                contentPadding = PaddingValues(bottom = 20.dp)
            ) {
                // 2. Smart Status Summary Card
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = cardBg)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text("Live Energy Insights", color = primaryYellow, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                StatusMiniItem("Solar", "${String.format("%.1f", uiState.todayEnergyKwh)} kWh", Icons.Default.WbSunny)
                                StatusMiniItem("Battery", "${uiState.batteryLevel}%", Icons.Default.BatteryChargingFull)
                                StatusMiniItem("Grid", "${uiState.gridUsagePercentage}%", Icons.Default.ElectricBolt)
                                StatusMiniItem("Weather", uiState.weatherCondition, Icons.Default.Cloud)
                            }
                        }
                    }
                }

                // 3. AI Recommendation Cards
                item {
                    Text("AI Recommendations", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
                
                items(recommendations) { rec ->
                    RecommendationCard(
                        text = rec.first,
                        icon = rec.second,
                        color = primaryYellow
                    )
                }

                // 4. Smart Appliance Usage
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = cardBg)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text("Best Appliance Timing", color = Color.White, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(12.dp))
                            ApplianceTip("Water Pump", "12 PM - 2 PM", Icons.Default.Water)
                            ApplianceTip("Washing Machine", "1 PM - 3 PM", Icons.Default.LocalLaundryService)
                        }
                    }
                }

                // 5 & 6. Savings & Efficiency
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        InsightMiniCard(
                            title = "Daily Savings",
                            value = "₹${String.format("%.0f", uiState.dailySavings)}",
                            modifier = Modifier.weight(1f)
                        )
                        InsightMiniCard(
                            title = "Solar Dependency",
                            value = "${100 - uiState.gridUsagePercentage}%",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Future Prediction
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        color = primaryYellow.copy(alpha = 0.1f),
                        border = BorderStroke(1.dp, primaryYellow)
                    ) {
                        Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AutoGraph, null, tint = primaryYellow)
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text("Tomorrow's Prediction", fontWeight = FontWeight.Bold, color = Color.White)
                                Text("Expected Gen: ${String.format("%.1f", uiState.todayEnergyKwh * 1.1)} kWh (Sunny)", color = primaryYellow, fontSize = 12.sp)
                            }
                        }
                    }
                }

                item {
                    Text("Common Questions", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val suggestions = listOf("Panel health?", "Save more?", "Bill forecast?", "Battery info?")
                        items(suggestions) { suggestion ->
                            FilterChip(
                                selected = false,
                                onClick = { viewModel.sendMessage(suggestion) },
                                label = { Text(suggestion, fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(labelColor = primaryYellow, containerColor = Color.Transparent),
                                border = BorderStroke(1.dp, primaryYellow.copy(alpha = 0.3f))
                            )
                        }
                    }
                }

                // 8. Chat Section (Messages)
                items(chatMessages) { message ->
                    ChatBubble(message.text, message.isUser, primaryYellow)
                }
                
                if (isLoading) {
                    item {
                        Text("Thinking...", color = primaryYellow, fontSize = 12.sp, modifier = Modifier.padding(8.dp))
                    }
                }
            }

            // Chat Input
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = cardBg,
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp).navigationBarsPadding().imePadding(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        color = darkBg
                    ) {
                        BasicTextField(
                            value = userText,
                            onValueChange = { userText = it },
                            modifier = Modifier.padding(12.dp).fillMaxWidth(),
                            textStyle = androidx.compose.ui.text.TextStyle(color = Color.White),
                            decorationBox = { innerTextField ->
                                if (userText.isEmpty()) {
                                    Text("Ask about your solar usage...", color = Color.Gray, fontSize = 14.sp)
                                }
                                innerTextField()
                            }
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    IconButton(
                        onClick = {
                            if (userText.isNotBlank()) {
                                viewModel.sendMessage(userText)
                                userText = ""
                            }
                        },
                        colors = IconButtonDefaults.iconButtonColors(containerColor = primaryYellow)
                    ) {
                        Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.Black)
                    }
                }
            }
        }
    }
}

@Composable
fun StatusMiniItem(label: String, value: String, icon: ImageVector) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, null, tint = Color(0xFFFFD600), modifier = Modifier.size(20.dp))
        Text(value, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Text(label, color = Color.Gray, fontSize = 10.sp)
    }
}

@Composable
fun RecommendationCard(text: String, icon: ImageVector, color: Color) {
    val infiniteTransition = rememberInfiniteTransition()
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1000), RepeatMode.Reverse)
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = color.copy(alpha = 0.1f * glowAlpha),
        border = BorderStroke(1.dp, color.copy(alpha = glowAlpha))
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = color)
            Spacer(modifier = Modifier.width(16.dp))
            Text(text, color = Color.White, fontSize = 14.sp)
        }
    }
}

@Composable
fun ApplianceTip(name: String, time: String, icon: ImageVector) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = Color(0xFFFFD600), modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Text(name, color = Color.White, fontSize = 14.sp)
        }
        Text(time, color = Color(0xFFFFD600), fontWeight = FontWeight.Bold, fontSize = 12.sp)
    }
}

@Composable
fun InsightMiniCard(title: String, value: String, modifier: Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, color = Color.Gray, fontSize = 12.sp)
            Text(value, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
        }
    }
}

@Composable
fun ChatBubble(text: String, isUser: Boolean, accentColor: Color) {
    val alignment = if (isUser) Alignment.End else Alignment.Start
    val bgColor = if (isUser) accentColor else Color(0xFF2C2C2C)
    val textColor = if (isUser) Color.Black else Color.White
    val shape = if (isUser) {
        RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 4.dp)
    } else {
        RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 4.dp, bottomEnd = 20.dp)
    }

    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = alignment) {
        Surface(
            color = bgColor,
            shape = shape,
            modifier = Modifier.widthIn(max = 280.dp)
        ) {
            Text(text, modifier = Modifier.padding(12.dp), color = textColor, fontSize = 14.sp)
        }
    }
}
