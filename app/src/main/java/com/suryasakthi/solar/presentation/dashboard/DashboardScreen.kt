package com.suryasakthi.solar.presentation.dashboard

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.draw.scale
import androidx.hilt.navigation.compose.hiltViewModel
import com.suryasakthi.solar.domain.model.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel = hiltViewModel(),
    applianceViewModel: ApplianceViewModel = hiltViewModel(),
    onLogClick: () -> Unit = {},
    onProfileClick: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val applianceState by applianceViewModel.uiState.collectAsState()
    
    val primaryYellow = Color(0xFFFFD600)
    val darkBg = Color(0xFF121212)
    val cardBg = Color(0xFF1E1E1E)
    val lightGray = Color(0xFFBDBDBD)

    var showApplianceDialog by remember { mutableStateOf(false) }
    var selectedRecord by remember { mutableStateOf<SolarData?>(null) }

    Scaffold(
        containerColor = darkBg,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onLogClick,
                containerColor = primaryYellow,
                contentColor = Color.Black,
                shape = CircleShape,
                modifier = Modifier.padding(16.dp).size(64.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Data", modifier = Modifier.size(32.dp))
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // 1. Top Header Section
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
                        val greeting = when (hour) {
                            in 0..11 -> "Good Morning ☀️"
                            in 12..16 -> "Good Afternoon ☀️"
                            else -> "Good Evening 🌙"
                        }
                        Text(greeting, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text(
                            SimpleDateFormat("EEEE, dd MMM", Locale.getDefault()).format(Date()),
                            fontSize = 14.sp,
                            color = lightGray
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        var showNotifications by remember { mutableStateOf(false) }
                        Box {
                            IconButton(onClick = { showNotifications = !showNotifications }) {
                                BadgedBox(badge = { if(uiState.gridUsagePercentage > 40) Badge { Text("!") } }) {
                                    Icon(Icons.Default.Notifications, "Notifications", tint = primaryYellow)
                                }
                            }
                            DropdownMenu(
                                expanded = showNotifications,
                                onDismissRequest = { showNotifications = false },
                                containerColor = Color(0xFF2C2C2C),
                                modifier = Modifier.width(280.dp)
                            ) {
                                Text("Recent Alerts", color = primaryYellow, fontWeight = FontWeight.Bold, modifier = Modifier.padding(12.dp), fontSize = 14.sp)
                                if (uiState.gridUsagePercentage > 40) {
                                    DropdownMenuItem(
                                        text = { Text("High grid usage detected! Check AC status.", color = Color.White, fontSize = 12.sp) },
                                        onClick = { showNotifications = false },
                                        leadingIcon = { Icon(Icons.Default.Warning, null, tint = Color.Red, modifier = Modifier.size(16.dp)) }
                                    )
                                }
                                DropdownMenuItem(
                                    text = { Text("Solar peak: 12 PM - 3 PM today.", color = Color.White, fontSize = 12.sp) },
                                    onClick = { showNotifications = false },
                                    leadingIcon = { Icon(Icons.Default.WbSunny, null, tint = primaryYellow, modifier = Modifier.size(16.dp)) }
                                )
                                DropdownMenuItem(
                                    text = { Text("Appliance 'Pump' was left ON for 3h.", color = Color.White, fontSize = 12.sp) },
                                    onClick = { showNotifications = false },
                                    leadingIcon = { Icon(Icons.Default.Info, null, tint = Color.Gray, modifier = Modifier.size(16.dp)) }
                                )
                            }
                        }
                        IconButton(onClick = { viewModel.refreshData() }) {
                            Icon(Icons.Default.Refresh, "Refresh", tint = primaryYellow)
                        }
                        Surface(
                            shape = CircleShape,
                            color = cardBg,
                            onClick = onProfileClick
                        ) {
                            Icon(
                                Icons.Default.Person,
                                contentDescription = "Profile",
                                modifier = Modifier.padding(12.dp),
                                tint = primaryYellow
                            )
                        }
                    }
                }
            }

            // Smart Tip Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = primaryYellow.copy(alpha = 0.1f),
                    border = BorderStroke(1.dp, primaryYellow.copy(alpha = 0.3f))
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Lightbulb, null, tint = primaryYellow)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(uiState.smartTip, color = Color.White, fontSize = 13.sp)
                    }
                }
            }

            // 2. Main Solar Energy Progress Section
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp),
                    contentAlignment = Alignment.Center
                ) {
                    SolarProgressCircle(
                        solarPercentage = uiState.energyIndependence.toFloat() / 100f,
                        primaryColor = primaryYellow
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "${uiState.energyIndependence}%",
                            fontSize = 44.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                        Text("Solar Powered", fontSize = 14.sp, color = primaryYellow)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("${String.format("%.1f", uiState.solarUsedKwh)} kWh Solar", fontSize = 10.sp, color = primaryYellow)
                            Text(" • ", color = Color.Gray)
                            Text("${String.format("%.1f", uiState.gridUsedKwh)} kWh Grid", fontSize = 10.sp, color = Color.Red)
                        }
                    }
                }
            }

            // 3 & 4. Solar Gen & Consumption Cards
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    EnergyCard(
                        title = "Generated Today",
                        value = "${String.format("%.1f", uiState.todayEnergyKwh)} kWh",
                        icon = Icons.Default.WbSunny,
                        accentColor = primaryYellow,
                        modifier = Modifier.weight(1f)
                    )
                    val netEnergy = uiState.todayEnergyKwh - uiState.energyConsumedKwh
                    EnergyCard(
                        title = "Consumed Today",
                        value = "${String.format("%.1f", uiState.energyConsumedKwh)} kWh",
                        subtitle = if (netEnergy >= 0) "+${String.format("%.1f", netEnergy)} Exported" else "${String.format("%.1f", -netEnergy)} Grid",
                        icon = Icons.Default.Bolt,
                        accentColor = if (netEnergy >= 0) Color(0xFF4CAF50) else Color(0xFFF44336),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 5. Battery Status Section
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = cardBg)
                ) {
                    Row(
                        modifier = Modifier.padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BatteryIndicator(
                            percentage = uiState.batteryLevel.toFloat() / 100f,
                            color = primaryYellow
                        )
                        Spacer(modifier = Modifier.width(20.dp))
                        Column {
                            Text("Battery Status", color = lightGray, fontSize = 14.sp)
                            Text("${uiState.batteryLevel}% Charged", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                            Text(
                                if (uiState.todayEnergyKwh > uiState.energyConsumedKwh) "Charging ⚡" else "Discharging...",
                                color = if (uiState.todayEnergyKwh > uiState.energyConsumedKwh) primaryYellow else Color.Gray,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            // 10. Appliance Management Section
            item {
                Column {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Connected Appliances", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.White)
                        IconButton(onClick = { showApplianceDialog = true }) {
                            Icon(Icons.Default.AddCircle, contentDescription = "Add Appliance", tint = primaryYellow)
                        }
                    }
                    
                    if (applianceState.appliances.isEmpty()) {
                        Text("No appliances added. Add to track load.", color = Color.Gray, fontSize = 12.sp, modifier = Modifier.padding(vertical = 8.dp))
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(applianceState.appliances) { appliance ->
                            ApplianceCard(
                                appliance = appliance, 
                                primaryYellow = primaryYellow, 
                                onToggle = { applianceViewModel.toggleAppliance(appliance) },
                                onDelete = { applianceViewModel.deleteAppliance(appliance) }
                            )
                        }
                    }
                }
            }

            // 12. Recent Activity Section
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Recent Activity Log", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    if (uiState.activityLogs.isNotEmpty()) {
                        Text(
                            "${uiState.activityLogs.size} records",
                            color = primaryYellow.copy(alpha = 0.7f),
                            fontSize = 12.sp
                        )
                    }
                }
            }

            if (uiState.activityLogs.isEmpty()) {
                item { 
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = cardBg.copy(alpha = 0.5f))
                    ) {
                        Text(
                            "No recent activities recorded. Log data or toggle appliances to see history.",
                            color = Color.Gray,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(20.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            items(uiState.activityLogs.take(15)) { log ->
                ActivityLogItem(log, primaryYellow, cardBg)
            }
            
            item { Spacer(modifier = Modifier.height(100.dp)) }
        }
    }
}

@Composable
fun ActivityLogItem(log: ActivityLog, accentColor: Color, cardBg: Color) {
    Box(modifier = Modifier.fillMaxWidth()) {
        // Vertical Timeline Line
        Box(
            modifier = Modifier
                .padding(start = 24.dp)
                .width(2.dp)
                .fillMaxHeight()
                .background(Color.White.copy(alpha = 0.05f))
        )
        
        Row(
            modifier = Modifier
                .padding(vertical = 4.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val (icon, color) = when(log.type) {
                LogType.INFO -> Icons.Default.Info to Color(0xFF03A9F4)
                LogType.SUCCESS -> Icons.Default.CheckCircle to Color(0xFF4CAF50)
                LogType.WARNING -> Icons.Default.Warning to Color(0xFFFF9800)
                LogType.ALERT -> Icons.Default.NotificationsActive to Color(0xFFF44336)
            }
            
            // Timeline Dot
            Surface(
                modifier = Modifier.size(48.dp),
                shape = CircleShape,
                color = cardBg,
                border = BorderStroke(1.dp, color.copy(alpha = 0.2f))
            ) {
                Icon(
                    icon, 
                    null, 
                    tint = color, 
                    modifier = Modifier.padding(12.dp)
                )
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Card(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = cardBg)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(log.action, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        SimpleDateFormat("hh:mm a • dd MMM", Locale.getDefault()).format(Date(log.timestamp)), 
                        color = Color.Gray, 
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

@Composable
fun ApplianceCard(
    appliance: Appliance,
    primaryYellow: Color,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    val animatedScale by animateFloatAsState(if (appliance.isOn) 1.05f else 1f)
    val animatedElevation by animateDpAsState(if (appliance.isOn) 8.dp else 2.dp)

    Card(
        modifier = Modifier
            .width(155.dp)
            .height(200.dp)
            .scale(animatedScale)
            .clickable { onToggle() },
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (appliance.isOn) Color(0xFF2C2C2C) else Color(0xFF1E1E1E)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = animatedElevation),
        border = if(appliance.isOn) BorderStroke(1.5.dp, primaryYellow.copy(alpha = 0.6f)) else BorderStroke(1.dp, Color.White.copy(alpha = 0.05f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp).fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                // Status LED
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(if (appliance.isOn) Color.Green else Color.Gray, CircleShape)
                        .let { 
                            if(appliance.isOn) it.border(2.dp, Color.Green.copy(alpha = 0.3f), CircleShape) else it 
                        }
                )
                IconButton(onClick = onDelete, modifier = Modifier.size(24.dp)) {
                    Icon(Icons.Default.Close, contentDescription = "Delete", tint = Color.Gray.copy(alpha = 0.5f), modifier = Modifier.size(14.dp))
                }
            }
            
            val icon = when (appliance.iconName.lowercase()) {
                "fan" -> Icons.Default.Air
                "ac" -> Icons.Default.AcUnit
                "tv" -> Icons.Default.Tv
                "fridge" -> Icons.Default.Kitchen
                "wash" -> Icons.Default.LocalLaundryService
                "pump" -> Icons.Default.Water
                else -> Icons.Default.Bolt
            }

            // Icon with Glow
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(
                        if (appliance.isOn) primaryYellow.copy(alpha = 0.15f) else Color.White.copy(alpha = 0.03f), 
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    icon, 
                    contentDescription = null, 
                    tint = if (appliance.isOn) primaryYellow else Color.Gray, 
                    modifier = Modifier.size(28.dp)
                )
                if (appliance.isOn) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            color = primaryYellow.copy(alpha = 0.1f),
                            radius = size.width / 1.5f,
                            style = Stroke(width = 2.dp.toPx())
                        )
                    }
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    appliance.name, 
                    color = Color.White, 
                    fontSize = 14.sp, 
                    fontWeight = FontWeight.Bold, 
                    maxLines = 1,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    "${appliance.powerRatingWatts.toInt()}W", 
                    color = if(appliance.isOn) primaryYellow.copy(alpha = 0.8f) else Color.Gray, 
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    color = if(appliance.isOn) primaryYellow else Color.White.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        if (appliance.isOn) "ACTIVE" else "OFF",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        color = if (appliance.isOn) Color.Black else Color.Gray,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApplianceAddDialog(onDismiss: () -> Unit, onAdd: (String, Double, Double, String, String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var watts by remember { mutableStateOf("") }
    var hours by remember { mutableStateOf("") }
    var selectedIcon by remember { mutableStateOf("fan") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF1E1E1E),
        title = { Text("Add Appliance", color = Color.White) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Appliance Name") },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = Color(0xFFFFD600))
                )
                OutlinedTextField(
                    value = watts,
                    onValueChange = { watts = it },
                    label = { Text("Power (Watts)") },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = Color(0xFFFFD600))
                )
                OutlinedTextField(
                    value = hours,
                    onValueChange = { hours = it },
                    label = { Text("Est. Daily Hours") },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = Color(0xFFFFD600))
                )
                
                Text("Icon Type", color = Color.Gray, fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    listOf("fan", "ac", "tv", "fridge", "wash", "pump").forEach { icon ->
                        FilterChip(
                            selected = selectedIcon == icon,
                            onClick = { selectedIcon = icon },
                            label = { Text(icon.replaceFirstChar { it.uppercase() }) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color(0xFFFFD600).copy(alpha = 0.2f), selectedLabelColor = Color(0xFFFFD600))
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val w = watts.toDoubleOrNull() ?: 0.0
                val h = hours.toDoubleOrNull() ?: 0.0
                if (name.isNotBlank()) onAdd(name, w, h, "General", selectedIcon)
            }) {
                Text("Add Device", color = Color(0xFFFFD600), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = Color.Gray) }
        }
    )
}

@Composable
fun SolarProgressCircle(solarPercentage: Float, primaryColor: Color) {
    val animatedProgress = animateFloatAsState(targetValue = solarPercentage, animationSpec = tween(1500, easing = FastOutSlowInEasing))
    
    Canvas(modifier = Modifier.size(200.dp)) {
        drawArc(
            color = Color.White.copy(alpha = 0.1f),
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
        )
        drawArc(
            color = primaryColor,
            startAngle = -90f,
            sweepAngle = 360f * animatedProgress.value,
            useCenter = false,
            style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

@Composable
fun EnergyCard(title: String, value: String, subtitle: String? = null, icon: ImageVector, accentColor: Color, modifier: Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Icon(icon, contentDescription = null, tint = accentColor)
            Spacer(modifier = Modifier.height(12.dp))
            Text(value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text(title, fontSize = 11.sp, color = Color(0xFFBDBDBD))
            if (subtitle != null) {
                Text(subtitle, fontSize = 10.sp, color = accentColor, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
fun BatteryIndicator(percentage: Float, color: Color) {
    Box(
        modifier = Modifier
            .size(50.dp, 80.dp)
            .border(2.dp, color.copy(alpha = 0.3f), RoundedCornerShape(6.dp))
            .padding(4.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        val animatedHeight = animateFloatAsState(targetValue = percentage, animationSpec = tween(1000))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(animatedHeight.value.coerceIn(0.1f, 1f))
                .clip(RoundedCornerShape(3.dp))
                .background(color)
        )
    }
}
