package com.example.kursovaya_tours.ui.screens.details

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.kursovaya_tours.ui.components.AppCard
import com.example.kursovaya_tours.ui.components.AppTopBar
import com.example.kursovaya_tours.ui.components.ErrorContent
import com.example.kursovaya_tours.ui.components.LoadingContent
import com.example.kursovaya_tours.ui.viewmodel.TourDetailsUiState

@Composable
fun TourDetailsScreen(
    uiState: TourDetailsUiState,
    onBackClick: () -> Unit,
    onBookClick: (String) -> Unit,
    onRefreshClick: () -> Unit,
    isBooked: Boolean = false,
    isCancelLoading: Boolean = false,
    cancelErrorMessage: String? = null,
    onCancelBookingClick: (() -> Unit)? = null
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            AppTopBar(title = "Детали путёвки")
        }
    ) { innerPadding ->
        when {
            uiState.isLoading -> {
                LoadingContent(modifier = Modifier.padding(innerPadding))
            }

            uiState.errorMessage != null -> {
                ErrorContent(
                    text = uiState.errorMessage,
                    onRetry = onRefreshClick,
                    modifier = Modifier.padding(innerPadding)
                )
            }

            uiState.tour != null -> {
                val tour = uiState.tour
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp)
                ) {
                    Text(
                        text = tour.title,
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = "${tour.country}, ${tour.city}",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                    Text(
                        text = "Даты: ${tour.startDate} - ${tour.endDate}",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                    Text(
                        text = "Цена: ${tour.price} ₽",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                    AppCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Описание",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = tour.description,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                            if (!tour.hotel.isNullOrBlank()) {
                                Text(
                                    text = "Отель: ${tour.hotel}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(top = 12.dp)
                                )
                            }
                        }
                    }

                    if (isBooked) {
                        AppCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 20.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "Уже забронировано",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "Этот тур уже оформлен в разделе \"Мои заказы\".",
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(top = 8.dp)
                                )
                            }
                        }

                        Button(
                            onClick = { onCancelBookingClick?.invoke() },
                            enabled = onCancelBookingClick != null && !isCancelLoading,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp)
                        ) {
                            Text(if (isCancelLoading) "Отмена..." else "Отменить бронирование")
                        }

                        if (!cancelErrorMessage.isNullOrBlank()) {
                            Text(
                                text = cancelErrorMessage,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                    } else {
                        Button(
                            onClick = { onBookClick(tour.id) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 20.dp)
                        ) {
                            Text("Забронировать")
                        }
                    }

                    Button(
                        onClick = onBackClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                    ) {
                        Text("Назад")
                    }
                }
            }
        }
    }
}
