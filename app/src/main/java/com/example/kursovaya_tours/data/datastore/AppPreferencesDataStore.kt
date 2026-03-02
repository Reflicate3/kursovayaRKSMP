package com.example.kursovaya_tours.data.datastore

import android.content.Context
import android.util.Base64
import androidx.datastore.core.IOException
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.nio.charset.StandardCharsets

private val Context.dataStore by preferencesDataStore(name = "app_preferences")

class AppPreferencesDataStore(private val context: Context) {

    private object Keys {
        val token = stringPreferencesKey("token")
        val currentUserName = stringPreferencesKey("current_user_name")
        val currentUserEmail = stringPreferencesKey("current_user_email")
        val currentUserPhone = stringPreferencesKey("current_user_phone")
        val darkThemeEnabled = booleanPreferencesKey("dark_theme_enabled")
        val searchHistory = stringPreferencesKey("search_history")
    }

    val tokenFlow: Flow<String?> = context.dataStore.data
        .safePreferences()
        .map { preferences -> preferences[Keys.token] }

    val darkThemeEnabledFlow: Flow<Boolean> = context.dataStore.data
        .safePreferences()
        .map { preferences -> preferences[Keys.darkThemeEnabled] ?: false }

    val currentUserNameFlow: Flow<String?> = context.dataStore.data
        .safePreferences()
        .map { preferences -> preferences[Keys.currentUserName] }

    val currentUserEmailFlow: Flow<String?> = context.dataStore.data
        .safePreferences()
        .map { preferences -> preferences[Keys.currentUserEmail] }

    val currentUserPhoneFlow: Flow<String?> = context.dataStore.data
        .safePreferences()
        .map { preferences -> preferences[Keys.currentUserPhone] }

    val searchHistoryFlow: Flow<List<String>> = context.dataStore.data
        .safePreferences()
        .map { preferences ->
            decodeHistory(preferences[Keys.searchHistory].orEmpty())
        }

    suspend fun setAuthSession(token: String, name: String, email: String, phone: String?) {
        context.dataStore.edit { preferences ->
            preferences[Keys.token] = token
            setCurrentUser(preferences, name = name, email = email, phone = phone)
        }
    }

    suspend fun setToken(token: String?) {
        context.dataStore.edit { preferences ->
            if (token == null) {
                preferences.remove(Keys.token)
                clearCurrentUser(preferences)
            } else {
                preferences[Keys.token] = token
            }
        }
    }

    suspend fun clearAuthSession() {
        context.dataStore.edit { preferences ->
            preferences.remove(Keys.token)
            clearCurrentUser(preferences)
        }
    }

    suspend fun getToken(): String? = tokenFlow.first()

    suspend fun setDarkThemeEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[Keys.darkThemeEnabled] = enabled
        }
    }

    suspend fun addSearchQuery(rawQuery: String) {
        val query = rawQuery.trim()
        if (query.isBlank()) return

        context.dataStore.edit { preferences ->
            val currentHistory = decodeHistory(preferences[Keys.searchHistory].orEmpty())
            val normalizedHistory = listOf(query) + currentHistory.filterNot {
                it.equals(query, ignoreCase = true)
            }
            preferences[Keys.searchHistory] = encodeHistory(normalizedHistory.take(10))
        }
    }

    suspend fun clearSearchHistory() {
        context.dataStore.edit { preferences ->
            preferences.remove(Keys.searchHistory)
        }
    }

    private fun Flow<Preferences>.safePreferences(): Flow<Preferences> = catch { throwable ->
        if (throwable is IOException) {
            emit(emptyPreferences())
        } else {
            throw throwable
        }
    }

    // Каждую запись кодируем в Base64, чтобы безопасно хранить любой введенный текст.
    private fun encodeHistory(history: List<String>): String {
        return history.joinToString(separator = ",") { item ->
            Base64.encodeToString(item.toByteArray(StandardCharsets.UTF_8), Base64.NO_WRAP)
        }
    }

    private fun decodeHistory(value: String): List<String> {
        if (value.isBlank()) return emptyList()

        return value.split(',')
            .mapNotNull { encoded ->
                runCatching {
                    String(Base64.decode(encoded, Base64.NO_WRAP), StandardCharsets.UTF_8)
                }.getOrNull()
            }
            .filter { it.isNotBlank() }
    }

    private fun setCurrentUser(
        preferences: MutablePreferences,
        name: String,
        email: String,
        phone: String?
    ) {
        preferences[Keys.currentUserName] = name
        preferences[Keys.currentUserEmail] = email
        if (phone.isNullOrBlank()) {
            preferences.remove(Keys.currentUserPhone)
        } else {
            preferences[Keys.currentUserPhone] = phone
        }
    }

    private fun clearCurrentUser(preferences: MutablePreferences) {
        preferences.remove(Keys.currentUserName)
        preferences.remove(Keys.currentUserEmail)
        preferences.remove(Keys.currentUserPhone)
    }
}
