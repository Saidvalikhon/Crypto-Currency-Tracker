package com.example.cryptocurrencytracker.ui.settings

import androidx.annotation.StringRes
import com.example.cryptocurrencytracker.R
import com.example.cryptocurrencytracker.domain.model.SortOrder
import com.example.cryptocurrencytracker.domain.model.ThemeMode

@StringRes
fun SortOrder.labelRes(): Int = when (this) {
    SortOrder.MARKET_CAP -> R.string.sort_market_cap
    SortOrder.PRICE -> R.string.sort_price
    SortOrder.NAME -> R.string.sort_name
}

@StringRes
fun ThemeMode.labelRes(): Int = when (this) {
    ThemeMode.LIGHT -> R.string.theme_light
    ThemeMode.DARK -> R.string.theme_dark
    ThemeMode.SYSTEM -> R.string.theme_system
}