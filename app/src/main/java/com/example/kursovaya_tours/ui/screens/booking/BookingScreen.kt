package com.example.kursovaya_tours.ui.screens.booking

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.kursovaya_tours.ui.components.AppCard
import com.example.kursovaya_tours.ui.components.AppTopBar
import com.example.kursovaya_tours.ui.components.ErrorContent
import com.example.kursovaya_tours.ui.components.LoadingContent
import com.example.kursovaya_tours.ui.viewmodel.BookingUiState

@Composable
fun BookingScreen(
    uiState: BookingUiState,
    onBackClick: () -> Unit,
    onDecreasePersonsClick: () -> Unit,
    onIncreasePersonsClick: () -> Unit,
    onPhoneChanged: (String) -> Unit,
    onSubmitClick: () -> Unit,
    onRefreshClick: () -> Unit
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            AppTopBar(title = "Оформление бронирования")
        }
    ) { innerPadding ->
        when {
            uiState.isTourLoading -> {
                LoadingContent(modifier = Modifier.padding(innerPadding))
            }

            uiState.errorMessage != null && uiState.tour == null -> {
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
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AppCard(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = tour.title,
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                text = "${tour.country}, ${tour.city}",
                                modifier = Modifier.padding(top = 4.dp)
                            )
                            Text(
                                text = "${tour.startDate} - ${tour.endDate}",
                                modifier = Modifier.padding(top = 4.dp)
                            )
                            Text(
                                text = "Цена за человека: ${tour.price} ₽",
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                    }

                    AppCard(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Количество человек",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = onDecreasePersonsClick) {
                                    Icon(
                                        imageVector = Icons.Default.Remove,
                                        contentDescription = "Уменьшить"
                                    )
                                }
                                Text(
                                    text = uiState.personsCount.toString(),
                                    style = MaterialTheme.typography.titleMedium
                                )
                                IconButton(onClick = onIncreasePersonsClick) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Увеличить"
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = uiState.phone,
                        onValueChange = onPhoneChanged,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Телефон") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Phone
                        )
                    )

                    Text(
                        text = "Итоговая цена: ${tour.price * uiState.personsCount} ₽",
                        style = MaterialTheme.typography.titleMedium
                    )

                    if (uiState.errorMessage != null) {
                        Text(
                            text = uiState.errorMessage,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    Button(
                        onClick = onSubmitClick,
                        enabled = !uiState.isSubmitting,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Подтвердить бронирование")
                    }

                    Button(
                        onClick = onBackClick,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Назад")
                    }
                }
            }
        }
    }
}

