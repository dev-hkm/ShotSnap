package com.hkm.shotsnap.ui.screens.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.hkm.shotsnap.domain.model.Capture
import com.hkm.shotsnap.domain.repository.CaptureRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class DetailUiState(
    val capture: Capture? = null,
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

class DetailViewModel(
    private val captureId: Long,
    private val captureRepository: CaptureRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            captureRepository.getCaptureById(captureId)
                .catch { e ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
                }
                .collect { capture ->
                    _uiState.update {
                        it.copy(capture = capture, isLoading = false)
                    }
                }
        }
    }

    fun updateSubject(newSubject: String) {
        viewModelScope.launch {
            try {
                val capture = _uiState.value.capture ?: return@launch
                captureRepository.updateCapture(capture.copy(subject = newSubject))
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message) }
            }
        }
    }

    fun deleteCapture() {
        viewModelScope.launch {
            try {
                val capture = _uiState.value.capture ?: return@launch
                captureRepository.deleteCapture(capture)
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message) }
            }
        }
    }

    class Factory(
        private val captureId: Long,
        private val captureRepository: CaptureRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return DetailViewModel(captureId, captureRepository) as T
        }
    }
}