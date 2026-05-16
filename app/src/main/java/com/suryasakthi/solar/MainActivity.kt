package com.suryasakthi.solar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import com.suryasakthi.solar.presentation.auth.AuthState
import com.suryasakthi.solar.presentation.auth.AuthViewModel
import com.suryasakthi.solar.presentation.auth.LoginScreen
import com.suryasakthi.solar.presentation.auth.SplashScreen
import com.suryasakthi.solar.presentation.main.MainContent
import com.suryasakthi.solar.presentation.theme.SolarTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SolarTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    var showSplash by remember { mutableStateOf(true) }

                    if (showSplash) {
                        SplashScreen(onFinished = { showSplash = false })
                    } else {
                        val authViewModel: AuthViewModel = hiltViewModel()
                        val authState by authViewModel.authState.collectAsState()

                        when (authState) {
                            is AuthState.Authenticated -> {
                                MainContent()
                            }
                            else -> {
                                LoginScreen(
                                    onAuthenticated = { /* AuthState updates via listener */ }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
