package com.evolvarc.touchsomegrass.service

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.util.Log
import android.view.accessibility.AccessibilityEvent

/**
 * Accessibility service to detect doom scrolling and app usage patterns
 * This helps provide more accurate tracking of user behavior
 */
class TouchSomeGrassAccessibilityService : AccessibilityService() {

    companion object {
        private const val TAG = "TouchSomeGrassA11y"
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        Log.d(TAG, "Accessibility Service Connected")
        
        // Configure the service
        val info = AccessibilityServiceInfo().apply {
            // Listen to window state and content changes
            eventTypes = AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED or
                    AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED
            
            // We want to detect app switches and scrolling
            feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC
            
            // Get package names
            flags = AccessibilityServiceInfo.FLAG_INCLUDE_NOT_IMPORTANT_VIEWS or
                    AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS
            
            notificationTimeout = 100
        }
        
        serviceInfo = info
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        event ?: return
        
        when (event.eventType) {
            AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED -> {
                // Detect app switches
                val packageName = event.packageName?.toString()
                if (!packageName.isNullOrEmpty() && packageName != this.packageName) {
                    Log.d(TAG, "App switched to: $packageName")
                    // Here you can track which apps user is switching to
                    // Could be used for doom scrolling detection
                }
            }
            
            AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED -> {
                // Detect scrolling behavior
                // Could be used to detect excessive scrolling patterns
                val packageName = event.packageName?.toString()
                if (!packageName.isNullOrEmpty()) {
                    // Track scrolling activity
                }
            }
        }
    }

    override fun onInterrupt() {
        Log.d(TAG, "Accessibility Service Interrupted")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "Accessibility Service Destroyed")
    }
}
