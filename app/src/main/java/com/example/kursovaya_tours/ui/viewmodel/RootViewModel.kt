package com.example.kursovaya_tours.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.kursovaya_tours.di.AppContainer
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class RootUiState(
    val isLoading: Boolean = true,
    val token: String? = null,
    val darkThemeEnabled: Boolean = false
)

class RootViewModel(appContainer: AppContainer) : ViewModel() {

    val uiState = combine(
        appContainer.preferencesDataStore.tokenFlow,
        appContainer.preferencesDataStore.darkThemeEnabledFlow
    ) { token, darkThemeEnabled ->
        RootUiState(
            isLoading = false,
            token = token,
            darkThemeEnabled = darkThemeEnabled
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = RootUiState()
    )

    companion object {
        fun factory(appContainer: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                RootViewModel(appContainer)
            }
        }
    }
}
