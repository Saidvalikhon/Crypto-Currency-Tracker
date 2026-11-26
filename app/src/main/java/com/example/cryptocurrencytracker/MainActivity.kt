package com.example.cryptocurrencytracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.cryptocurrencytracker.domain.model.ThemeMode
import com.example.cryptocurrencytracker.ui.navigation.AppNavGraph
import com.example.cryptocurrencytracker.ui.theme.CryptocurrencyTrackerTheme
import com.example.cryptocurrencytracker.ui.theme.resolveDarkTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

// Без @AndroidEntryPoint завтра не заработает hiltViewModel()
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val container = (application as CryptoApp).container
        val settingsRepository = container.settingsRepository

        setContent {
            val themeMode by remember(settingsRepository) {
                settingsRepository.settings
                    .map { it.themeMode }
                    .distinctUntilChanged()
            }.collectAsStateWithLifecycle<ThemeMode?>(initialValue = null)

            themeMode?.let { mode ->
                CryptocurrencyTrackerTheme(darkTheme = mode.resolveDarkTheme()) {
                    AppNavGraph(
                        repository = container.coinRepository,
                        settingsRepository = settingsRepository
                    )
                }
            }
        }
    }
}