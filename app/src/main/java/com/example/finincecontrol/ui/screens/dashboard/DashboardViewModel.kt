package com.example.finincecontrol.ui.screens.dashboard

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.finincecontrol.data.repository.CategoryRepository
import com.example.finincecontrol.data.repository.TransactionRepository
import com.example.finincecontrol.domain.model.CategoryType
import com.example.finincecontrol.util.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

val breakdownColors = listOf(
    Color(0xFFAB1118), // Red
    Color(0xFF964900), // Brown/Orange
    Color(0xFF2E7D32), // Green
    Color(0xFF1976D2), // Blue
    Color(0xFF7B1FA2)  // Purple
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val categoryRepository: CategoryRepository,
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    val uiState: StateFlow<DashboardUiState> = combine(
        userPreferencesRepository.householdName,
        userPreferencesRepository.selectedSeason,
        userPreferencesRepository.selectedYear,
        transactionRepository.getAllTransactions(),
        categoryRepository.getAllCategories()
    ) { name, season, year, transactions, categories ->
        val categoryMap = categories.associateBy { it.id }

        // Filter transactions strictly for the selected Season and Year
        val seasonTransactions = transactions.filter { it.season == season && it.year == year }

        var incomeTotal = 0.0
        var expenseTotal = 0.0
        var loanTotal = 0.0

        val categoryExpenseMap = mutableMapOf<Long, Double>()

        seasonTransactions.forEach { tx ->
            when (tx.type) {
                CategoryType.INCOME -> incomeTotal += tx.amount
                CategoryType.EXPENSE -> {
                    expenseTotal += tx.amount
                    categoryExpenseMap[tx.categoryId] = (categoryExpenseMap[tx.categoryId] ?: 0.0) + tx.amount
                }
                CategoryType.LOAN -> loanTotal += tx.amount
            }
        }

        val balanceTotal = incomeTotal - expenseTotal

        val breakdown = categoryExpenseMap.entries
            .sortedByDescending { it.value }
            .take(4)
            .mapIndexed { index, entry ->
                val cat = categoryMap[entry.key]
                val amount = entry.value
                val percentage = if (expenseTotal > 0) ((amount / expenseTotal) * 100).toFloat() else 0f
                CategoryExpenseItem(
                    categoryId = entry.key,
                    nameKey = cat?.nameKey ?: "cat_other_household",
                    customName = cat?.customName,
                    amount = amount,
                    percentage = percentage,
                    color = breakdownColors[index % breakdownColors.size]
                )
            }

        val recents = seasonTransactions.map { tx ->
            val cat = categoryMap[tx.categoryId]
            RecentTransactionItem(
                id = tx.id,
                categoryNameKey = cat?.nameKey ?: "cat_other_household",
                customName = cat?.customName,
                iconName = cat?.iconName ?: "payments",
                type = tx.type,
                amount = tx.amount,
                date = tx.date,
                note = tx.note,
                receiptPhotoPath = tx.receiptPhotoPath
            )
        }

        val allTxItems = seasonTransactions.map { tx ->
            val cat = categoryMap[tx.categoryId]
            RecentTransactionItem(
                id = tx.id,
                categoryNameKey = cat?.nameKey ?: "cat_other_household",
                customName = cat?.customName,
                iconName = cat?.iconName ?: "payments",
                type = tx.type,
                amount = tx.amount,
                date = tx.date,
                note = tx.note,
                receiptPhotoPath = tx.receiptPhotoPath
            )
        }

        DashboardUiState(
            householdName = name,
            selectedSeason = season,
            selectedYear = year,
            totalBalance = balanceTotal,
            totalIncome = incomeTotal,
            totalExpense = expenseTotal,
            totalLoan = loanTotal,
            expenseBreakdown = breakdown,
            recentTransactions = recents,
            allTransactions = allTxItems,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DashboardUiState(isLoading = true)
    )

    fun updateSeason(season: String) {
        viewModelScope.launch {
            userPreferencesRepository.saveSeason(season)
        }
    }

    fun updateYear(year: String) {
        viewModelScope.launch {
            userPreferencesRepository.saveYear(year)
        }
    }

    fun deleteTransaction(transactionId: Long) {
        viewModelScope.launch {
            val allTx = transactionRepository.getAllTransactions().first()
            val target = allTx.find { it.id == transactionId }
            if (target != null) {
                transactionRepository.deleteTransaction(target)
            }
        }
    }
}
