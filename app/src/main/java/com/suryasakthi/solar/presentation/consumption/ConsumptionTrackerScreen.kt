package com.suryasakthi.solar.presentation.consumption

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.suryasakthi.solar.presentation.theme.SolarYellow
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConsumptionTrackerScreen(
    viewModel: ConsumptionViewModel = hiltViewModel(),
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val primaryYellow = Color(0xFFFFD600)
    val darkBg = Color(0xFF121212)
    val cardBg = Color(0xFF1E1E1E)

    Scaffold(
        containerColor = darkBg,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Add Energy Log", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = darkBg)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            contentPadding = PaddingValues(20.dp)
        ) {
            // Main Readings
            item {
                Text("Source Readings", color = primaryYellow, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }

            item {
                UsageInput(
                    value = uiState.panelGenerated,
                    onValueChange = { viewModel.onPanelGeneratedChange(it) },
                    label = "Solar Generated (kWh)",
                    icon = Icons.Default.WbSunny,
                    iconColor = primaryYellow
                )
            }

            item {
                UsageInput(
                    value = uiState.gridUsage,
                    onValueChange = { viewModel.onGridUsageChange(it) },
                    label = "Grid Power Used (kWh)",
                    icon = Icons.Default.ElectricBolt,
                    iconColor = Color(0xFFF44336)
                )
            }

            // Room-Wise Breakdown
            item {
                Text("Room Consumption", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(modifier = Modifier.weight(1f)) {
                        UsageInput(
                            value = uiState.kitchenUsage,
                            onValueChange = { viewModel.onKitchenUsageChange(it) },
                            label = "Kitchen",
                            icon = Icons.Default.Restaurant,
                            iconColor = Color(0xFFFFE082)
                        )
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        UsageInput(
                            value = uiState.hallUsage,
                            onValueChange = { viewModel.onHallUsageChange(it) },
                            label = "Hall",
                            icon = Icons.Default.Weekend,
                            iconColor = Color(0xFFC5CAE9)
                        )
                    }
                }
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(modifier = Modifier.weight(1f)) {
                        UsageInput(
                            value = uiState.bedroomUsage,
                            onValueChange = { viewModel.onBedroomUsageChange(it) },
                            label = "Bedroom",
                            icon = Icons.Default.Bed,
                            iconColor = Color(0xFFF8BBD0)
                        )
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        UsageInput(
                            value = uiState.outdoorUsage,
                            onValueChange = { viewModel.onOutdoorUsageChange(it) },
                            label = "Outdoor",
                            icon = Icons.Default.Deck,
                            iconColor = Color(0xFFDCEDC8)
                        )
                    }
                }
            }

            // System Info
            item {
                Text("System Info", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(modifier = Modifier.weight(1f)) {
                        UsageInput(
                            value = uiState.batteryPercentage,
                            onValueChange = { viewModel.onBatteryChange(it) },
                            label = "Battery (%)",
                            icon = Icons.Default.BatteryChargingFull,
                            iconColor = Color(0xFF4CAF50)
                        )
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        UsageInput(
                            value = uiState.unitRate,
                            onValueChange = { viewModel.onUnitRateChange(it) },
                            label = "Rate (₹/kWh)",
                            icon = Icons.Default.CurrencyRupee,
                            iconColor = Color.White
                        )
                    }
                }
            }

            item {
                Text("Weather", color = Color.White, fontWeight = FontWeight.Medium)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val conditions = listOf("Sunny", "Cloudy", "Rainy")
                    conditions.forEach { condition ->
                        val selected = uiState.weatherCondition == condition
                        Surface(
                            modifier = Modifier.weight(1f).clickable { viewModel.onWeatherChange(condition) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) primaryYellow else cardBg,
                            border = if (selected) null else BorderStroke(1.dp, Color.DarkGray)
                        ) {
                            Text(condition, modifier = Modifier.padding(12.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center, color = if (selected) Color.Black else Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            if (uiState.errorMessage != null) {
                item { Text(uiState.errorMessage!!, color = Color.Red, fontSize = 12.sp) }
            }

            item {
                Button(
                    onClick = { 
                        viewModel.calculateAndSave {
                            Toast.makeText(context, "Energy Data Logged!", Toast.LENGTH_SHORT).show()
                            onBack()
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = primaryYellow, contentColor = Color.Black)
                ) {
                    if (uiState.isLoading) CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.Black)
                    else Text("Save Energy Record", fontWeight = FontWeight.Bold)
                }
            }
            
            item { Spacer(modifier = Modifier.height(40.dp)) }
        }
    }
}

@Composable
fun UsageInput(value: String, onValueChange: (String) -> Unit, label: String, icon: ImageVector, iconColor: Color) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, color = Color.Gray, fontSize = 12.sp) },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        leadingIcon = { Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(20.dp)) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedBorderColor = Color(0xFFFFD600),
            unfocusedBorderColor = Color.DarkGray,
            focusedContainerColor = Color(0xFF1E1E1E),
            unfocusedContainerColor = Color(0xFF1E1E1E)
        )
    )
}
