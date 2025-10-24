package com.evolvarc.touchsomegrass.ml

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.label.ImageLabeling
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions
import com.evolvarc.touchsomegrass.utils.Constants
import kotlinx.coroutines.tasks.await
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.min

/**
 * ML Kit photo verification helper
 */
@Singleton
class PhotoVerificationHelper @Inject constructor() {
    
    data class VerificationResult(
        val isValid: Boolean,
        val confidence: Float,
        val matchedLabels: List<String>,
        val failureReason: String? = null
    )
    
    /**
     * Verify photo contains outdoor/grass scene
     */
    suspend fun verifyPhoto(context: Context, imageUri: Uri): VerificationResult {
        return try {
            // Load bitmap
            val bitmap = loadAndOptimizeBitmap(context, imageUri)
            
            // Check brightness first (fast fail)
            val brightness = calculateBrightness(bitmap)
            if (brightness < Constants.MLKit.MIN_BRIGHTNESS) {
                return VerificationResult(
                    isValid = false,
                    confidence = 0f,
                    matchedLabels = emptyList(),
                    failureReason = "TOO_DARK"
                )
            }
            
            // ML Kit image labeling
            val inputImage = InputImage.fromBitmap(bitmap, 0)
            val labeler = ImageLabeling.getClient(ImageLabelerOptions.DEFAULT_OPTIONS)
            val labels: List<com.google.mlkit.vision.label.ImageLabel> = labeler.process(inputImage).await()
            
            // Check for outdoor labels (case-insensitive)
            val matchedLabels: List<String> = labels
                .filter { label ->
                    Constants.MLKit.OUTDOOR_LABELS.any { outdoorLabel ->
                        outdoorLabel.equals(label.text, ignoreCase = true)
                    } && label.confidence >= Constants.MLKit.CONFIDENCE_THRESHOLD
                }
                .map { it.text }
            
            if (matchedLabels.isEmpty()) {
                return VerificationResult(
                    isValid = false,
                    confidence = labels.maxOfOrNull { it.confidence } ?: 0f,
                    matchedLabels = labels.map { it.text },
                    failureReason = "NO_OUTDOOR_SCENE"
                )
            }
            
            // Success!
            val maxConfidence = labels
                .filter { label -> 
                    matchedLabels.any { it.equals(label.text, ignoreCase = true) }
                }
                .maxOf { it.confidence }
            
            VerificationResult(
                isValid = true,
                confidence = maxConfidence,
                matchedLabels = matchedLabels,
                failureReason = null
            )
            
        } catch (e: Exception) {
            VerificationResult(
                isValid = false,
                confidence = 0f,
                matchedLabels = emptyList(),
                failureReason = "ERROR: ${e.message}"
            )
        }
    }
    
    /**
     * Save verified photo to internal storage with optimization
     */
    suspend fun saveVerifiedPhoto(context: Context, imageUri: Uri, timestamp: Long): String {
        val bitmap = loadAndOptimizeBitmap(context, imageUri)
        
        // Create photos directory
        val photosDir = File(context.filesDir, "grass_photos")
        if (!photosDir.exists()) {
            photosDir.mkdirs()
        }
        
        // Save optimized photo
        val photoFile = File(photosDir, "grass_$timestamp.jpg")
        FileOutputStream(photoFile).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out)
        }
        
        return photoFile.absolutePath
    }
    
    /**
     * Calculate average brightness of bitmap
     */
    private fun calculateBrightness(bitmap: Bitmap): Int {
        val pixels = IntArray(bitmap.width * bitmap.height)
        bitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
        
        var totalBrightness = 0L
        for (pixel in pixels) {
            val r = (pixel shr 16) and 0xFF
            val g = (pixel shr 8) and 0xFF
            val b = pixel and 0xFF
            // Calculate perceived brightness (weighted RGB)
            totalBrightness += (0.299 * r + 0.587 * g + 0.114 * b).toLong()
        }
        
        return (totalBrightness / pixels.size).toInt()
    }
    
    /**
     * Load and optimize bitmap to reduce memory usage
     */
    private fun loadAndOptimizeBitmap(context: Context, uri: Uri): Bitmap {
        val input = context.contentResolver.openInputStream(uri)
            ?: throw IllegalStateException("Cannot open image")
        
        // Decode with inJustDecodeBounds first to get dimensions
        val options = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }
        BitmapFactory.decodeStream(input, null, options)
        input.close()
        
        // Calculate sample size (max 1024px on longest side)
        val maxDimension = 1024
        val scale = min(
            options.outWidth / maxDimension,
            options.outHeight / maxDimension
        ).coerceAtLeast(1)
        
        // Decode with sample size
        val finalOptions = BitmapFactory.Options().apply {
            inSampleSize = scale
        }
        
        val finalInput = context.contentResolver.openInputStream(uri)
            ?: throw IllegalStateException("Cannot open image")
        
        val bitmap = BitmapFactory.decodeStream(finalInput, null, finalOptions)
            ?: throw IllegalStateException("Cannot decode image")
        
        finalInput.close()
        
        return bitmap
    }
    
    /**
     * Delete old photos (keep last 30 days)
     */
    fun cleanupOldPhotos(context: Context, retentionDays: Int = 30) {
        val photosDir = File(context.filesDir, "grass_photos")
        if (!photosDir.exists()) return
        
        val cutoffTime = System.currentTimeMillis() - (retentionDays * Constants.Time.DAY_IN_MILLIS)
        
        photosDir.listFiles()?.forEach { file ->
            if (file.lastModified() < cutoffTime) {
                file.delete()
            }
        }
    }
}
