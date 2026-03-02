package com.example.kursovaya_tours.ui.screens.orders

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.kursovaya_tours.domain.model.Booking
import com.example.kursovaya_tours.domain.model.BookingStatus
import com.example.kursovaya_tours.ui.components.AppCard
import com.example.kursovaya_tours.ui.components.AppTopBar
import com.example.kursovaya_tours.ui.components.EmptyContent
import com.example.kursovaya_tours.ui.components.ErrorContent
import com.example.kursovaya_tours.ui.components.LoadingContent
import com.example.kursovaya_tours.ui.viewmodel.MyOrdersUiState

@Composable
fun MyOrdersScreen(
    uiState: MyOrdersUiState,
    onBackClick: () -> Unit,
    onRefreshClick: () -> Unit,
    onOpenTourClick: (tourId: String, bookingId: String) -> Unit
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            AppTopBar(title = "Мои заказы")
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

            uiState.bookings.isEmpty() -> {
                EmptyContent(
                    text = "У вас пока нет заказов.",
                    subtitle = "После оформления бронирования они появятся здесь.",
                    modifier = Modifier.padding(innerPadding)
                )
            }

            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(16.dp)
                ) {
                    Button(
                        onClick = onRefreshClick,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Обновить")
                    }

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(uiState.bookings, key = { booking -> booking.id }) { booking ->
                            BookingCard(
                                booking = booking,
                                onOpenTourClick = { onOpenTourClick(booking.tourId, booking.id) }
                            )
                        }
                    }

                    Button(
                        onClick = onBackClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp)
                    ) {
                        Text("Назад")
                    }
                }
            }
        }
    }
}

@Composable
private fun BookingCard(
    booking: Booking,
    onOpenTourClick: () -> Unit
) {
    AppCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenTourClick)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = booking.tourTitle,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "Даты: ${booking.dates}",
                modifier = Modifier.padding(top = 4.dp)
            )
            Text(
                text = "Количество: ${booking.personsCount}",
                modifier = Modifier.padding(top = 2.dp)
            )
            Text(
                text = "Итоговая цена: ${booking.totalPrice} ₽",
                modifier = Modifier.padding(top = 2.dp)
            )
            Text(
                text = "Статус: ${booking.status.toReadableStatus()}",
                modifier = Modifier.padding(top = 2.dp)
            )
            Text(
                text = "Создан: ${booking.createdAt}",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 6.dp)
            )
            Text(
                text = "Открыть тур",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 10.dp)
            )
        }
    }
}

private fun BookingStatus.toReadableStatus(): String = when (this) {
    BookingStatus.CREATED -> "Создан"
    BookingStatus.CONFIRMED -> "Подтверждён"
    BookingStatus.CANCELED -> "Отменён"
}
