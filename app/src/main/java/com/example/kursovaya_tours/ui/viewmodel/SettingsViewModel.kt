package com.example.kursovaya_tours.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.kursovaya_tours.data.datastore.AppPreferencesDataStore
import com.example.kursovaya_tours.di.AppContainer
import com.example.kursovaya_tours.domain.repository.AuthRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SettingsUiState(
    val darkThemeEnabled: Boolean = false,
    val isLoggingOut: Boolean = false,
    val profileName: String? = null,
    val profileEmail: String? = null,
    val profilePhone: String? = null
)

sealed interface SettingsEvent {
    data object NavigateToLogin : SettingsEvent
}

class SettingsViewModel(
    private val preferencesDataStore: AppPreferencesDataStore,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState = _uiState.asStateFlow()

    private val _events = Channel<SettingsEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        observeSettings()
    }

    fun onDarkThemeChecked(checked: Boolean) {
        viewModelScope.launch {
            preferencesDataStore.setDarkThemeEnabled(checked)
        }
    }

    fun logout() {
        viewModelScope.launch {
            _uiState.update { state -> state.copy(isLoggingOut = true) }

            runCatching {
                authRepository.logout()
            }

            preferencesDataStore.clearAuthSession()
            _uiState.update { state -> state.copy(isLoggingOut = false) }
            _events.send(SettingsEvent.NavigateToLogin)
        }
    }

    private fun observeSettings() {
        viewModelScope.launch {
            combine(
                preferencesDataStore.darkThemeEnabledFlow,
                preferencesDataStore.currentUserNameFlow,
                preferencesDataStore.currentUserEmailFlow,
                preferencesDataStore.currentUserPhoneFlow
            ) { enabled, name, email, phone ->
                SettingsSnapshot(
                    darkThemeEnabled = enabled,
                    name = name,
                    email = email,
                    phone = phone
                )
            }.collect { snapshot ->
                _uiState.update { state ->
                    state.copy(
                        darkThemeEnabled = snapshot.darkThemeEnabled,
                        profileName = snapshot.name,
                        profileEmail = snapshot.email,
                        profilePhone = snapshot.phone
                    )
                }
            }
        }
    }

    private data class SettingsSnapshot(
        val darkThemeEnabled: Boolean,
        val name: String?,
        val email: String?,
        val phone: String?
    )

    companion object {
        fun factory(appContainer: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                SettingsViewModel(
                    preferencesDataStore = appContainer.preferencesDataStore,
                    authRepository = appContainer.authRepository
                )
            }
        }
    }
}
