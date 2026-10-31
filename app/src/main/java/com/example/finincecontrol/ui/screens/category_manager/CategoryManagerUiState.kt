package com.example.finincecontrol.ui.screens.category_manager

import com.example.finincecontrol.data.local.entity.CategoryEntity
import com.example.finincecontrol.domain.model.CategoryType

data class CategoryWithCountItem(
    val category: CategoryEntity,
    val txCount: Int = 0,
    val children: List<CategoryWithCountItem> = emptyList()
)

data class CategoryManagerUiState(
    val selectedType: CategoryType = CategoryType.EXPENSE,
    val parentCategoriesWithCounts: List<CategoryWithCountItem> = emptyList(),
    val availableParentsForType: List<CategoryEntity> = emptyList(),
    val showAddEditSheet: Boolean = false,
    val editingCategory: CategoryEntity? = null,
    val addEditName: String = "",
    val addEditParentId: Long? = null,
    val addEditIconName: String = "agriculture",
    val showDeleteDialog: Boolean = false,
    val deleteCandidate: CategoryWithCountItem? = null,
    val deleteWarningMessage: String? = null,
    val snackbarMessage: String? = null
)
