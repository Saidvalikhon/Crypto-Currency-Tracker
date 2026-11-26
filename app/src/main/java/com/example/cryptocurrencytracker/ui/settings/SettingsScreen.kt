package com.example.cryptocurrencytracker.ui.settings

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.cryptocurrencytracker.R
import com.example.cryptocurrencytracker.domain.model.AppCurrency
import com.example.cryptocurrencytracker.domain.model.AppSettings
import com.example.cryptocurrencytracker.domain.model.RefreshInterval
import com.example.cryptocurrencytracker.domain.model.SortOrder
import com.example.cryptocurrencytracker.domain.model.ThemeMode
import com.example.cryptocurrencytracker.ui.components.BackTopBar
import com.example.cryptocurrencytracker.ui.components.SegmentedControl
import com.example.cryptocurrencytracker.ui.theme.CryptocurrencyTrackerTheme

@Composable
fun SettingsScreen(
    state: SettingsUiState,
    onBack: () -> Unit,
    onCurrencySelected: (AppCurrency) -> Unit,
    onIntervalSelected: (RefreshInterval) -> Unit,
    onSortOrderSelected: (SortOrder) -> Unit,
    onThemeSelected: (ThemeMode) -> Unit,
    onFavoritesOnlyChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() }
) {
    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            BackTopBar(
                title = stringResource(R.string.settings_title),
                onBack = onBack
            )
        }
    ) { innerPadding ->
        if (state.isLoaded) {
            val settings = state.settings

            Column(
                verticalArrangement = Arrangement.spacedBy(24.dp),
                modifier = Modifier
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                SettingsSection(title = stringResource(R.string.settings_currency)) {
                    SegmentedControl(
                        options = AppCurrency.values().toList(),
                        selected = settings.currency,
                        label = { it.name },
                        onSelect = onCurrencySelected
                    )
                }

                SettingsSection(title = stringResource(R.string.settings_refresh)) {
                    SegmentedControl(
                        options = RefreshInterval.values().toList(),
                        selected = settings.refreshInterval,
                        label = { stringResource(R.string.settings_interval_format, it.seconds) },
                        onSelect = onIntervalSelected
                    )
                }

                SettingsSection(title = stringResource(R.string.settings_sort)) {
                    SortOrder.values().forEach { order ->
                        RadioOptionRow(
                            label = stringResource(order.labelRes()),
                            selected = settings.sortOrder == order,
                            onClick = { onSortOrderSelected(order) }
                        )
                    }
                }

                SettingsSection(title = stringResource(R.string.settings_theme)) {
                    SegmentedControl(
                        options = ThemeMode.values().toList(),
                        selected = settings.themeMode,
                        label = { stringResource(it.labelRes()) },
                        onSelect = onThemeSelected
                    )
                }

                SwitchRow(
                    label = stringResource(R.string.settings_favorites_only),
                    checked = settings.favoritesOnly,
                    onCheckedChange = onFavoritesOnlyChange
                )
            }
        }
    }
}

private val previewState = SettingsUiState(settings = AppSettings(), isLoaded = true)

@Preview(name = "Настройки", showBackground = true)
@Composable
private fun SettingsScreenPreview() {
    CryptocurrencyTrackerTheme {
        SettingsScreen(
            state = previewState,
            onBack = {},
            onCurrencySelected = {},
            onIntervalSelected = {},
            onSortOrderSelected = {},
            onThemeSelected = {},
            onFavoritesOnlyChange = {}
        )
    }
}

@Preview(name = "Настройки (тёмная)", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SettingsScreenDarkPreview() {
    CryptocurrencyTrackerTheme {
        SettingsScreen(
            state = previewState.copy(
                settings = AppSettings(
                    currency = AppCurrency.EUR,
                    refreshInterval = RefreshInterval.SEC_60,
                    sortOrder = SortOrder.PRICE,
                    themeMode = ThemeMode.DARK,
                    favoritesOnly = true
                )
            ),
            onBack = {},
            onCurrencySelected = {},
            onIntervalSelected = {},
            onSortOrderSelected = {},
            onThemeSelected = {},
            onFavoritesOnlyChange = {}
        )
    }
}