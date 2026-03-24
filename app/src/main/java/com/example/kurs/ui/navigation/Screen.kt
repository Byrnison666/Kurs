package com.example.kurs.ui.navigation

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object AddMedication : Screen("add_medication")
    object Calendar : Screen("calendar")
    object Statistics : Screen("statistics")
}
