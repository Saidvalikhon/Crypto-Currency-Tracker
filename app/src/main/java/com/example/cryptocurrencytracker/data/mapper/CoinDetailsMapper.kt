package com.example.cryptocurrencytracker.data.mapper

import com.example.cryptocurrencytracker.data.remote.dto.CoinDetailsDto
import com.example.cryptocurrencytracker.domain.model.AppCurrency
import com.example.cryptocurrencytracker.domain.model.CoinDetails

private val HTML_TAG = Regex("<[^>]*>")

fun CoinDetailsDto.toCoinDetails(currency: AppCurrency): CoinDetails {
    val code = currency.toApiCode()
    return CoinDetails(
        id = id,
        description = description?.en.orEmpty().replace(HTML_TAG, "").trim(),
        marketCap = marketData?.marketCap?.get(code),
        volume24h = marketData?.totalVolume?.get(code),
        high24h = marketData?.high24h?.get(code),
        low24h = marketData?.low24h?.get(code),
        currency = currency
    )
}