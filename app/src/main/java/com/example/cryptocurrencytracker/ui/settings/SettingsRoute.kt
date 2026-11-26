package com.example.cryptocurrencytracker.ui.settings

import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.example.cryptocurrencytracker.ui.common.toMessage
import kotlinx.coroutines.launch

@Composable
fun SettingsRoute(
    viewModel: SettingsViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(viewModel, lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.events.collect { event ->
                when (event) {
                    is SettingsEvent.ShowError -> {
                        launch {
                            snackbarHostState.showSnackbar(
                                message = event.error.toMessage(context),
                                duration = SnackbarDuration.Short
                            )
                        }
                    }
                }
            }
        }
    }

    SettingsScreen(
        state = state,
        onBack = onBack,
        onCurrencySelected = viewModel::onCurrencySelected,
        onIntervalSelected = viewModel::onIntervalSelected,
        onSortOrderSelected = viewModel::onSortOrderSelected,
        onThemeSelected = viewModel::onThemeSelected,
        onFavoritesOnlyChange = viewModel::onFavoritesOnlyChange,
        snackbarHostState = snackbarHostState
    )
}