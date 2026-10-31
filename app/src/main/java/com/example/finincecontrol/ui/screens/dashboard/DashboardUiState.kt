package com.example.finincecontrol.ui.screens.dashboard

import androidx.compose.ui.graphics.Color
import com.example.finincecontrol.domain.model.CategoryType

data class CategoryExpenseItem(
    val categoryId: Long,
    val nameKey: String,
    val customName: String?,
    val amount: Double,
    val percentage: Float,
    val color: Color
)

data class RecentTransactionItem(
    val id: Long,
    val categoryNameKey: String,
    val customName: String?,
    val iconName: String,
    val type: CategoryType,
    val amount: Double,
    val date: Long,
    val note: String?,
    val receiptPhotoPath: String? = null
)

data class DashboardUiState(
    val householdName: String = "रामबहादुर थारू",
    val selectedSeason: String = "धान सिजन",
    val selectedYear: String = "2083",
    val totalBalance: Double = 0.0,
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val totalLoan: Double = 0.0,
    val expenseBreakdown: List<CategoryExpenseItem> = emptyList(),
    val recentTransactions: List<RecentTransactionItem> = emptyList(),
    val allTransactions: List<RecentTransactionItem> = emptyList(),
    val isLoading: Boolean = false
)
