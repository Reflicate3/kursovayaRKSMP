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

data class BookedTourDetailsUiState(
    val isLoading: Boolean = true,
    val isCancelling: Boolean = false,
    val tour: Tour? = null,
    val errorMessage: String? = null,
    val cancelErrorMessage: String? = null
)

sealed interface BookedTourDetailsEvent {
    data object BookingCanceled : BookedTourDetailsEvent
}

class BookedTourDetailsViewModel(
    private val tourId: String,
    private val bookingId: String,
    private val toursRepository: ToursRepository,
    private val bookingsRepository: BookingsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(BookedTourDetailsUiState())
    val uiState = _uiState.asStateFlow()

    private val _events = Channel<BookedTourDetailsEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        loadTour()
    }

    fun refresh() {
        loadTour()
    }

    fun cancelBooking() {
        if (_uiState.value.isCancelling) return

        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(isCancelling = true, cancelErrorMessage = null)
            }

            runCatching {
                bookingsRepository.cancelBooking(bookingId)
            }.onSuccess {
                _uiState.update { state -> state.copy(isCancelling = false) }
                _events.send(BookedTourDetailsEvent.BookingCanceled)
            }.onFailure { throwable ->
                _uiState.update { state ->
                    state.copy(
                        isCancelling = false,
                        cancelErrorMessage = throwable.message ?: "Не удалось отменить бронирование."
                    )
                }
            }
        }
    }

    private fun loadTour() {
        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(
                    isLoading = true,
                    errorMessage = null
                )
            }

            runCatching {
                toursRepository.getTour(tourId)
            }.onSuccess { tour ->
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        tour = tour,
                        errorMessage = null
                    )
                }
            }.onFailure {
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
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
            tourId: String,
            bookingId: String
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                BookedTourDetailsViewModel(
                    tourId = tourId,
                    bookingId = bookingId,
                    toursRepository = appContainer.toursRepository,
                    bookingsRepository = appContainer.bookingsRepository
                )
            }
        }
    }
}
