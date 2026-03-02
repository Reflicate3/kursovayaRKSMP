package com.example.kursovaya_tours

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.kursovaya_tours.navigation.AppDestination
import com.example.kursovaya_tours.navigation.AppNavHost
import com.example.kursovaya_tours.ui.components.LoadingContent
import com.example.kursovaya_tours.ui.theme.Kursovaya_toursTheme
import com.example.kursovaya_tours.ui.viewmodel.RootViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val appContainer = (application as ToursApplication).container
            val rootViewModel: RootViewModel = viewModel(factory = RootViewModel.factory(appContainer))
            val rootUiState by rootViewModel.uiState.collectAsStateWithLifecycle()

            Kursovaya_toursTheme(darkTheme = rootUiState.darkThemeEnabled) {
                AppContent(
                    token = rootUiState.token,
                    isLoading = rootUiState.isLoading,
                    appContainer = appContainer
                )
            }
        }
    }
}

@Composable
private fun AppContent(
    token: String?,
    isLoading: Boolean,
    appContainer: com.example.kursovaya_tours.di.AppContainer
) {
    var startDestination by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(isLoading) {
        if (!isLoading && startDestination == null) {
            startDestination = if (token != null) {
                AppDestination.Catalog.route
            } else {
                AppDestination.Login.route
            }
        }
    }

    if (isLoading || startDestination == null) {
        LoadingContent()
    } else {
        AppNavHost(
            appContainer = appContainer,
            startDestination = checkNotNull(startDestination)
        )
    }
}
