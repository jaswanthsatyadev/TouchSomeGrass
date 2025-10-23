package com.evolvarc.touchsomegrass.ui.screens.camera

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.evolvarc.touchsomegrass.data.local.entity.GrassTouchEntity
import com.evolvarc.touchsomegrass.data.repository.GrassTouchRepository
import com.evolvarc.touchsomegrass.data.repository.SettingsRepository
import com.evolvarc.touchsomegrass.ml.PhotoVerificationHelper
import com.evolvarc.touchsomegrass.service.NotificationBarrageManager
import com.evolvarc.touchsomegrass.utils.Constants
import com.evolvarc.touchsomegrass.utils.DateTimeUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CameraViewModel @Inject constructor(
    private val photoVerificationHelper: PhotoVerificationHelper,
    private val grassTouchRepository: GrassTouchRepository,
    private val settingsRepository: SettingsRepository,
    private val barrageManager: NotificationBarrageManager
) : ViewModel() {
    
    private val _uiState = MutableStateFlow<CameraUiState>(CameraUiState.Ready)
    val uiState: StateFlow<CameraUiState> = _uiState.asStateFlow()
    
    fun verifyAndSavePhoto(context: android.content.Context, imageUri: android.net.Uri, packageName: String? = null) {
        viewModelScope.launch {
            _uiState.value = CameraUiState.Verifying
            
            try {
                val result = photoVerificationHelper.verifyPhoto(context, imageUri)
                
                if (result.isValid) {
                    // Save photo
                    val timestamp = System.currentTimeMillis()
                    val photoPath = photoVerificationHelper.saveVerifiedPhoto(context, imageUri, timestamp)
                    
                    // Save to database
                    val grassTouch = GrassTouchEntity(
                        timestamp = timestamp,
                        date = DateTimeUtils.getCurrentDate(),
                        photoPath = photoPath,
                        mlConfidence = result.confidence,
                        detectedLabels = result.matchedLabels.joinToString(","),
                        grantedExtensionMinutes = 60
                    )
                    grassTouchRepository.insertGrassTouch(grassTouch)
                    
                    // Update streak
                    val settings = settingsRepository.getSettingsOnce()
                    if (settings != null) {
                        val today = DateTimeUtils.getCurrentDate()
                        val lastTouch = grassTouchRepository.getLastGrassTouch()
                        
                        val newStreak = if (lastTouch != null && lastTouch.date == DateTimeUtils.getPreviousDate(today)) {
                            settings.currentStreak + 1
                        } else if (lastTouch?.date == today) {
                            settings.currentStreak // Same day, no change
                        } else {
                            1 // Streak broken, restart
                        }
                        
                        settingsRepository.updateStreak(newStreak)
                    }
                    
                    // Grant time extension and stop barrage if active
                    if (packageName != null) {
                        barrageManager.handleGrassTouch(context, packageName)
                    }
                    
                    _uiState.value = CameraUiState.Success(
                        confidence = result.confidence,
                        matchedLabels = result.matchedLabels
                    )
                } else {
                    _uiState.value = CameraUiState.Failure(
                        reason = result.failureReason ?: "NO_OUTDOOR_SCENE",
                        detectedLabels = result.matchedLabels
                    )
                }
            } catch (e: Exception) {
                _uiState.value = CameraUiState.Error(e.message ?: "Unknown error")
            }
        }
    }
    
    fun resetState() {
        _uiState.value = CameraUiState.Ready
    }
}

sealed class CameraUiState {
    object Ready : CameraUiState()
    object Verifying : CameraUiState()
    data class Success(
        val confidence: Float,
        val matchedLabels: List<String>
    ) : CameraUiState()
    data class Failure(
        val reason: String,
        val detectedLabels: List<String>
    ) : CameraUiState()
    data class Error(val message: String) : CameraUiState()
}
