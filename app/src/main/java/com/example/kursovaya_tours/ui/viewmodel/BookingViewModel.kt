package com.example.kursovaya_tours.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.kursovaya_tours.di.AppContainer
import com.example.kursovaya_tours.domain.model.Tour
import com.example.kursovaya_tours.domain.repository.BookingsRepository
import com.example.kursovaya_tours.domain.repository.ToursRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BookingUiState(
    val isTourLoading: Boolean = true,
    val tour: Tour? = null,
    val personsCount: Int = 1,
    val phone: String = "",
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null
)

sealed interface BookingEvent {
    data class BookingCreated(val message: String) : BookingEvent
}

class BookingViewModel(
    private val tourId: String,
    private val toursRepository: ToursRepository,
    private val bookingsRepository: BookingsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(BookingUiState())
    val uiState = _uiState.asStateFlow()

    private val _events = Channel<BookingEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        loadTour()
    }

    fun increasePersons() {
        _uiState.update { state ->
            state.copy(personsCount = state.personsCount + 1)
        }
    }

    fun decreasePersons() {
        _uiState.update { state ->
            state.copy(personsCount = (state.personsCount - 1).coerceAtLeast(1))
        }
    }

    fun onPhoneChanged(value: String) {
        _uiState.update { state ->
            state.copy(phone = value, errorMessage = null)
        }
    }

    fun submitBooking() {
        val state = _uiState.value
        val currentTour = state.tour ?: return

        if (state.phone.trim().isBlank()) {
            _uiState.update { uiState -> uiState.copy(errorMessage = "Введите телефон.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { uiState -> uiState.copy(isSubmitting = true, errorMessage = null) }

            runCatching {
                bookingsRepository.createBooking(
                    tour = currentTour,
                    personsCount = state.personsCount,
                    phone = state.phone.trim()
                )
            }.onSuccess {
                _uiState.update { uiState -> uiState.copy(isSubmitting = false) }
                _events.send(BookingEvent.BookingCreated("Бронирование успешно создано."))
            }.onFailure { throwable ->
                _uiState.update { uiState ->
                    uiState.copy(
                        isSubmitting = false,
                        errorMessage = throwable.message ?: "Не удалось оформить бронирование."
                    )
                }
            }
        }
    }

    fun refreshTour() {
        loadTour()
    }

    private fun loadTour() {
        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(isTourLoading = true, errorMessage = null)
            }

            runCatching {
                toursRepository.getTour(tourId)
            }.onSuccess { tour ->
                _uiState.update { state ->
                    state.copy(
                        isTourLoading = false,
                        tour = tour,
                        errorMessage = null
                    )
                }
            }.onFailure {
                _uiState.update { state ->
                    state.copy(
                        isTourLoading = false,
                        tour = null,
                        errorMessage = "Произошла ошибка. Проверьте подключение."
                    )
                }
            }
        }
    }

    companion object {
        fun factory(
            appContainer: AppContainer,
            tourId: String
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                BookingViewModel(
                    tourId = tourId,
                    toursRepository = appContainer.toursRepository,
                    bookingsRepository = appContainer.bookingsRepository
                )
            }
        }
    }
}
