package com.example.finincecontrol.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.finincecontrol.ui.screens.add_transaction.AddTransactionScreen
import com.example.finincecontrol.ui.screens.category_manager.CategoryManagerScreen
import com.example.finincecontrol.ui.screens.dashboard.DashboardScreen
import com.example.finincecontrol.ui.screens.more.MoreScreen
import com.example.finincecontrol.ui.screens.report.ReportScreen

@Composable
fun AppNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Dashboard.route,
        modifier = modifier
    ) {
        composable(Screen.Dashboard.route) {
            DashboardScreen()
        }
        composable(Screen.AddTransaction.route) {
            AddTransactionScreen()
        }
        composable(Screen.CategoryManager.route) {
            CategoryManagerScreen()
        }
        composable(Screen.Report.route) {
            ReportScreen()
        }
        composable(Screen.More.route) {
            MoreScreen(
                onNavigateToCategoryManager = {
                    navController.navigate(Screen.CategoryManager.route)
                }
            )
        }
    }
}
