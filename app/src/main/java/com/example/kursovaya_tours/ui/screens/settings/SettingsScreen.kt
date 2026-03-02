package com.example.kursovaya_tours.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.kursovaya_tours.ui.components.AppCard
import com.example.kursovaya_tours.ui.components.AppTopBar
import com.example.kursovaya_tours.ui.viewmodel.SettingsUiState

@Composable
fun SettingsScreen(
    uiState: SettingsUiState,
    onDarkThemeChecked: (Boolean) -> Unit,
    onLogoutClick: () -> Unit,
    onBackClick: () -> Unit
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            AppTopBar(title = "Настройки")
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            AppCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.AccountCircle,
                        contentDescription = "Профиль",
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Column(
                        modifier = Modifier.padding(start = 12.dp)
                    ) {
                        Text(
                            text = uiState.profileName?.takeIf { it.isNotBlank() } ?: "Профиль",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = uiState.profileEmail?.takeIf { it.isNotBlank() }
                                ?: "Данные аккаунта недоступны",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        if (!uiState.profilePhone.isNullOrBlank()) {
                            Text(
                                text = uiState.profilePhone,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }

            AppCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier.padding(end = 12.dp)
                    ) {
                        Text(
                            text = "Тёмная тема",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Применяется ко всему приложению",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Switch(
                        checked = uiState.darkThemeEnabled,
                        onCheckedChange = onDarkThemeChecked
                    )
                }
            }

            Button(
                onClick = onLogoutClick,
                enabled = !uiState.isLoggingOut,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Выйти из аккаунта")
            }

            TextButton(
                onClick = onBackClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Назад")
            }
        }
    }
}
