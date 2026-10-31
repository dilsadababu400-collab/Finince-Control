package com.example.finincecontrol.ui.screens.add_transaction

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.finincecontrol.data.local.entity.CategoryEntity
import com.example.finincecontrol.data.local.entity.TransactionEntity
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
import com.example.finincecontrol.util.UserPreferencesRepository
import java.io.File
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class AddTransactionViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val categoryRepository: CategoryRepository,
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddTransactionUiState())
    val uiState: StateFlow<AddTransactionUiState> = _uiState.asStateFlow()

    private var allCategoriesList: List<CategoryEntity> = emptyList()
    private var tempPhotoFile: File? = null

    init {
        viewModelScope.launch {
            categoryRepository.getAllCategories().collectLatest { categories ->
                allCategoriesList = categories
                updateCategoriesForType(_uiState.value.selectedType)
            }
        }
        viewModelScope.launch {
            userPreferencesRepository.selectedYear.collectLatest { year ->
                _uiState.update { it.copy(selectedYear = year) }
            }
        }
        viewModelScope.launch {
            userPreferencesRepository.selectedSeason.collectLatest { season ->
                _uiState.update { it.copy(selectedSeason = season) }
            }
        }
    }

    fun createReceiptPhotoUri(context: Context): Uri {
        val receiptsDir = File(context.getExternalFilesDir(null), "receipts")
        if (!receiptsDir.exists()) {
            receiptsDir.mkdirs()
        }
        val file = File(receiptsDir, "receipt_${System.currentTimeMillis()}.jpg")
        tempPhotoFile = file
        val authority = "${context.packageName}.fileprovider"
        val uri = FileProvider.getUriForFile(context, authority, file)
        _uiState.update { it.copy(photoUri = uri) }
        return uri
    }

    fun onPhotoCaptured(success: Boolean) {
        if (success && tempPhotoFile != null && tempPhotoFile!!.exists()) {
            val file = tempPhotoFile!!
            val sizeKb = file.length() / 1024
            val sizeDisplay = if (sizeKb > 1024) "${String.format(Locale.US, "%.1f", sizeKb / 1024f)} MB" else "$sizeKb KB"

            _uiState.update {
                it.copy(
                    receiptPhotoPath = file.absolutePath,
                    photoFileName = file.name,
                    photoFileSize = sizeDisplay
                )
            }
        }
    }

    fun deleteReceiptPhoto() {
        tempPhotoFile?.delete()
        tempPhotoFile = null
        _uiState.update {
            it.copy(
                receiptPhotoPath = null,
                photoUri = null,
                photoFileName = null,
                photoFileSize = null
            )
        }
    }

    fun onGalleryPhotoSelected(context: android.content.Context, uri: Uri) {
        viewModelScope.launch {
            try {
                val inputStream = context.contentResolver.openInputStream(uri)
                val receiptsDir = File(context.getExternalFilesDir(null), "receipts")
                if (!receiptsDir.exists()) {
                    receiptsDir.mkdirs()
                }
                val file = File(receiptsDir, "receipt_gallery_${System.currentTimeMillis()}.jpg")
                inputStream?.use { input ->
                    file.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
                tempPhotoFile = file
                onPhotoCaptured(true)
            } catch (_: Exception) {
                _uiState.update { it.copy(errorMessage = "फोटो लोड गर्न सकिएन (Failed to load photo)") }
            }
        }
    }

    fun toggleDatePicker(show: Boolean) {
        _uiState.update { it.copy(showDatePicker = show) }
    }

    fun selectType(type: CategoryType) {
        _uiState.update {
            it.copy(
                selectedType = type,
                selectedCategory = null,
                selectedSubCategory = null,
                subCategories = emptyList()
            )
        }
        updateCategoriesForType(type)
    }

    private fun updateCategoriesForType(type: CategoryType) {
        val filtered = allCategoriesList.filter { it.type == type && it.parentId == null }
        val defaultSel = filtered.firstOrNull()
        val subCats = if (defaultSel != null) {
            allCategoriesList.filter { it.parentId == defaultSel.id }
        } else {
            emptyList()
        }

        _uiState.update {
            it.copy(
                categories = filtered,
                selectedCategory = defaultSel,
                subCategories = subCats,
                selectedSubCategory = null
            )
        }
    }

    fun selectCategory(category: CategoryEntity) {
        val subCats = allCategoriesList.filter { it.parentId == category.id }
        _uiState.update {
            it.copy(
                selectedCategory = category,
                subCategories = subCats,
                selectedSubCategory = null
            )
        }
    }

    fun selectSubCategory(subCategory: CategoryEntity?) {
        _uiState.update { it.copy(selectedSubCategory = subCategory) }
    }

    fun renameCategory(category: CategoryEntity, newName: String) {
        val trimmed = newName.trim()
        if (trimmed.isNotEmpty()) {
            viewModelScope.launch {
                val updated = category.copy(customName = trimmed)
                categoryRepository.updateCategory(updated)
            }
        }
    }

    fun updateAmount(text: String) {
        val cleaned = text.filter { it.isDigit() || it == '.' }
        _uiState.update { it.copy(amountText = cleaned, errorMessage = null) }
    }

    fun addQuickAmount(delta: Double) {
        val current = _uiState.value.amountText.toDoubleOrNull() ?: 0.0
        val newAmount = current + delta
        _uiState.update { it.copy(amountText = newAmount.toLong().toString(), errorMessage = null) }
    }

    fun backspaceAmount() {
        val current = _uiState.value.amountText
        if (current.isNotEmpty()) {
            _uiState.update { it.copy(amountText = current.dropLast(1)) }
        }
    }

    fun handleVoiceInput(spokenText: String) {
        val digits = spokenText.filter { it.isDigit() || it == '.' }
        if (digits.isNotEmpty()) {
            _uiState.update { it.copy(amountText = digits, errorMessage = null) }
        }
        _uiState.update { it.copy(note = spokenText) }
    }

    fun setLenderName(name: String) {
        _uiState.update { it.copy(lenderName = name) }
    }

    fun setDate(timestamp: Long) {
        _uiState.update { it.copy(selectedDate = timestamp) }
    }

    fun setNote(note: String) {
        _uiState.update { it.copy(note = note) }
    }

    fun saveTransaction() {
        val state = _uiState.value
        val amount = state.amountText.toDoubleOrNull() ?: 0.0

        if (amount <= 0.0) {
            _uiState.update { it.copy(errorMessage = "कृपया रकम प्रविष्ट गर्नुहोस् (Please enter amount)") }
            return
        }

        val finalCategoryId = state.selectedSubCategory?.id ?: state.selectedCategory?.id

        if (finalCategoryId == null) {
            _uiState.update { it.copy(errorMessage = "कृपया श्रेणी छान्नुहोस् (Please select category)") }
            return
        }

        viewModelScope.launch {
            val transaction = TransactionEntity(
                type = state.selectedType,
                categoryId = finalCategoryId,
                amount = amount,
                date = state.selectedDate,
                season = state.selectedSeason,
                year = state.selectedYear,
                note = state.note.ifBlank { null },
                lenderName = if (state.selectedType == CategoryType.LOAN) state.lenderName.ifBlank { null } else null,
                receiptPhotoPath = state.receiptPhotoPath
            )
            transactionRepository.insertTransaction(transaction)
            _uiState.update {
                it.copy(
                    amountText = "",
                    note = "",
                    lenderName = "",
                    receiptPhotoPath = null,
                    isSaved = true
                )
            }
        }
    }

    fun onYearSelected(year: String) {
        _uiState.update { it.copy(selectedYear = year) }
        viewModelScope.launch {
            userPreferencesRepository.saveYear(year)
        }
    }

    fun onSeasonSelected(season: String) {
        _uiState.update { it.copy(selectedSeason = season) }
        viewModelScope.launch {
            userPreferencesRepository.saveSeason(season)
        }
    }

    fun resetSavedState() {
        _uiState.update { it.copy(isSaved = false) }
    }
}
