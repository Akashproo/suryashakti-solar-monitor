package com.suryasakthi.solar.presentation.profile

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
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import android.widget.Toast
import coil.compose.AsyncImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val profile = uiState.userProfile
    
    val primaryYellow = Color(0xFFFFD600)
    val darkBg = Color(0xFF121212)
    val cardBg = Color(0xFF1E1E1E)
    val lightGray = Color(0xFFBDBDBD)
    val context = LocalContext.current

    var showEditDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = darkBg,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("My Profile", fontWeight = FontWeight.Bold, color = Color.White) },
                actions = {
                    IconButton(onClick = { showEditDialog = true }) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit Profile", tint = primaryYellow)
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
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // 1. Top Profile Header
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        modifier = Modifier.size(100.dp),
                        shape = CircleShape,
                        color = cardBg,
                        border = BorderStroke(2.dp, primaryYellow)
                    ) {
                        if (profile.photoUrl.isNotEmpty()) {
                            AsyncImage(
                                model = profile.photoUrl,
                                contentDescription = "Profile Photo",
                                modifier = Modifier.fillMaxSize().clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Icon(
                                Icons.Default.Person,
                                contentDescription = null,
                                modifier = Modifier.padding(20.dp),
                                tint = primaryYellow
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(profile.name.ifEmpty { "User" }, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text(profile.email, fontSize = 14.sp, color = lightGray)
                    Text("Green Energy Contributor ☀️", fontSize = 14.sp, color = primaryYellow, modifier = Modifier.padding(top = 4.dp))
                }
            }

            // Energy Independence Score
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = cardBg)
                ) {
                    Row(
                        modifier = Modifier.padding(24.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(80.dp)) {
                            CircularProgressIndicator(
                                progress = { uiState.energyIndependenceScore.toFloat() / 100f },
                                modifier = Modifier.fillMaxSize(),
                                color = primaryYellow,
                                strokeWidth = 8.dp,
                                trackColor = Color.White.copy(alpha = 0.1f),
                            )
                            Text("${uiState.energyIndependenceScore}%", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.width(20.dp))
                        Column {
                            Text("Solar Reliance", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Text("You are using ${uiState.energyIndependenceScore}% renewable energy.", color = lightGray, fontSize = 12.sp)
                        }
                    }
                }
            }

            // User Information Section
            item {
                SectionTitle("Information")
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = cardBg)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        InfoRow("Location", profile.location.ifEmpty { "Not Set" }, Icons.Default.LocationOn)
                        InfoRow("Solar Capacity", "${profile.panelCapacityKwp} kWp", Icons.Default.SolarPower)
                        InfoRow("Tariff Rate", "₹${profile.tariffRate}/kWh", Icons.Default.Payments)
                        InfoRow("Total Savings", "₹${String.format("%.0f", uiState.totalMoneySaved)}", Icons.Default.CurrencyRupee)
                    }
                }
            }

            // Achievement & Badge Section
            item {
                SectionTitle("Eco Achievements")
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    item { BadgeCard("Early Adopter", Icons.Default.Star, primaryYellow) }
                    item { BadgeCard("Carbon Reducer", Icons.Default.Eco, Color(0xFF4CAF50)) }
                    item { BadgeCard("Grid Independent", Icons.Default.Bolt, Color(0xFF2196F3)) }
                    item { BadgeCard("Solar Expert", Icons.Default.AutoAwesome, Color(0xFFFF9800)) }
                }
            }

            // Settings Section
            item {
                SectionTitle("App Settings")
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = cardBg)
                ) {
                    Column {
                        SettingItem("Dark Mode", Icons.Default.DarkMode) {
                            viewModel.toggleDarkMode()
                            Toast.makeText(context, "Preference saved", Toast.LENGTH_SHORT).show()
                        }
                        SettingItem("Notification Alerts", Icons.Default.Notifications) {
                            viewModel.toggleNotifications()
                            Toast.makeText(context, "Alerts enabled", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }

            // Logout Button
            item {
                Button(
                    onClick = { viewModel.signOut() },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.05f), contentColor = Color(0xFFF44336)),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Color(0xFFF44336).copy(alpha = 0.3f))
                ) {
                    Icon(Icons.Default.Logout, null)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Logout", fontWeight = FontWeight.Bold)
                }
            }

            item { Spacer(modifier = Modifier.height(20.dp)) }
        }
    }

    if (showEditDialog) {
        EditProfileDialog(
            currentName = profile.name,
            currentLocation = profile.location,
            currentCapacity = profile.panelCapacityKwp,
            currentTariff = profile.tariffRate,
            onDismiss = { showEditDialog = false },
            onSave = { name, loc, cap, tariff ->
                viewModel.updateProfile(name, loc, cap, tariff)
                showEditDialog = false
                Toast.makeText(context, "Profile updated!", Toast.LENGTH_SHORT).show()
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileDialog(
    currentName: String,
    currentLocation: String,
    currentCapacity: Double,
    currentTariff: Double,
    onDismiss: () -> Unit,
    onSave: (String, String, Double, Double) -> Unit
) {
    var name by remember { mutableStateOf(currentName) }
    var location by remember { mutableStateOf(currentLocation) }
    var capacity by remember { mutableStateOf(currentCapacity.toString()) }
    var tariff by remember { mutableStateOf(currentTariff.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF1E1E1E),
        title = { Text("Edit Profile", color = Color.White) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Full Name") },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = Color(0xFFFFD600))
                )
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("Location") },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = Color(0xFFFFD600))
                )
                OutlinedTextField(
                    value = capacity,
                    onValueChange = { capacity = it },
                    label = { Text("Panel Capacity (kWp)") },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = Color(0xFFFFD600))
                )
                OutlinedTextField(
                    value = tariff,
                    onValueChange = { tariff = it },
                    label = { Text("Tariff Rate (₹/kWh)") },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = Color(0xFFFFD600))
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onSave(name, location, capacity.toDoubleOrNull() ?: 0.0, tariff.toDoubleOrNull() ?: 0.0)
            }) {
                Text("Save Changes", color = Color(0xFFFFD600), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = Color.Gray) }
        }
    )
}

@Composable
fun SectionTitle(title: String) {
    Text(
        text = title,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        color = Color.White,
        modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
    )
}

@Composable
fun InfoRow(label: String, value: String, icon: ImageVector) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = Color(0xFFFFD600), modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(label, color = Color(0xFFBDBDBD), fontSize = 12.sp)
            Text(value, color = Color.White, fontWeight = FontWeight.Medium, fontSize = 14.sp)
        }
    }
}

@Composable
fun BadgeCard(name: String, icon: ImageVector, color: Color) {
    Surface(
        modifier = Modifier.width(100.dp),
        shape = RoundedCornerShape(20.dp),
        color = Color(0xFF2C2C2C),
        border = BorderStroke(1.dp, color.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, null, tint = color, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(name, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        }
    }
}

@Composable
fun SettingItem(label: String, icon: ImageVector, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onClick() }.padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = Color.Gray, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(16.dp))
            Text(label, color = Color.White, fontSize = 14.sp)
        }
        Icon(Icons.Default.ChevronRight, null, tint = Color.Gray, modifier = Modifier.size(20.dp))
    }
}
