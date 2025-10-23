package com.evolvarc.touchsomegrass.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.evolvarc.touchsomegrass.ui.navigation.Screen
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Handles notification action buttons
 */
@AndroidEntryPoint
class NotificationReceiver : BroadcastReceiver() {
    
    @Inject
    lateinit var barrageManager: NotificationBarrageManager
    
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    
    override fun onReceive(context: Context, intent: Intent) {
        val packageName = intent.getStringExtra(NotificationBarrageManager.EXTRA_PACKAGE_NAME) ?: return
        
        when (intent.action) {
            NotificationBarrageManager.ACTION_TAKE_PHOTO -> {
                // Launch camera screen
                val cameraIntent = Intent(context, com.evolvarc.touchsomegrass.MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    putExtra("navigate_to", Screen.Camera.route)
                    putExtra("package_name", packageName)
                }
                context.startActivity(cameraIntent)
            }
            
            NotificationBarrageManager.ACTION_DISMISS -> {
                scope.launch {
                    barrageManager.handleDismiss(context, packageName)
                }
            }
        }
    }
}
