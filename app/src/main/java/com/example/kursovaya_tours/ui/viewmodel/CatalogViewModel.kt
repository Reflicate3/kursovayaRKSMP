package com.example.kursovaya_tours.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.kursovaya_tours.data.datastore.AppPreferencesDataStore
import com.example.kursovaya_tours.di.AppContainer
import com.example.kursovaya_tours.domain.model.Tour
import com.example.kursovaya_tours.domain.repository.ToursRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CatalogUiState(
    val query: String = "",
    val history: List<String> = emptyList(),
    val tours: List<Tour> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val lastSubmittedQuery: String = ""
)

class CatalogViewModel(
    private val toursRepository: ToursRepository,
    private val preferencesDataStore: AppPreferencesDataStore,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val initialQuery = savedStateHandle[QUERY_KEY] ?: ""

    private val _uiState = MutableStateFlow(CatalogUiState(query = initialQuery))
    val uiState = _uiState.asStateFlow()

    private var searchJob: Job? = null

    init {
        observeHistory()
        performSearch(query = initialQuery, saveToHistory = false)
    }

    fun onQueryChange(value: String) {
        savedStateHandle[QUERY_KEY] = value
        _uiState.update { state -> state.copy(query = value) }
    }

    fun search() {
        performSearch(query = _uiState.value.query, saveToHistory = true)
    }

    fun clearQueryAndSearch() {
        onQueryChange("")
        performSearch(query = "", saveToHistory = false)
    }

    fun applyHistoryQuery(query: String) {
        onQueryChange(query)
        performSearch(query = query, saveToHistory = true)
    }

    fun rememberResultItem(value: String) {
        viewModelScope.launch {
            preferencesDataStore.addSearchQuery(value)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            preferencesDataStore.clearSearchHistory()
        }
    }

    fun retryLastSearch() {
        val query = _uiState.value.lastSubmittedQuery
        performSearch(query = query, saveToHistory = false)
    }

    fun refresh() {
        retryLastSearch()
    }

    private fun observeHistory() {
        viewModelScope.launch {
            preferencesDataStore.searchHistoryFlow.collect { history ->
                _uiState.update { state -> state.copy(history = history) }
            }
        }
    }

    private fun performSearch(query: String, saveToHistory: Boolean) {
        val normalizedQuery = query.trim()
        savedStateHandle[QUERY_KEY] = normalizedQuery
        _uiState.update { state -> state.copy(query = normalizedQuery) }

        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            _uiState.update { state ->
                state.copy(
                    isLoading = true,
                    errorMessage = null,
                    lastSubmittedQuery = normalizedQuery
                )
            }

            if (saveToHistory && normalizedQuery.isNotBlank()) {
                preferencesDataStore.addSearchQuery(normalizedQuery)
            }

            delay(500L)

            runCatching {
                toursRepository.getTours(normalizedQuery)
            }.onSuccess { tours ->
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        tours = tours,
                        errorMessage = null
                    )
                }
            }.onFailure {
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        tours = emptyList(),
                        errorMessage = "Произошла ошибка. Проверьте подключение."
                    )
                }
            }
        }
    }

    companion object {
        private const val QUERY_KEY = "catalog_query"

        fun factory(appContainer: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                CatalogViewModel(
                    toursRepository = appContainer.toursRepository,
                    preferencesDataStore = appContainer.preferencesDataStore,
                    savedStateHandle = createSavedStateHandle()
                )
            }
        }
    }
}
