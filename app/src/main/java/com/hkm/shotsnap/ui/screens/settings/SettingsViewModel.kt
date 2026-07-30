package com.hkm.shotsnap.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.hkm.shotsnap.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class SettingsUiState(
    val defaultSubject: String = "",
    val gridOverlayEnabled: Boolean = false,
    val autoEnhanceEnabled: Boolean = true,
    val isLoading: Boolean = true
)

class SettingsViewModel(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                settingsRepository.getDefaultSubject(),
                settingsRepository.getGridOverlayEnabled(),
                settingsRepository.getAutoEnhanceEnabled()
            ) { defaultSubject, gridEnabled, autoEnhance ->
                SettingsUiState(
                    defaultSubject = defaultSubject,
                    gridOverlayEnabled = gridEnabled,
                    autoEnhanceEnabled = autoEnhance,
                    isLoading = false
                )
            }.collect { state ->
                _uiState.value = state
            }
        }
    }

    fun setDefaultSubject(subject: String) {
        viewModelScope.launch {
            settingsRepository.setDefaultSubject(subject)
        }
    }

    fun setGridOverlayEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setGridOverlayEnabled(enabled)
        }
    }

    fun setAutoEnhanceEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setAutoEnhanceEnabled(enabled)
        }
    }

    class Factory(
        private val settingsRepository: SettingsRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SettingsViewModel(settingsRepository) as T
        }
    }
}