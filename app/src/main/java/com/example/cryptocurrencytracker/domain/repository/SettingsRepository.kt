package com.example.cryptocurrencytracker.domain.repository

import com.example.cryptocurrencytracker.domain.model.AppCurrency
import com.example.cryptocurrencytracker.domain.model.AppSettings
import com.example.cryptocurrencytracker.domain.model.RefreshInterval
import com.example.cryptocurrencytracker.domain.model.SortOrder
import com.example.cryptocurrencytracker.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {

    val settings: Flow<AppSettings>

    suspend fun setCurrency(currency: AppCurrency)

    suspend fun setRefreshInterval(interval: RefreshInterval)

    suspend fun setSortOrder(order: SortOrder)

    suspend fun setThemeMode(mode: ThemeMode)

    suspend fun setFavoritesOnly(enabled: Boolean)
}