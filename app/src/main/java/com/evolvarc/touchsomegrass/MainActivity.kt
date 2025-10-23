package com.evolvarc.touchsomegrass

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.evolvarc.touchsomegrass.ui.navigation.NavGraph
import com.evolvarc.touchsomegrass.ui.navigation.Screen
import com.evolvarc.touchsomegrass.ui.theme.TouchSomeGrassTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    
    private val viewModel: MainViewModel by viewModels()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TouchSomeGrassTheme {
                val navController = rememberNavController()
                val isOnboardingComplete by viewModel.isOnboardingComplete.collectAsState()
                
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    when (isOnboardingComplete) {
                        null -> {
                            // Loading state
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                        true -> {
                            // Onboarding complete, go to home
                            NavGraph(
                                navController = navController,
                                startDestination = Screen.Home.route
                            )
                        }
                        false -> {
                            // Onboarding not complete, show onboarding
                            NavGraph(
                                navController = navController,
                                startDestination = Screen.Onboarding.route
                            )
                        }
                    }
                }
            }
        }
    }
}
