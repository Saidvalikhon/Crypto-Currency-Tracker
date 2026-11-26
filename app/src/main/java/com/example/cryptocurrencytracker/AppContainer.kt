package com.example.cryptocurrencytracker

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.example.cryptocurrencytracker.data.local.AppDatabase
import com.example.cryptocurrencytracker.data.local.CoinLocalDataSource
import com.example.cryptocurrencytracker.data.local.dao.CoinDao
import com.example.cryptocurrencytracker.data.local.dao.FavoriteDao
import com.example.cryptocurrencytracker.data.local.dao.PriceHistoryDao
import com.example.cryptocurrencytracker.data.remote.CoinApi
import com.example.cryptocurrencytracker.data.remote.CoinRemoteDataSource
import com.example.cryptocurrencytracker.data.repository.CoinRepositoryImpl
import com.example.cryptocurrencytracker.data.settings.SettingsRepositoryImpl
import com.example.cryptocurrencytracker.domain.repository.CoinRepository
import com.example.cryptocurrencytracker.domain.repository.SettingsRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppContainer @Inject constructor(
    coinApi: CoinApi,
    database: AppDatabase,
    coinDao: CoinDao,
    favoriteDao: FavoriteDao,
    priceHistoryDao: PriceHistoryDao,
    settingsDataStore: DataStore<Preferences>
) {

    private val remote by lazy { CoinRemoteDataSource(coinApi) }

    private val local by lazy {
        CoinLocalDataSource(
            db = database,
            dao = coinDao,
            favoriteDao = favoriteDao,
            priceHistoryDao = priceHistoryDao
        )
    }

    val coinRepository: CoinRepository by lazy { CoinRepositoryImpl(remote, local) }

    val settingsRepository: SettingsRepository by lazy {
        SettingsRepositoryImpl(settingsDataStore)
    }
}