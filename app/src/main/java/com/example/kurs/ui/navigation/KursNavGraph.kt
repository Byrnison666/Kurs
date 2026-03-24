package com.example.kurs.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.kurs.ui.add.AddMedicationScreen
import com.example.kurs.ui.calendar.CalendarScreen
import com.example.kurs.ui.home.HomeScreen
import com.example.kurs.ui.statistics.StatisticsScreen

data class BottomNavItem(
    val screen: Screen,
    val label: String,
    val icon: ImageVector
)

@Composable
fun KursNavGraph() {
    val navController = rememberNavController()
    Scaffold(
        bottomBar = { KursBottomNav(navController) }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier
        ) {
            composable(Screen.Home.route) {
                HomeScreen(navController = navController, paddingValues = padding)
            }
            composable(Screen.AddMedication.route) {
                AddMedicationScreen(navController = navController, paddingValues = padding)
            }
            composable(Screen.Calendar.route) {
                CalendarScreen(paddingValues = padding)
            }
            composable(Screen.Statistics.route) {
                StatisticsScreen(paddingValues = padding)
            }
        }
    }
}

@Composable
fun KursBottomNav(navController: NavController) {
    val items = listOf(
        BottomNavItem(Screen.Home, "Главная", Icons.Default.Home),
        BottomNavItem(Screen.AddMedication, "Добавить", Icons.Default.Add),
        BottomNavItem(Screen.Calendar, "Календарь", Icons.Default.DateRange),
        BottomNavItem(Screen.Statistics, "Статистика", Icons.Default.BarChart),
    )
    NavigationBar {
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route
        items.forEach { item ->
            NavigationBarItem(
                selected = currentRoute == item.screen.route,
                onClick = {
                    navController.navigate(item.screen.route) {
                        launchSingleTop = true
                        popUpTo(Screen.Home.route)
                    }
                },
                icon = { Icon(item.icon, contentDescription = item.label) },
                label = { Text(item.label) }
            )
        }
    }
}
