package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.SafeRouteViewModel
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val viewModel: SafeRouteViewModel = viewModel()
                val currentScreen by viewModel.currentScreen.collectAsState()

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Crossfade(
                        targetState = currentScreen,
                        animationSpec = tween(durationMillis = 350),
                        modifier = Modifier.padding(innerPadding),
                        label = "screen_routing"
                    ) { screen ->
                        when (screen) {
                            "splash" -> SplashScreen(viewModel)
                            "login" -> LoginScreen(viewModel)
                            "home" -> HomeScreen(viewModel)
                            "live_map" -> LiveMapScreen(viewModel)
                            "sos" -> SosScreen(viewModel)
                            "safe_places" -> SafePlacesScreen(viewModel)
                            "settings" -> SettingsScreen(viewModel)
                        }
                    }
                }
            }
        }
    }
}
