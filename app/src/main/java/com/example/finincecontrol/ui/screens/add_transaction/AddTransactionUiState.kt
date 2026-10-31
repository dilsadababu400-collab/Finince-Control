package com.example.finincecontrol.ui.screens.add_transaction

import android.net.Uri
import com.example.finincecontrol.data.local.entity.CategoryEntity
import com.example.finincecontrol.domain.model.CategoryType

data class AddTransactionUiState(
    val amountText: String = "",
    val selectedType: CategoryType = CategoryType.EXPENSE,
    val categories: List<CategoryEntity> = emptyList(),
    val selectedCategory: CategoryEntity? = null,
    val subCategories: List<CategoryEntity> = emptyList(),
    val selectedSubCategory: CategoryEntity? = null,
    val lenderName: String = "",
    val selectedDate: Long = System.currentTimeMillis(),
    val note: String = "",
    val receiptPhotoPath: String? = null,
    val photoUri: Uri? = null,
    val photoFileName: String? = null,
    val photoFileSize: String? = null,
    val selectedYear: String = "2083",
    val selectedSeason: String = "धान सिजन",
    val showDatePicker: Boolean = false,
    val isSaved: Boolean = false,
    val errorMessage: String? = null
)
