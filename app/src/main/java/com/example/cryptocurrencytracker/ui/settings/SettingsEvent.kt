package com.example.cryptocurrencytracker.ui.settings

import com.example.cryptocurrencytracker.domain.model.AppError

sealed interface SettingsEvent {
    data class ShowError(val error: AppError) : SettingsEvent
}