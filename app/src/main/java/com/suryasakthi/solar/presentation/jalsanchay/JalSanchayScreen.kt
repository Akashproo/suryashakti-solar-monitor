package com.suryasakthi.solar.presentation.jalsanchay

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JalSanchayScreen() {
    val lightBlue = Color(0xFFE3F2FD)
    val primaryBlue = Color(0xFF0288D1)
    val oceanBlue = Color(0xFF01579B)
    val backgroundColor = Color(0xFFF8FBFF)

    Scaffold(
        containerColor = backgroundColor,
        bottomBar = {
            NavigationBar(containerColor = Color.White, tonalElevation = 8.dp) {
                NavigationBarItem(selected = true, onClick = {}, icon = { Icon(Icons.Default.Home, "Home") }, label = { Text("Home") })
                NavigationBarItem(selected = false, onClick = {}, icon = { Icon(Icons.Default.BarChart, "Reports") }, label = { Text("Reports") })
                NavigationBarItem(selected = false, onClick = {}, icon = { Icon(Icons.Default.Lightbulb, "Tips") }, label = { Text("Tips") })
                NavigationBarItem(selected = false, onClick = {}, icon = { Icon(Icons.Default.Person, "Profile") }, label = { Text("Profile") })
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // 1. Top Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Welcome Back, Akash!", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = oceanBlue)
                        Text("13 May 2026", fontSize = 14.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.height(4.dp))
                        Surface(color = lightBlue, shape = RoundedCornerShape(12.dp)) {
                            Text(
                                "Save Water, Save Future 💧",
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = primaryBlue
                            )
                        }
                    }
                    Surface(shape = CircleShape, color = Color.White, shadowElevation = 2.dp) {
                        Icon(Icons.Default.NotificationsNone, "Notify", modifier = Modifier.padding(10.dp), tint = oceanBlue)
                    }
                }
            }

            // 2. Main Water Tank Section
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Tank Storage Status", fontWeight = FontWeight.Bold, color = Color.Gray)
                        Spacer(modifier = Modifier.height(20.dp))
                        
                        WaterTankView(fillLevel = 0.75f)
                        
                        Spacer(modifier = Modifier.height(20.dp))
                        Text("750L / 1000L", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = oceanBlue)
                        Text("Tank is 75% Full", fontSize = 14.sp, color = Color.Gray)
                    }
                }
            }

            // 3 & 4. Savings Cards Row
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    SavingsCard(
                        title = "Saved Today",
                        value = "120L",
                        icon = Icons.Default.WaterDrop,
                        color = primaryBlue,
                        modifier = Modifier.weight(1f)
                    )
                    SavingsCard(
                        title = "Total Saved",
                        value = "12,450L",
                        icon = Icons.Default.CloudDownload,
                        color = Color(0xFF4CAF50),
                        modifier = Modifier.weight(1f),
                        subtitle = "For 25 Days"
                    )
                }
            }

            // 5. Rainfall Entry
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = oceanBlue)
                ) {
                    Row(
                        modifier = Modifier.padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Rainfall Today", color = Color.White.copy(alpha = 0.7f), fontSize = 14.sp)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CloudQueue, null, tint = Color.White, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Enter mm", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            }
                        }
                        
                        var rainfall by remember { mutableStateOf("") }
                        OutlinedTextField(
                            value = rainfall,
                            onValueChange = { rainfall = it },
                            modifier = Modifier.width(80.dp),
                            placeholder = { Text("0", color = Color.White.copy(alpha = 0.5f)) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color.White,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.5f),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(12.dp)
                        )
                        
                        Spacer(modifier = Modifier.width(12.dp))
                        
                        Button(
                            onClick = {},
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = oceanBlue),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp)
                        ) {
                            Text("Add")
                        }
                    }
                }
            }

            // 6. User Setup
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, lightBlue)
                ) {
                    Row(
                        modifier = Modifier.padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(color = lightBlue, shape = CircleShape, modifier = Modifier.size(48.dp)) {
                                Icon(Icons.Default.SettingsInputComponent, null, tint = primaryBlue, modifier = Modifier.padding(12.dp))
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text("Roof Area: 1200 sq.ft", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("Capacity: 1000 Liters", color = Color.Gray, fontSize = 12.sp)
                            }
                        }
                        IconButton(onClick = {}) {
                            Icon(Icons.Default.Edit, "Edit", tint = primaryBlue, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }

            // 7. Monthly Analytics
            item {
                Column {
                    Text("Monthly Collection", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = oceanBlue)
                    Spacer(modifier = Modifier.height(16.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth().height(200.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Box(modifier = Modifier.padding(20.dp)) {
                            SimpleAnalyticsChart()
                        }
                    }
                }
            }

            // 8. Impact Score
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = Color(0xFFE8F5E9)
                ) {
                    Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                        Surface(color = Color(0xFFC8E6C9), shape = CircleShape, modifier = Modifier.size(56.dp)) {
                            Icon(Icons.Default.Eco, null, tint = Color(0xFF2E7D32), modifier = Modifier.padding(14.dp))
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text("Eco Score: 85/100", fontWeight = FontWeight.Bold, color = Color(0xFF1B5E20))
                            Text("Groundwater usage reduced by 15%", fontSize = 12.sp, color = Color(0xFF2E7D32))
                            Text("You saved water for 8 days!", fontSize = 12.sp, color = Color(0xFF2E7D32), fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }

            // 9. Tips Section
            item {
                Column {
                    Text("Saving Tips", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = oceanBlue)
                    Spacer(modifier = Modifier.height(12.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        items(listOf(
                            "Clean rooftop regularly" to Icons.Default.CleaningServices,
                            "Use filters before storage" to Icons.Default.FilterAlt,
                            "Reuse overflow water" to Icons.Default.RestartAlt
                        )) { (tip, icon) ->
                            TipCard(tip, icon, primaryBlue)
                        }
                    }
                }
            }
            
            item { Spacer(modifier = Modifier.height(20.dp)) }
        }
    }
}

@Composable
fun WaterTankView(fillLevel: Float) {
    val infiniteTransition = rememberInfiniteTransition()
    val waveOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2 * Math.PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )

    Box(
        modifier = Modifier
            .size(160.dp)
            .border(4.dp, Color(0xFFE1F5FE), CircleShape)
            .padding(8.dp)
            .clip(CircleShape)
            .background(Color(0xFFF1F8FE)),
        contentAlignment = Alignment.BottomCenter
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            val fillHeight = height * fillLevel
            
            val path = Path()
            path.moveTo(0f, height)
            path.lineTo(0f, height - fillHeight)
            
            for (x in 0..width.toInt()) {
                val y = height - fillHeight + (8f * sin(x * 0.05f + waveOffset))
                path.lineTo(x.toFloat(), y)
            }
            
            path.lineTo(width, height)
            path.close()
            
            drawPath(
                path = path,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF03A9F4), Color(0xFF01579B))
                )
            )
        }
        
        Text(
            "${(fillLevel * 100).toInt()}%",
            modifier = Modifier.align(Alignment.Center),
            fontSize = 32.sp,
            fontWeight = FontWeight.Black,
            color = if (fillLevel > 0.4f) Color.White else Color(0xFF0288D1)
        )
    }
}

