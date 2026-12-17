package com.example.mipt_6praktikosdarbas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mipt_6praktikosdarbas.di.AppContainer
import com.example.mipt_6praktikosdarbas.ui.auth.AuthScreen
import com.example.mipt_6praktikosdarbas.ui.auth.AuthViewModel
import com.example.mipt_6praktikosdarbas.ui.map.MapScreen
import com.example.mipt_6praktikosdarbas.ui.map.MapViewModel
import com.example.mipt_6praktikosdarbas.ui.theme.MIPT_6PraktikosdarbasTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MIPT_6PraktikosdarbasTheme {
                val authViewModel: AuthViewModel = viewModel(
                    factory = AuthViewModel.Factory(AppContainer.authRepository)
                )
                val mapViewModel: MapViewModel = viewModel(
                    factory = MapViewModel.Factory(AppContainer.weatherRepository)
                )

                val currentUser by authViewModel.currentUser.collectAsState()
                val authUiState by authViewModel.uiState.collectAsState()
                val mapUiState by mapViewModel.uiState.collectAsState()

                LaunchedEffect(currentUser?.uid) {
                    if (currentUser != null) {
                        mapViewModel.loadPlacesIfNeeded()
                    } else {
                        mapViewModel.clearData()
                    }
                }

                if (currentUser == null) {
                    AuthScreen(
                        uiState = authUiState,
                        onEmailChange = authViewModel::onEmailChange,
                        onPasswordChange = authViewModel::onPasswordChange,
                        onToggleMode = authViewModel::toggleMode,
                        onSubmit = authViewModel::submit
                    )
                } else {
                    MapScreen(
                        userEmail = currentUser?.email,
                        uiState = mapUiState,
                        onSearchQueryChange = mapViewModel::onSearchQueryChange,
                        onDivisionSelected = mapViewModel::onDivisionSelected,
                        onPlaceCodeSelected = mapViewModel::onPlaceCodeSelected,
                        onRetryPlaces = mapViewModel::loadPlaces,
                        onRetryForecast = mapViewModel::retryForecast,
                        onDismissForecast = mapViewModel::dismissForecast,
                        onSignOut = authViewModel::signOut
                    )
                }
            }
        }
    }
}
