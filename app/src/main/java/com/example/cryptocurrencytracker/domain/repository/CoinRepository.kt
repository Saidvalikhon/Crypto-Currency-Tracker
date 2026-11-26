package com.example.cryptocurrencytracker.domain.repository

import com.example.cryptocurrencytracker.domain.model.AppCurrency
import com.example.cryptocurrencytracker.domain.model.Coin
import com.example.cryptocurrencytracker.domain.model.CoinDetails
import com.example.cryptocurrencytracker.domain.model.CoinWithHistory
import kotlinx.coroutines.flow.Flow

interface CoinRepository {

    fun observeCoins(query: String, currency: AppCurrency): Flow<List<Coin>>

    fun observeHasCoins(currency: AppCurrency): Flow<Boolean>

    fun observeFavoriteIds(): Flow<Set<String>>

    fun observeCoinWithHistory(coinId: String): Flow<CoinWithHistory?>

    suspend fun refresh(currency: AppCurrency)

    suspend fun setFavorite(coinId: String, isFavorite: Boolean)

    suspend fun refreshHistory(coinId: String, currency: AppCurrency)

    suspend fun fetchDetails(coinId: String, currency: AppCurrency): CoinDetails
}