@Composable
fun SavingsCard(title: String, value: String, icon: ImageVector, color: Color, modifier: Modifier, subtitle: String? = null) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Surface(color = color.copy(alpha = 0.1f), shape = CircleShape, modifier = Modifier.size(36.dp)) {
                Icon(icon, null, tint = color, modifier = Modifier.padding(8.dp))
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.Black)
            Text(title, fontSize = 12.sp, color = Color.Gray)
            if (subtitle != null) {
                Text(subtitle, fontSize = 10.sp, color = color, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
fun TipCard(text: String, icon: ImageVector, color: Color) {
    Surface(
        modifier = Modifier.width(160.dp),
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFF1F8FE))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Icon(icon, null, tint = color, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.height(12.dp))
            Text(text, fontSize = 13.sp, fontWeight = FontWeight.Medium, lineHeight = 18.sp)
        }
    }
}

@Composable
fun SimpleAnalyticsChart() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height
        val barWidth = width / 7.5f
        val data = listOf(0.4f, 0.6f, 0.8f, 0.5f, 0.9f, 0.7f)
        
        data.forEachIndexed { index, value ->
            val barHeight = height * value
            drawRoundRect(
                color = if(index == 4) Color(0xFF0288D1) else Color(0xFFE1F5FE),
                topLeft = androidx.compose.ui.geometry.Offset(index * (barWidth + 15f), height - barHeight),
                size = androidx.compose.ui.geometry.Size(barWidth, barHeight),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(10f, 10f)
            )
        }
    }
}
