package com.example.finincecontrol.ui.screens.dashboard

import android.graphics.BitmapFactory
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import java.io.File
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.TextButton
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.finincecontrol.R
import com.example.finincecontrol.domain.model.CategoryType
import com.example.finincecontrol.util.BikramSambatConverter
import com.example.finincecontrol.util.NumberFormatter
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun resolveCategoryName(nameKey: String, customName: String?): String {
    val context = LocalContext.current
    val resId = context.resources.getIdentifier(nameKey, "string", context.packageName)
    if (resId != 0) {
        val localizedStr = stringResource(id = resId)
        if (!customName.isNullOrBlank() &&
            customName != nameKey &&
            customName != "foreign Remittance" &&
            customName != "Household Expense" &&
            !customName.startsWith("cat_")
        ) {
            return customName
        }
        return localizedStr
    }
    return customName.takeIf { !it.isNullOrBlank() } ?: nameKey
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onNavigateToAddTransaction: () -> Unit = {},
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val config = LocalConfiguration.current
    val locale = config.locales.get(0) ?: Locale.getDefault()
    val snackbarHostState = remember { SnackbarHostState() }
    var selectedFilterType by remember { mutableStateOf<CategoryType?>(null) }
    var previewPhotoPath by remember { mutableStateOf<String?>(null) }

    if (previewPhotoPath != null) {
        val file = File(previewPhotoPath!!)
        val bitmap = if (file.exists()) BitmapFactory.decodeFile(file.absolutePath) else null

        AlertDialog(
            onDismissRequest = { previewPhotoPath = null },
            title = { Text(stringResource(id = R.string.photo_preview_title)) },
            text = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(350.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (bitmap != null) {
                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = "Full Receipt Photo",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text(stringResource(id = R.string.photo_not_found))
                    }
                }
            },
            confirmButton = {
                Button(onClick = { previewPhotoPath = null }) {
                    Text(stringResource(id = R.string.close))
                }
            }
        )
    }

    if (selectedFilterType != null) {
        val filteredTransactions = uiState.allTransactions.filter { it.type == selectedFilterType }
        val titleText = when (selectedFilterType) {
            CategoryType.INCOME -> stringResource(id = R.string.filter_total_income_format, filteredTransactions.size)
            CategoryType.EXPENSE -> stringResource(id = R.string.filter_total_expense_format, filteredTransactions.size)
            CategoryType.LOAN -> stringResource(id = R.string.filter_total_loan_format, filteredTransactions.size)
            else -> stringResource(id = R.string.transaction_list_title)
        }

        ModalBottomSheet(
            onDismissRequest = { selectedFilterType = null }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Text(
                    text = titleText,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.height(16.dp))

                if (filteredTransactions.isEmpty()) {
                    Text(
                        text = stringResource(id = R.string.no_transactions_found),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.padding(vertical = 24.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 450.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(filteredTransactions) { tx ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFF9F6EE))
                            ) {
                                Box(modifier = Modifier.padding(8.dp)) {
                                    TransactionItemRow(
                                        tx = tx,
                                        locale = locale,
                                        onDelete = { viewModel.deleteTransaction(tx.id) },
                                        onPhotoClick = { path -> previewPhotoPath = path }
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            GreetingCard(
                householdName = uiState.householdName,
                selectedYear = uiState.selectedYear,
                selectedSeason = uiState.selectedSeason,
                locale = locale,
                onYearSelected = { year -> viewModel.updateYear(year) },
                onSeasonSelected = { season -> viewModel.updateSeason(season) }
            )

            Spacer(modifier = Modifier.height(16.dp))

            SummaryCardsGrid(
                uiState = uiState,
                locale = locale,
                onIncomeClick = { selectedFilterType = CategoryType.INCOME },
                onExpenseClick = { selectedFilterType = CategoryType.EXPENSE },
                onLoanClick = { selectedFilterType = CategoryType.LOAN }
            )

            Spacer(modifier = Modifier.height(16.dp))

            ExpenseBreakdownCard(
                breakdownList = uiState.expenseBreakdown,
                totalExpense = uiState.totalExpense,
                locale = locale
            )

            Spacer(modifier = Modifier.height(16.dp))

            RecentTransactionsCard(
                transactions = uiState.recentTransactions,
                locale = locale,
                onEditClick = { onNavigateToAddTransaction() },
                onDeleteClick = { txId -> viewModel.deleteTransaction(txId) },
                onPhotoClick = { path -> previewPhotoPath = path }
            )

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun GreetingCard(
    householdName: String,
    selectedYear: String,
    selectedSeason: String,
    locale: Locale,
    onYearSelected: (String) -> Unit = {},
    onSeasonSelected: (String) -> Unit = {}
) {
    var yearDropdownExpanded by remember { mutableStateOf(false) }
    var seasonDropdownExpanded by remember { mutableStateOf(false) }

    val yearsList = listOf(
        "2081", "2082", "2083", "2084", "2085", "2086", "2087", "2088", "2089", "2090"
    )

    val seasonsList = listOf(
        "धान सिजन",
        "मक्का सिजन",
        "जूट सिजन",
        "गेहूँ सिजन",
        "तोरी सिजन",
        "तरकारी सिजन",
        "उखु सिजन",
        "अन्य सिजन"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f, fill = false)
            ) {
                Text(
                    text = stringResource(id = R.string.greeting_hi, householdName),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))

                // Clickable Year Selector on Dashboard
                Box {
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { yearDropdownExpanded = true },
                        color = Color.Transparent
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CalendarMonth,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(id = R.string.bs_year_format, selectedYear),
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = yearDropdownExpanded,
                        onDismissRequest = { yearDropdownExpanded = false }
                    ) {
                        yearsList.forEach { year ->
                            DropdownMenuItem(
                                text = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = stringResource(id = R.string.bs_year_format, year),
                                            fontWeight = if (year == selectedYear) FontWeight.Bold else FontWeight.Normal,
                                            color = if (year == selectedYear) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                        )
                                        if (year == selectedYear) {
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                },
                                onClick = {
                                    onYearSelected(year)
                                    yearDropdownExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Clickable Season Selector on Dashboard
            Box {
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { seasonDropdownExpanded = true },
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f),
                    contentColor = MaterialTheme.colorScheme.primary
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Agriculture,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = selectedSeason,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                DropdownMenu(
                    expanded = seasonDropdownExpanded,
                    onDismissRequest = { seasonDropdownExpanded = false }
                ) {
                    seasonsList.forEach { season ->
                        DropdownMenuItem(
                            text = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = season,
                                        fontWeight = if (season == selectedSeason) FontWeight.Bold else FontWeight.Normal,
                                        color = if (season == selectedSeason) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                    )
                                    if (season == selectedSeason) {
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            },
                            onClick = {
                                onSeasonSelected(season)
                                seasonDropdownExpanded = false
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SummaryCardsGrid(
    uiState: DashboardUiState,
    locale: Locale,
    onIncomeClick: () -> Unit,
    onExpenseClick: () -> Unit,
    onLoanClick: () -> Unit
) {
    Column {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(id = R.string.card_balance),
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFE8F5E9),
                        contentColor = Color(0xFF2E7D32)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Security,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(id = R.string.safe_badge),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = NumberFormatter.formatAmount(uiState.totalBalance, locale),
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 32.sp,
                        color = if (uiState.totalBalance >= 0) Color(0xFF0D631B) else Color(0xFFAB1118)
                    ),
                    maxLines = 1,
                    softWrap = false
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Card(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onIncomeClick() },
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.ArrowUpward,
                            contentDescription = null,
                            tint = Color(0xFF2E7D32),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = stringResource(id = R.string.card_income),
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                            color = Color(0xFF2E7D32),
                            maxLines = 1
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = NumberFormatter.formatAmount(uiState.totalIncome, locale),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Color(0xFF0D631B)
                        ),
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            Card(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onExpenseClick() },
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE))
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.ArrowDownward,
                            contentDescription = null,
                            tint = Color(0xFFAB1118),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = stringResource(id = R.string.card_expense),
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                            color = Color(0xFFAB1118),
                            maxLines = 1
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = NumberFormatter.formatAmount(uiState.totalExpense, locale),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Color(0xFFAB1118)
                        ),
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            Card(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onLoanClick() },
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0))
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Handshake,
                            contentDescription = null,
                            tint = Color(0xFFE65100),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = stringResource(id = R.string.card_loan),
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                            color = Color(0xFFE65100),
                            maxLines = 1
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = NumberFormatter.formatAmount(uiState.totalLoan, locale),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Color(0xFFE65100)
                        ),
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

@Composable
fun ExpenseBreakdownCard(
    breakdownList: List<CategoryExpenseItem>,
    totalExpense: Double,
    locale: Locale
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f, fill = false),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.PieChart,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(id = R.string.expense_breakdown_title),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = NumberFormatter.formatAmount(totalExpense, locale),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFAB1118)
                    ),
                    maxLines = 1,
                    softWrap = false
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (breakdownList.isEmpty()) {
                Text(
                    text = stringResource(id = R.string.no_entries_season),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            } else {
                breakdownList.forEach { item ->
                    val catName = resolveCategoryName(item.nameKey, item.customName)
                    Column(modifier = Modifier.padding(vertical = 6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(item.color)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = catName,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                                )
                            }
                            Text(
                                text = "${NumberFormatter.formatAmount(item.amount, locale)} (${String.format(Locale.US, "%.1f", item.percentage)}%)",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                        ) {
                            drawRoundRect(
                                color = Color(0xFFEEEEEE),
                                size = size,
                                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                            )
                            val progressWidth = size.width * (item.percentage / 100f)
                            if (progressWidth > 0) {
                                drawRoundRect(
                                    color = item.color,
                                    size = Size(progressWidth, size.height),
                                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RecentTransactionsCard(
    transactions: List<RecentTransactionItem>,
    locale: Locale,
    onEditClick: (RecentTransactionItem) -> Unit,
    onDeleteClick: (Long) -> Unit,
    onPhotoClick: (String) -> Unit
) {
    var deleteCandidateId by remember { mutableStateOf<Long?>(null) }
    var showAll by remember { mutableStateOf(false) }
    val displayedTransactions = if (showAll) transactions else transactions.take(10)

    if (deleteCandidateId != null) {
        AlertDialog(
            onDismissRequest = { deleteCandidateId = null },
            title = { Text(stringResource(id = R.string.delete_entry_title)) },
            text = { Text(stringResource(id = R.string.delete_entry_confirm)) },
            confirmButton = {
                Button(
                    onClick = {
                        deleteCandidateId?.let { onDeleteClick(it) }
                        deleteCandidateId = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(stringResource(id = R.string.delete_action), color = Color.White)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { deleteCandidateId = null }) {
                    Text(stringResource(id = R.string.btn_cancel))
                }
            }
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(id = R.string.recent_entries_title),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = stringResource(id = R.string.entries_count_format, transactions.size),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.outline
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (transactions.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Agriculture,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(id = R.string.no_entries_season),
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }
            } else {
                displayedTransactions.forEach { tx ->
                    TransactionItemRow(
                        tx = tx,
                        locale = locale,
                        onEdit = { onEditClick(tx) },
                        onDelete = { deleteCandidateId = tx.id },
                        onPhotoClick = onPhotoClick
                    )
                }

                if (transactions.size > 5) {
                    Spacer(modifier = Modifier.height(8.dp))
                    TextButton(
                        onClick = { showAll = !showAll },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (showAll) stringResource(id = R.string.show_less) else stringResource(id = R.string.see_all_format, transactions.size),
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TransactionItemRow(
    tx: RecentTransactionItem,
    locale: Locale,
    onEdit: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null,
    onPhotoClick: ((String) -> Unit)? = null
) {
    val catName = resolveCategoryName(tx.categoryNameKey, tx.customName)
    val isIncome = tx.type == CategoryType.INCOME
    val isLoan = tx.type == CategoryType.LOAN
    val amountColor = when {
        isIncome -> Color(0xFF0D631B)
        isLoan -> Color(0xFFE65100)
        else -> Color(0xFFAB1118)
    }
    val prefix = when {
        isIncome -> "+"
        isLoan -> "•"
        else -> "−"
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            val photoFile = if (!tx.receiptPhotoPath.isNullOrBlank()) File(tx.receiptPhotoPath) else null
            if (photoFile != null && photoFile.exists()) {
                val bitmap = remember(photoFile.absolutePath) {
                    BitmapFactory.decodeFile(photoFile.absolutePath)
                }
                if (bitmap != null) {
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = "Receipt Photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                onPhotoClick?.invoke(tx.receiptPhotoPath!!)
                            }
                    )
                } else {
                    FallbackIconBox(amountColor)
                }
            } else {
                FallbackIconBox(amountColor)
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = catName,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
                )
                val dateStr = BikramSambatConverter.getBsDateString(tx.date, locale)
                val noteText = if (!tx.note.isNullOrBlank()) "${tx.note} • $dateStr" else dateStr
                Text(
                    text = noteText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "$prefix ${NumberFormatter.formatAmount(tx.amount, locale)}",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = amountColor
                ),
                maxLines = 1,
                softWrap = false
            )

            if (onEdit != null) {
                Spacer(modifier = Modifier.width(2.dp))
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit",
                        tint = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            if (onDelete != null) {
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = Color(0xFFAB1118),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun FallbackIconBox(amountColor: Color) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(amountColor.copy(alpha = 0.15f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.ShoppingBag,
            contentDescription = null,
            tint = amountColor,
            modifier = Modifier.size(20.dp)
        )
    }
}
