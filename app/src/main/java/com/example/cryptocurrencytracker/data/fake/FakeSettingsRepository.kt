package com.example.cryptocurrencytracker.data.fake

import com.example.cryptocurrencytracker.domain.model.AppCurrency
import com.example.cryptocurrencytracker.domain.model.AppSettings
import com.example.cryptocurrencytracker.domain.model.RefreshInterval
import com.example.cryptocurrencytracker.domain.model.SortOrder
import com.example.cryptocurrencytracker.domain.model.ThemeMode
import com.example.cryptocurrencytracker.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

class FakeSettingsRepository(
    initial: AppSettings = AppSettings()
) : SettingsRepository {

    private val state = MutableStateFlow(initial)

    override val settings: Flow<AppSettings> = state

    override suspend fun setCurrency(currency: AppCurrency) {
        state.update { it.copy(currency = currency) }
    }

    override suspend fun setRefreshInterval(interval: RefreshInterval) {
        state.update { it.copy(refreshInterval = interval) }
    }

    override suspend fun setSortOrder(order: SortOrder) {
        state.update { it.copy(sortOrder = order) }
    }

    override suspend fun setThemeMode(mode: ThemeMode) {
        state.update { it.copy(themeMode = mode) }
    }

    override suspend fun setFavoritesOnly(enabled: Boolean) {
        state.update { it.copy(favoritesOnly = enabled) }
    }
}