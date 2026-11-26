package com.example.cryptocurrencytracker.data.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import com.example.cryptocurrencytracker.domain.model.AppCurrency
import com.example.cryptocurrencytracker.domain.model.AppError
import com.example.cryptocurrencytracker.domain.model.AppSettings
import com.example.cryptocurrencytracker.domain.model.RefreshInterval
import com.example.cryptocurrencytracker.domain.model.SortOrder
import com.example.cryptocurrencytracker.domain.model.ThemeMode
import com.example.cryptocurrencytracker.domain.repository.SettingsRepository
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

class SettingsRepositoryImpl(
    private val dataStore: DataStore<Preferences>
) : SettingsRepository {

    override val settings: Flow<AppSettings> = dataStore.data
        .catch { e ->
            if (e is IOException) emit(emptyPreferences()) else throw e
        }
        .map { preferences -> preferences.toAppSettings() }
        .distinctUntilChanged()

    override suspend fun setCurrency(currency: AppCurrency) {
        write { it[SettingsKeys.CURRENCY] = currency.name }
    }

    override suspend fun setRefreshInterval(interval: RefreshInterval) {
        write { it[SettingsKeys.REFRESH_INTERVAL] = interval.name }
    }

    override suspend fun setSortOrder(order: SortOrder) {
        write { it[SettingsKeys.SORT_ORDER] = order.name }
    }

    override suspend fun setThemeMode(mode: ThemeMode) {
        write { it[SettingsKeys.THEME_MODE] = mode.name }
    }

    override suspend fun setFavoritesOnly(enabled: Boolean) {
        write { it[SettingsKeys.FAVORITES_ONLY] = enabled }
    }

    private suspend fun write(transform: (MutablePreferences) -> Unit) {
        try {
            dataStore.edit { preferences -> transform(preferences) }
        } catch (e: IOException) {
            throw AppError.Database(e)
        }
    }
}