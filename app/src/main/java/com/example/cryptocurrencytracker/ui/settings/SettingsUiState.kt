package com.example.cryptocurrencytracker.ui.settings

import com.example.cryptocurrencytracker.domain.model.AppSettings

data class SettingsUiState(
    val settings: AppSettings = AppSettings(),
    val isLoaded: Boolean = false
)