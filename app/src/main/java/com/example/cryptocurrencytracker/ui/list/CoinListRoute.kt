package com.example.cryptocurrencytracker.ui.list

import androidx.activity.compose.BackHandler
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.example.cryptocurrencytracker.R
import com.example.cryptocurrencytracker.ui.common.toMessage
import kotlinx.coroutines.launch

@Composable
fun CoinListRoute(
    viewModel: CoinListViewModel,
    onNavigateToDetails: (String) -> Unit,
    onNavigateToSettings: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val focusManager = LocalFocusManager.current

    // Системная «Назад» сначала закрывает поиск. Пока поле пустое, обработчик
    // выключен, и «Назад» идёт в навигацию.
    BackHandler(enabled = state.query.isNotEmpty()) {
        viewModel.onQueryChange("")
        focusManager.clearFocus()
    }

    // Автообновление работает, только пока экран виден: lifecycleOwner здесь это запись
    // списка в навигации, и она STARTED лишь когда список наверху стека, а приложение
    // на переднем плане. Уход в детали, настройки или фон отменяет цикл.
    LaunchedEffect(viewModel, lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.runAutoRefresh()
        }
    }

    LaunchedEffect(viewModel, lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.events.collect { event ->
                when (event) {
                    is CoinListEvent.ShowError -> {
                        // launch: showSnackbar приостанавливается до закрытия Snackbar,
                        // а сбор событий блокироваться не должен, иначе навигация «залипнет»
                        launch {
                            val result = snackbarHostState.showSnackbar(
                                message = event.error.toMessage(context),
                                actionLabel = context.getString(R.string.action_retry),
                                duration = SnackbarDuration.Short
                            )
                            if (result == SnackbarResult.ActionPerformed) {
                                viewModel.refresh()
                            }
                        }
                    }

                    is CoinListEvent.NavigateToDetails -> onNavigateToDetails(event.coinId)

                    CoinListEvent.NavigateToSettings -> onNavigateToSettings()
                }
            }
        }
    }

    CoinListScreen(
        state = state,
        onRetry = viewModel::refresh,
        onCoinClick = viewModel::onCoinClick,
        onQueryChange = viewModel::onQueryChange,
        onFavoriteClick = viewModel::onFavoriteClick,
        onSettingsClick = viewModel::onSettingsClick,
        snackbarHostState = snackbarHostState
    )
}