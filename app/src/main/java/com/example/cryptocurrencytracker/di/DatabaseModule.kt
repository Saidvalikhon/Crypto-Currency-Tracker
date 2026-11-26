package com.example.cryptocurrencytracker.di

import android.content.Context
import android.util.Log
import androidx.room.Room
import com.example.cryptocurrencytracker.data.local.AppDatabase
import com.example.cryptocurrencytracker.data.local.dao.CoinDao
import com.example.cryptocurrencytracker.data.local.dao.FavoriteDao
import com.example.cryptocurrencytracker.data.local.dao.PriceHistoryDao
import com.example.cryptocurrencytracker.data.local.migration.MIGRATION_1_2
import com.example.cryptocurrencytracker.data.local.migration.MIGRATION_2_3
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(context, AppDatabase::class.java, AppDatabase.NAME)
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
            .build()
    }

    @Provides
    fun provideCoinDao(database: AppDatabase): CoinDao = database.coinDao()

    @Provides
    fun provideFavoriteDao(database: AppDatabase): FavoriteDao = database.favoriteDao()

    @Provides
    fun providePriceHistoryDao(database: AppDatabase): PriceHistoryDao =
        database.priceHistoryDao()
}