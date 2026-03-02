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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val login: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

sealed interface LoginEvent {
    data object NavigateToCatalog : LoginEvent
}

class LoginViewModel(
    private val authRepository: AuthRepository,
    private val preferencesDataStore: AppPreferencesDataStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState = _uiState.asStateFlow()

    private val _events = Channel<LoginEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun onLoginChanged(value: String) {
        _uiState.update { state -> state.copy(login = value, errorMessage = null) }
    }

    fun onPasswordChanged(value: String) {
        _uiState.update { state -> state.copy(password = value, errorMessage = null) }
    }

    fun login() {
        val login = _uiState.value.login.trim()
        val password = _uiState.value.password

        val validationError = when {
            login.isBlank() -> "Введите email или телефон."
            password.isBlank() -> "Введите пароль."
            else -> null
        }

        if (validationError != null) {
            _uiState.update { state -> state.copy(errorMessage = validationError) }
            return
        }

        viewModelScope.launch {
            _uiState.update { state -> state.copy(isLoading = true, errorMessage = null) }

            runCatching {
                authRepository.login(login, password)
            }.onSuccess { session ->
                preferencesDataStore.setAuthSession(
                    token = session.token,
                    name = session.user.name,
                    email = session.user.email,
                    phone = session.user.phone
                )
                _uiState.update { state -> state.copy(isLoading = false) }
                _events.send(LoginEvent.NavigateToCatalog)
            }.onFailure { throwable ->
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        errorMessage = throwable.message ?: "Не удалось выполнить вход."
                    )
                }
            }
        }
    }

    companion object {
        fun factory(appContainer: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                LoginViewModel(
                    authRepository = appContainer.authRepository,
                    preferencesDataStore = appContainer.preferencesDataStore
                )
            }
        }
    }
}
