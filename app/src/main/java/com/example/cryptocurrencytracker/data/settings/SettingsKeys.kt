package com.example.cryptocurrencytracker.data.settings

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey

internal object SettingsKeys {
    val CURRENCY = stringPreferencesKey("currency")
    val REFRESH_INTERVAL = stringPreferencesKey("refresh_interval")
    val SORT_ORDER = stringPreferencesKey("sort_order")
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val FAVORITES_ONLY = booleanPreferencesKey("favorites_only")
}