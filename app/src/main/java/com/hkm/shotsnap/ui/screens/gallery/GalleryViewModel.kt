package com.hkm.shotsnap.ui.screens.gallery

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.hkm.shotsnap.domain.model.Capture
import com.hkm.shotsnap.domain.repository.CaptureRepository
import com.hkm.shotsnap.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class GalleryUiState(
    val captures: List<Capture> = emptyList(),
    val subjects: List<String> = emptyList(),
    val selectedSubject: String? = null,
    val searchQuery: String = "",
    val isLoading: Boolean = true,
    val isSelectionMode: Boolean = false,
    val selectedIds: Set<Long> = emptySet()
)

class GalleryViewModel(
    private val captureRepository: CaptureRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(GalleryUiState())
    val uiState: StateFlow<GalleryUiState> = _uiState.asStateFlow()

    private val _selectedSubject = MutableStateFlow<String?>(null)
    private val _searchQuery = MutableStateFlow("")

    init {
        viewModelScope.launch {
            combine(
                captureRepository.getAllCaptures(),
                captureRepository.getAllSubjects(),
                _selectedSubject,
                _searchQuery
            ) { captures, subjects, selectedSubject, searchQuery ->
                val filteredCaptures = when {
                    searchQuery.isNotBlank() -> captures.filter {
                        it.subject.contains(searchQuery, ignoreCase = true) ||
                        it.extractedText?.contains(searchQuery, ignoreCase = true) == true
                    }
                    selectedSubject != null -> captures.filter { it.subject == selectedSubject }
                    else -> captures
                }
                GalleryUiState(
                    captures = filteredCaptures,
                    subjects = subjects,
                    selectedSubject = selectedSubject,
                    searchQuery = searchQuery,
                    isLoading = false,
                    isSelectionMode = _uiState.value.isSelectionMode,
                    selectedIds = _uiState.value.selectedIds
                )
            }.collect { state ->
                _uiState.value = state
            }
        }
    }

    fun onSubjectSelected(subject: String?) {
        _selectedSubject.value = subject
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun toggleSelectionMode() {
        _uiState.update { it.copy(isSelectionMode = !it.isSelectionMode, selectedIds = emptySet()) }
    }

    fun toggleSelection(captureId: Long) {
        _uiState.update { state ->
            val newSelectedIds = if (captureId in state.selectedIds) {
                state.selectedIds - captureId
            } else {
                state.selectedIds + captureId
            }
            state.copy(selectedIds = newSelectedIds)
        }
    }

    fun deleteSelected() {
        viewModelScope.launch {
            val idsToDelete = _uiState.value.selectedIds.toList()
            captureRepository.deleteCapturesByIds(idsToDelete)
            _uiState.update { it.copy(isSelectionMode = false, selectedIds = emptySet()) }
        }
    }

    class Factory(
        private val captureRepository: CaptureRepository,
        private val settingsRepository: SettingsRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return GalleryViewModel(captureRepository, settingsRepository) as T
        }
    }
}