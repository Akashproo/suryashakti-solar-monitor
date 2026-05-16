package com.suryasakthi.solar.presentation.main

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.suryasakthi.solar.presentation.ai.AiAssistantScreen
import com.suryasakthi.solar.presentation.analytics.AnalyticsScreen
import com.suryasakthi.solar.presentation.consumption.ConsumptionTrackerScreen
import com.suryasakthi.solar.presentation.dashboard.DashboardScreen
import com.suryasakthi.solar.presentation.jalsanchay.JalSanchayScreen
import com.suryasakthi.solar.presentation.navigation.Screen
import com.suryasakthi.solar.presentation.profile.ProfileScreen
import com.suryasakthi.solar.presentation.reports.SavingsReportScreen
import com.suryasakthi.solar.presentation.suggestions.PeakSuggestionScreen

@Composable
fun MainContent() {
    val navController = rememberNavController()
    
    val primaryYellow = Color(0xFFFFD600)
    val darkBg = Color(0xFF121212)

    val items = listOf(
        BottomNavItem(Screen.Dashboard, Icons.Default.Home, "Home"),
        BottomNavItem(Screen.Analytics, Icons.Default.BarChart, "Analytics"),
        BottomNavItem(Screen.Suggestions, Icons.Default.SmartToy, "AI Assistant"),
        BottomNavItem(Screen.Profile, Icons.Default.Person, "Profile")
    )

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = Color(0xFF1E1E1E),
                tonalElevation = 8.dp
            ) {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination

                items.forEach { item ->
                    val selected = currentDestination?.hierarchy?.any { it.route == item.screen.route } == true
                    
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            navController.navigate(item.screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                item.icon,
                                contentDescription = item.label
                            )
                        },
                        label = {
                            Text(
                                text = item.label,
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = primaryYellow,
                            selectedTextColor = primaryYellow,
                            indicatorColor = primaryYellow.copy(alpha = 0.1f),
                            unselectedIconColor = Color.Gray,
                            unselectedTextColor = Color.Gray
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(darkBg)
                .padding(innerPadding)
                .statusBarsPadding()
        ) {
            NavHost(
                navController = navController,
                startDestination = Screen.Dashboard.route,
                modifier = Modifier.fillMaxSize()
            ) {
                composable(Screen.Dashboard.route) { 
                    DashboardScreen(
                        onLogClick = { navController.navigate(Screen.ConsumptionTracker.route) },
                        onProfileClick = { navController.navigate(Screen.Profile.route) }
                    )
                }
                composable(Screen.Analytics.route) { 
                    AnalyticsScreen(
                        onAddReading = { navController.navigate(Screen.ConsumptionTracker.route) },
                        onBack = { navController.popBackStack() }
                    )
                }
                composable(Screen.Suggestions.route) { 
                    AiAssistantScreen()
                }
                composable(Screen.Savings.route) { 
                    SavingsReportScreen() 
                }
                composable(Screen.Profile.route) { 
                    ProfileScreen() 
                }
                composable(Screen.ConsumptionTracker.route) {
                    ConsumptionTrackerScreen(onBack = { navController.popBackStack() })
                }
            }
        }
    }
}

data class BottomNavItem(
    val screen: Screen,
    val icon: ImageVector,
    val label: String
)
