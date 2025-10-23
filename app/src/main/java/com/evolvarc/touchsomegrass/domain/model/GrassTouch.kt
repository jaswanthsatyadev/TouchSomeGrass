package com.evolvarc.touchsomegrass.domain.model

/**
 * Domain model for grass touch verification
 */
data class GrassTouch(
    val id: Long = 0,
    val timestamp: Long,
    val date: String,
    val photoPath: String? = null,
    val mlConfidence: Float,
    val detectedLabels: List<String>,
    val grantedExtensionMinutes: Int = 60,
    val formattedTime: String = "",
    val formattedDate: String = ""
)

/**
 * Result of photo verification
 */
sealed class VerificationResult {
    data class Success(
        val grassTouch: GrassTouch,
        val message: String
    ) : VerificationResult()
    
    data class Failure(
        val reason: String,
        val message: String
    ) : VerificationResult()
}

/**
 * Photo verification status
 */
enum class VerificationStatus {
    IDLE,
    CAPTURING,
    ANALYZING,
    SUCCESS,
    FAILURE
}
