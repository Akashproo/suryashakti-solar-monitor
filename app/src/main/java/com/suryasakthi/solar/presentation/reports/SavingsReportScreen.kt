package com.suryasakthi.solar.presentation.reports

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.suryasakthi.solar.presentation.theme.SolarGreen
import com.suryasakthi.solar.presentation.theme.SolarYellow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavingsReportScreen() {
    Scaffold(
        containerColor = Color(0xFF121212),
        topBar = {
            TopAppBar(
                title = { Text("Savings Report", color = Color.White, fontWeight = FontWeight.Bold) },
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
            // Month Selector
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().background(Color(0xFF1E1E1E), RoundedCornerShape(12.dp)).padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("May 2024", color = Color.White, fontWeight = FontWeight.Medium)
                    Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = Color.Gray)
                }
            }

            // Savings Hero Card
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = SolarGreen)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("You Saved", color = Color.White, fontSize = 16.sp)
                        Text("₹ 2450", color = Color.White, fontSize = 48.sp, fontWeight = FontWeight.Black)
                        Text("This Month", color = Color.White.copy(alpha = 0.7f), fontSize = 14.sp)
                    }
                }
            }

            // Savings Trend
            item {
                Text("Savings Trend (₹)", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(16.dp))
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E))
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().height(150.dp).padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Bar(heightFraction = 0.4f, label = "Jan")
                        Bar(heightFraction = 0.6f, label = "Feb")
                        Bar(heightFraction = 0.5f, label = "Mar")
                        Bar(heightFraction = 0.8f, label = "Apr")
                        Bar(heightFraction = 1.0f, label = "May", color = SolarGreen)
                    }
                }
            }

            // Solar vs Grid Donut (Simplified)
            item {
                Text("Solar vs Grid", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(16.dp))
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E))
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(100.dp).background(SolarGreen, RoundedCornerShape(50.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(modifier = Modifier.size(60.dp).background(Color(0xFF1E1E1E), RoundedCornerShape(30.dp)))
                        }
                        Spacer(modifier = Modifier.width(32.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            LegendItem(label = "Solar", color = SolarGreen, value = "75%")
                            LegendItem(label = "Grid", color = Color.Red, value = "25%")
                        }
                    }
                }
            }
            
            item { Spacer(modifier = Modifier.height(20.dp)) }
        }
    }
}

@Composable
fun Bar(heightFraction: Float, label: String, color: Color = Color(0xFFE0E0E0)) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .width(30.dp)
                .fillMaxHeight(heightFraction)
                .background(color, RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
        )
        Text(label, color = Color.Gray, fontSize = 10.sp, modifier = Modifier.padding(top = 4.dp))
    }
}

@Composable
fun LegendItem(label: String, color: Color, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(10.dp).background(color, RoundedCornerShape(2.dp)))
        Spacer(modifier = Modifier.width(8.dp))
        Text(label, color = Color.Gray, fontSize = 12.sp, modifier = Modifier.width(50.dp))
        Text(value, color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}
