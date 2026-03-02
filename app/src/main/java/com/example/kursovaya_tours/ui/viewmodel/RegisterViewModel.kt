package com.example.kursovaya_tours.ui.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.kursovaya_tours.di.AppContainer
import com.example.kursovaya_tours.domain.repository.AuthRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RegisterUiState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val repeatPassword: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

sealed interface RegisterEvent {
    data object NavigateToLogin : RegisterEvent
}

class RegisterViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState = _uiState.asStateFlow()

    private val _events = Channel<RegisterEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun onNameChanged(value: String) {
        _uiState.update { state -> state.copy(name = value, errorMessage = null) }
    }

    fun onEmailChanged(value: String) {
        _uiState.update { state -> state.copy(email = value, errorMessage = null) }
    }

    fun onPasswordChanged(value: String) {
        _uiState.update { state -> state.copy(password = value, errorMessage = null) }
    }

    fun onRepeatPasswordChanged(value: String) {
        _uiState.update { state -> state.copy(repeatPassword = value, errorMessage = null) }
    }

    fun register() {
        val state = _uiState.value
        val name = state.name.trim()
        val email = state.email.trim()
        val password = state.password
        val repeatPassword = state.repeatPassword

        val validationError = when {
            name.isBlank() -> "Введите имя."
            email.isBlank() -> "Введите email."
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> "Введите корректный email."
            password.isBlank() -> "Введите пароль."
            repeatPassword.isBlank() -> "Повторите пароль."
            password != repeatPassword -> "Пароли не совпадают."
            else -> null
        }

        if (validationError != null) {
            _uiState.update { uiState -> uiState.copy(errorMessage = validationError) }
            return
        }

        viewModelScope.launch {
            _uiState.update { uiState -> uiState.copy(isLoading = true, errorMessage = null) }

            runCatching {
                authRepository.register(
                    name = name,
                    email = email,
                    password = password
                )
            }.onSuccess {
                _uiState.update { uiState -> uiState.copy(isLoading = false) }
                _events.send(RegisterEvent.NavigateToLogin)
            }.onFailure { throwable ->
                _uiState.update { uiState ->
                    uiState.copy(
                        isLoading = false,
                        errorMessage = throwable.message ?: "Не удалось зарегистрироваться."
                    )
                }
            }
        }
    }

    companion object {
        fun factory(appContainer: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                RegisterViewModel(authRepository = appContainer.authRepository)
            }
        }
    }
}
