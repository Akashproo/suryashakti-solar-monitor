package com.suryasakthi.solar.presentation.add_data

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.suryasakthi.solar.domain.model.SolarData
import com.suryasakthi.solar.presentation.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddDataScreen(
    viewModel: AddDataViewModel = hiltViewModel()
) {
    var genUnits by remember { mutableStateOf("") }
    var consUnits by remember { mutableStateOf("") }
    var battery by remember { mutableStateOf("") }
    var weather by remember { mutableStateOf("Sunny") }
    
    val isSaved by viewModel.isSaved.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(isSaved) {
        if (isSaved) {
            snackbarHostState.showSnackbar("Data logged successfully!")
            genUnits = ""; consUnits = ""; battery = ""
            viewModel.resetSavedState()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = Color(0xFF0D0D0D),
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Daily Energy Log", color = Color.White, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text("Enter today's details to update your dashboard.", color = Color.Gray, fontSize = 14.sp)

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A))
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    
                    LogInputField("Solar Generated (kWh)", genUnits, { genUnits = it }, Icons.Default.WbSunny)
                    
                    LogInputField("Energy Consumed (kWh)", consUnits, { consUnits = it }, Icons.Default.Home)
                    
                    LogInputField("Battery Level (%)", battery, { battery = it }, Icons.Default.BatteryFull)

                    Text("Weather Condition", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        WeatherChip("Sunny", Icons.Default.WbSunny, weather == "Sunny") { weather = "Sunny" }
                        WeatherChip("Cloudy", Icons.Default.Cloud, weather == "Cloudy") { weather = "Cloudy" }
                        WeatherChip("Rainy", Icons.Default.Thunderstorm, weather == "Rainy") { weather = "Rainy" }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = {
                            val data = SolarData(
                                energyKwh = genUnits.toDoubleOrNull() ?: 0.0,
                                energyConsumedKwh = consUnits.toDoubleOrNull() ?: 0.0,
                                batteryPercentage = battery.toIntOrNull() ?: 0,
                                weatherCondition = weather,
                                energyExportedKwh = maxOf(0.0, (genUnits.toDoubleOrNull() ?: 0.0) - (consUnits.toDoubleOrNull() ?: 0.0))
                            )
                            viewModel.saveDataDirectly(data)
                        },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SolarYellowAction)
                    ) {
                        Text("SAVE TODAY'S DATA", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun LogInputField(label: String, value: String, onValueChange: (String) -> Unit, icon: ImageVector) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        leadingIcon = { Icon(icon, contentDescription = null, tint = SolarYellowAction) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = SolarYellowAction,
            unfocusedBorderColor = Color.Gray.copy(alpha = 0.2f),
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedLabelColor = SolarYellowAction,
            unfocusedLabelColor = Color.Gray
        )
    )
}

@Composable
fun WeatherChip(label: String, icon: ImageVector, isSelected: Boolean, onSelect: () -> Unit) {
    Surface(
        modifier = Modifier.clickable { onSelect() },
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) SolarYellowAction else Color(0xFF252525)
    ) {
        Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = if (isSelected) Color.Black else Color.Gray, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(label, color = if (isSelected) Color.Black else Color.Gray, fontSize = 12.sp)
        }
    }
}
