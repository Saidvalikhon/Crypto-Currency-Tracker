package com.example.cryptocurrencytracker.data.remote

import com.example.cryptocurrencytracker.data.mapper.toApiCode
import com.example.cryptocurrencytracker.data.remote.dto.CoinDetailsDto
import com.example.cryptocurrencytracker.data.remote.dto.CoinDto
import com.example.cryptocurrencytracker.data.remote.dto.MarketChartDto
import com.example.cryptocurrencytracker.domain.model.AppCurrency

class CoinRemoteDataSource(
    private val api: CoinApi
) {
    suspend fun getMarkets(currency: AppCurrency): List<CoinDto> =
        api.getMarkets(vsCurrency = currency.toApiCode())

    suspend fun getCoinDetails(id: String): CoinDetailsDto = api.getCoinDetails(id)

    suspend fun getMarketChart(id: String, currency: AppCurrency): MarketChartDto =
        api.getMarketChart(id = id, vsCurrency = currency.toApiCode())
}