package com.example.cryptocurrencytracker.data.mapper

import com.example.cryptocurrencytracker.domain.model.AppCurrency

internal fun AppCurrency.toApiCode(): String = name.lowercase()