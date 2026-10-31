package com.example.finincecontrol.ui.screens.category_manager

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.finincecontrol.data.local.entity.CategoryEntity
import com.example.finincecontrol.data.repository.CategoryRepository
import com.example.finincecontrol.data.repository.TransactionRepository
import com.example.finincecontrol.domain.model.CategoryType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CategoryManagerViewModel @Inject constructor(
    private val categoryRepository: CategoryRepository,
    private val transactionRepository: TransactionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CategoryManagerUiState())
    val uiState: StateFlow<CategoryManagerUiState> = _uiState.asStateFlow()

    private var allCategoriesList: List<CategoryEntity> = emptyList()

    init {
        viewModelScope.launch {
            categoryRepository.getAllCategories().collectLatest { categories ->
                allCategoriesList = categories
                loadCategoriesForType(_uiState.value.selectedType)
            }
        }
    }

    fun selectType(type: CategoryType) {
        _uiState.update {
            it.copy(
                selectedType = type,
                editingCategory = null,
                showAddEditSheet = false
            )
        }
        loadCategoriesForType(type)
    }

    private fun loadCategoriesForType(type: CategoryType) {
        viewModelScope.launch {
            val typeCategories = allCategoriesList.filter { it.type == type }
            val parents = typeCategories.filter { it.parentId == null }
            val availableParents = parents

            val items = parents.map { parent ->
                val parentTxCount = transactionRepository.getTransactionCountForCategory(parent.id)
                val children = typeCategories.filter { it.parentId == parent.id }.map { child ->
                    val childTxCount = transactionRepository.getTransactionCountForCategory(child.id)
                    CategoryWithCountItem(category = child, txCount = childTxCount)
                }
                CategoryWithCountItem(
                    category = parent,
                    txCount = parentTxCount,
                    children = children
                )
            }

            _uiState.update {
                it.copy(
                    parentCategoriesWithCounts = items,
                    availableParentsForType = availableParents
                )
            }
        }
    }

    fun openAddSheet(parentId: Long? = null) {
        _uiState.update {
            it.copy(
                showAddEditSheet = true,
                editingCategory = null,
                addEditName = "",
                addEditParentId = parentId,
                addEditIconName = "agriculture"
            )
        }
    }

    fun openEditSheet(category: CategoryEntity) {
        val displayName = category.customName ?: ""
        _uiState.update {
            it.copy(
                showAddEditSheet = true,
                editingCategory = category,
                addEditName = displayName,
                addEditParentId = category.parentId,
                addEditIconName = category.iconName
            )
        }
    }

    fun closeSheet() {
        _uiState.update { it.copy(showAddEditSheet = false) }
    }

    fun updateName(name: String) {
        _uiState.update { it.copy(addEditName = name) }
    }

    fun updateParentId(parentId: Long?) {
        _uiState.update { it.copy(addEditParentId = parentId) }
    }

    fun updateIconName(iconName: String) {
        _uiState.update { it.copy(addEditIconName = iconName) }
    }

    fun saveCategory() {
        val state = _uiState.value
        val name = state.addEditName.trim()

        if (name.isEmpty() && state.editingCategory?.isDefault != true) {
            _uiState.update { it.copy(snackbarMessage = "कृपया श्रेणीको नाम लेख्नुहोस् (Please enter name)") }
            return
        }

        viewModelScope.launch {
            if (state.editingCategory != null) {
                val updated = state.editingCategory.copy(
                    customName = if (name.isNotEmpty()) name else state.editingCategory.customName,
                    parentId = state.addEditParentId,
                    iconName = state.addEditIconName
                )
                categoryRepository.updateCategory(updated)
            } else {
                val newCat = CategoryEntity(
                    nameKey = "cat_custom_${System.currentTimeMillis()}",
                    type = state.selectedType,
                    parentId = state.addEditParentId,
                    iconName = state.addEditIconName,
                    isDefault = false,
                    customName = name
                )
                categoryRepository.insertCategory(newCat)
            }
            _uiState.update { it.copy(showAddEditSheet = false, snackbarMessage = "सेभ भयो (Saved successfully)") }
            loadCategoriesForType(state.selectedType)
        }
    }

    fun requestDeleteCategory(item: CategoryWithCountItem) {
        if (item.children.isNotEmpty()) {
            _uiState.update { it.copy(snackbarMessage = "पहिले उप-श्रेणी हटाउनुहोस् (Please delete sub-categories first)") }
            return
        }

        if (item.txCount > 0) {
            _uiState.update {
                it.copy(
                    showDeleteDialog = true,
                    deleteCandidate = item,
                    deleteWarningMessage = "यस श्रेणीमा ${item.txCount} वटा कारोबार छन्। हटाउँदा ती कारोबारहरू 'अन्य' श्रेणीमा सर्नेछन्।"
                )
            }
        } else {
            confirmDelete(item.category)
        }
    }

    fun confirmDelete(category: CategoryEntity) {
        viewModelScope.launch {
            categoryRepository.deleteCategory(category)
            _uiState.update { it.copy(showDeleteDialog = false, deleteCandidate = null, snackbarMessage = "हटाइयो (Deleted)") }
            loadCategoriesForType(_uiState.value.selectedType)
        }
    }

    fun dismissDeleteDialog() {
        _uiState.update { it.copy(showDeleteDialog = false, deleteCandidate = null) }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }
}
