package com.example.finincecontrol.ui.navigation

sealed class Screen(val route: String) {
    object Dashboard : Screen("dashboard")
    object AddTransaction : Screen("add_transaction")
    object CategoryManager : Screen("category_manager")
    object Report : Screen("report")
    object More : Screen("more")
}
