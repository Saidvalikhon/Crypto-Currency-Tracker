package com.example.cryptocurrencytracker.data.settings

import androidx.datastore.preferences.core.Preferences
import com.example.cryptocurrencytracker.domain.model.AppSettings

internal fun Preferences.toAppSettings(): AppSettings {
    val defaults = AppSettings()
    return AppSettings(
        currency = this[SettingsKeys.CURRENCY].toEnumOrDefault(defaults.currency),
        refreshInterval = this[SettingsKeys.REFRESH_INTERVAL].toEnumOrDefault(defaults.refreshInterval),
        sortOrder = this[SettingsKeys.SORT_ORDER].toEnumOrDefault(defaults.sortOrder),
        themeMode = this[SettingsKeys.THEME_MODE].toEnumOrDefault(defaults.themeMode),
        favoritesOnly = this[SettingsKeys.FAVORITES_ONLY] ?: defaults.favoritesOnly
    )
}

private inline fun <reified T : Enum<T>> String?.toEnumOrDefault(default: T): T =
    enumValues<T>().firstOrNull { it.name == this } ?: default