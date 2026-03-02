package com.example.kursovaya_tours.ui.screens.catalog

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.kursovaya_tours.ui.components.AppCard
import com.example.kursovaya_tours.ui.components.AppTopBar
import com.example.kursovaya_tours.ui.components.EmptyContent
import com.example.kursovaya_tours.ui.components.ErrorContent
import com.example.kursovaya_tours.ui.components.LoadingContent
import com.example.kursovaya_tours.ui.components.TourCard
import com.example.kursovaya_tours.ui.viewmodel.CatalogUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogScreen(
    uiState: CatalogUiState,
    onQueryChanged: (String) -> Unit,
    onSearch: () -> Unit,
    onClearQuery: () -> Unit,
    onResultItemClick: (String) -> Unit,
    onHistoryItemClick: (String) -> Unit,
    onClearHistoryClick: () -> Unit,
    onTourClick: (String) -> Unit,
    onOrdersClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onRefreshClick: () -> Unit,
    snackbarHostState: SnackbarHostState
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val focusRequester = remember { FocusRequester() }
    var searchFieldFocused by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(searchFieldFocused) {
        if (searchFieldFocused) {
            keyboardController?.show()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        },
        topBar = {
            AppTopBar(
                title = "Путёвки",
                actions = {
                    IconButton(onClick = onOrdersClick) {
                        Icon(
                            imageVector = Icons.Default.ShoppingBag,
                            contentDescription = "Мои заказы"
                        )
                    }
                    IconButton(onClick = onSettingsClick) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Настройки"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            OutlinedTextField(
                value = uiState.query,
                onValueChange = onQueryChanged,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .focusRequester(focusRequester)
                    .onFocusChanged { focusState ->
                        searchFieldFocused = focusState.isFocused
                        if (focusState.isFocused) {
                            keyboardController?.show()
                        }
                    },
                placeholder = { Text("Куда хотите поехать?") },
                singleLine = true,
                leadingIcon = {
                    IconButton(
                        onClick = {
                            if (uiState.query.isBlank()) {
                                focusRequester.requestFocus()
                                keyboardController?.show()
                            } else {
                                onSearch()
                                keyboardController?.hide()
                                focusManager.clearFocus(force = true)
                                searchFieldFocused = false
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Поиск"
                        )
                    }
                },
                trailingIcon = {
                    if (uiState.query.isNotBlank()) {
                        IconButton(
                            onClick = {
                                onClearQuery()
                                keyboardController?.hide()
                                focusManager.clearFocus(force = true)
                                searchFieldFocused = false
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "Очистить"
                            )
                        }
                    }
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(
                    onSearch = {
                        onSearch()
                        keyboardController?.hide()
                        focusManager.clearFocus(force = true)
                        searchFieldFocused = false
                    }
                )
            )

            if (searchFieldFocused && uiState.history.isNotEmpty()) {
                AppCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    LazyColumn(
                        modifier = Modifier.heightIn(max = 220.dp)
                    ) {
                        items(uiState.history, key = { historyItem -> historyItem }) { historyItem ->
                            Text(
                                text = historyItem,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onHistoryItemClick(historyItem)
                                        keyboardController?.hide()
                                        focusManager.clearFocus(force = true)
                                        searchFieldFocused = false
                                    }
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                    HorizontalDivider()
                    TextButton(
                        onClick = onClearHistoryClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 4.dp)
                    ) {
                        Text("Очистить историю")
                    }
                }
            }

            if (uiState.isLoading) {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 8.dp)
            ) {
                when {
                    uiState.isLoading && uiState.tours.isEmpty() -> {
                        LoadingContent()
                    }

                    uiState.errorMessage != null -> {
                        ErrorContent(
                            text = uiState.errorMessage,
                            onRetry = onRefreshClick
                        )
                    }

                    uiState.tours.isEmpty() -> {
                        EmptyContent(
                            text = "Ничего не найдено",
                            subtitle = "Попробуйте изменить запрос.",
                            actionText = "Обновить",
                            onAction = onRefreshClick
                        )
                    }

                    else -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                bottom = 16.dp
                            )
                        ) {
                            items(uiState.tours, key = { tour -> tour.id }) { tour ->
                                TourCard(
                                    tour = tour,
                                    onClick = {
                                        onResultItemClick(tour.title)
                                        onTourClick(tour.id)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
