package com.example.cryptocurrencytracker.domain.model

enum class AppCurrency { USD, EUR, RUB }

enum class RefreshInterval(val seconds: Int) {
    SEC_15(15),
    SEC_30(30),
    SEC_60(60)
}

enum class SortOrder { MARKET_CAP, PRICE, NAME }

enum class ThemeMode { LIGHT, DARK, SYSTEM }

data class AppSettings(
    val currency: AppCurrency = AppCurrency.USD,
    val refreshInterval: RefreshInterval = RefreshInterval.SEC_30,
    val sortOrder: SortOrder = SortOrder.MARKET_CAP,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val favoritesOnly: Boolean = false
)