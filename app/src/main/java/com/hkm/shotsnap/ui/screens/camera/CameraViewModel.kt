package com.hkm.shotsnap.ui.screens.camera

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.util.Log
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.hkm.shotsnap.domain.model.Capture
import com.hkm.shotsnap.domain.repository.CaptureRepository
import com.hkm.shotsnap.domain.repository.SettingsRepository
import com.hkm.shotsnap.util.ImageProcessor
import com.hkm.shotsnap.util.OcrProcessor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.concurrent.Executor

data class CameraUiState(
    val isFlashEnabled: Boolean = false,
    val isGridEnabled: Boolean = false,
    val isAutoEnhanceEnabled: Boolean = true,
    val defaultSubject: String = "",
    val isCapturing: Boolean = false,
    val showSubjectDialog: Boolean = false,
    val pendingImagePath: String? = null,
    val errorMessage: String? = null
)

class CameraViewModel(
    private val captureRepository: CaptureRepository,
    private val settingsRepository: SettingsRepository,
    private val filesDir: File
) : ViewModel() {

    private val _uiState = MutableStateFlow(CameraUiState())
    val uiState: StateFlow<CameraUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                settingsRepository.getGridOverlayEnabled(),
                settingsRepository.getAutoEnhanceEnabled(),
                settingsRepository.getDefaultSubject()
            ) { gridEnabled, autoEnhance, defaultSubject ->
                _uiState.update {
                    it.copy(
                        isGridEnabled = gridEnabled,
                        isAutoEnhanceEnabled = autoEnhance,
                        defaultSubject = defaultSubject
                    )
                }
            }.collect()
        }
    }

    fun toggleFlash() {
        _uiState.update { it.copy(isFlashEnabled = !it.isFlashEnabled) }
    }

    fun toggleGrid() {
        viewModelScope.launch {
            val newValue = !_uiState.value.isGridEnabled
            settingsRepository.setGridOverlayEnabled(newValue)
        }
    }

    fun onImageCaptured(imagePath: String) {
        _uiState.update {
            it.copy(
                pendingImagePath = imagePath,
                showSubjectDialog = true
            )
        }
    }

    fun onSubjectSelected(subject: String) {
        viewModelScope.launch {
            val imagePath = _uiState.value.pendingImagePath ?: return@launch
            _uiState.update { it.copy(isCapturing = true, showSubjectDialog = false) }

            try {
                // Process image
                var bitmap = BitmapFactory.decodeFile(imagePath)
                bitmap = ImageProcessor.rotateImageIfRequired(bitmap, imagePath)

                if (_uiState.value.isAutoEnhanceEnabled) {
                    bitmap = ImageProcessor.enhanceImage(bitmap)
                }

                // Save processed image
                val imageFile = File(imagePath)
                ImageProcessor.saveBitmap(bitmap, imageFile)

                // Perform OCR
                val extractedText = withContext(Dispatchers.Default) {
                    try {
                        OcrProcessor.recognizeText(bitmap)
                    } catch (e: Exception) {
                        Log.e("CameraViewModel", "OCR failed", e)
                        null
                    }
                }

                // Save capture
                val capture = Capture(
                    imagePath = imagePath,
                    subject = subject,
                    extractedText = extractedText,
                    capturedAt = System.currentTimeMillis(),
                    enhanced = _uiState.value.isAutoEnhanceEnabled
                )
                val captureId = captureRepository.saveCapture(capture)

                _uiState.update {
                    it.copy(
                        isCapturing = false,
                        pendingImagePath = null,
                    )
                }

                // Emit capture ID through a one-time event
                _captureCompleted.emit(captureId)
            } catch (e: Exception) {
                Log.e("CameraViewModel", "Failed to save capture", e)
                _uiState.update {
                    it.copy(
                        isCapturing = false,
                        errorMessage = e.message,
                        pendingImagePath = null
                    )
                }
            }
        }
    }

    fun dismissSubjectDialog() {
        _uiState.update {
            it.copy(
                showSubjectDialog = false,
                pendingImagePath = null
            )
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    private val _captureCompleted = MutableSharedFlow<Long>()
    val captureCompleted: SharedFlow<Long> = _captureCompleted.asSharedFlow()

    fun captureImage(
        imageCapture: ImageCapture,
        executor: Executor,
        context: Context
    ) {
        val fileName = ImageProcessor.generateImageFileName()
        val photoFile = File(filesDir, fileName)

        val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()

        _uiState.update { it.copy(isCapturing = true) }

        imageCapture.takePicture(
            outputOptions,
            executor,
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                    viewModelScope.launch {
                        _uiState.update { it.copy(isCapturing = false) }
                        onImageCaptured(photoFile.absolutePath)
                    }
                }

                override fun onError(exception: ImageCaptureException) {
                    viewModelScope.launch {
                        _uiState.update {
                            it.copy(
                                isCapturing = false,
                                errorMessage = exception.message
                            )
                        }
                    }
                }
            }
        )
    }

    class Factory(
        private val captureRepository: CaptureRepository,
        private val settingsRepository: SettingsRepository,
        private val filesDir: File
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CameraViewModel(captureRepository, settingsRepository, filesDir) as T
        }
    }
}