package com.example.kursovaya_tours.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.kursovaya_tours.di.AppContainer
import com.example.kursovaya_tours.domain.model.Tour
import com.example.kursovaya_tours.domain.repository.ToursRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TourDetailsUiState(
    val isLoading: Boolean = true,
    val tour: Tour? = null,
    val errorMessage: String? = null
)

class TourDetailsViewModel(
    private val tourId: String,
    private val toursRepository: ToursRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TourDetailsUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadTour()
    }

    fun refresh() {
        loadTour()
    }

    private fun loadTour() {
        viewModelScope.launch {
            _uiState.update { state -> state.copy(isLoading = true, errorMessage = null) }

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
            tourId: String
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                TourDetailsViewModel(
                    tourId = tourId,
                    toursRepository = appContainer.toursRepository
                )
            }
        }
    }
}
