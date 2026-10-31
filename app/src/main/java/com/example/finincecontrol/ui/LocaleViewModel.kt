package com.example.finincecontrol.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.finincecontrol.util.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LocaleViewModel @Inject constructor(
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    val selectedLanguage: StateFlow<String> = preferencesRepository.selectedLanguage
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = "en"
        )

    val householdName: StateFlow<String> = preferencesRepository.householdName
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = "रामबहादुर थारू"
        )

    fun setLanguage(languageTag: String) {
        viewModelScope.launch {
            preferencesRepository.saveLanguage(languageTag)
        }
    }

    fun setHouseholdName(name: String) {
        viewModelScope.launch {
            preferencesRepository.saveHouseholdName(name)
        }
    }
}
