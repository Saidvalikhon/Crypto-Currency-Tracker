package com.example.cryptocurrencytracker.ui.navigation

object Routes {

    const val LIST = "list"
    const val SETTINGS = "settings"

    const val ARG_COIN_ID = "coinId"

    const val DETAILS = "details/{$ARG_COIN_ID}"

    fun details(coinId: String): String = "details/$coinId"
}