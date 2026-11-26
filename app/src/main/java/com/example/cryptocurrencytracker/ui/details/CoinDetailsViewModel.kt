package com.example.cryptocurrencytracker.ui.details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cryptocurrencytracker.domain.model.AppCurrency
import com.example.cryptocurrencytracker.domain.model.AppError
import com.example.cryptocurrencytracker.domain.repository.CoinRepository
import com.example.cryptocurrencytracker.domain.repository.SettingsRepository
import com.example.cryptocurrencytracker.ui.navigation.Routes
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope

class CoinDetailsViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: CoinRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val coinId: String = checkNotNull(savedStateHandle.get<String>(Routes.ARG_COIN_ID)) {
        "Аргумент ${Routes.ARG_COIN_ID} не передан в маршрут"
    }

    private val _uiState = MutableStateFlow(CoinDetailsUiState())
    val uiState: StateFlow<CoinDetailsUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<CoinDetailsEvent>(
        replay = 0,
        extraBufferCapacity = 1
    )
    val events: SharedFlow<CoinDetailsEvent> = _events.asSharedFlow()

    private var loadJob: Job? = null

    init {
        observeCoin()
        load()
    }

    fun onPeriodSelected(period: ChartPeriod) {
        _uiState.update { it.copy(period = period) }
    }

    fun onFavoriteClick() {
        val coin = _uiState.value.coin ?: return
        viewModelScope.launch {
            try {
                repository.setFavorite(coin.id, !coin.isFavorite)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _events.tryEmit(CoinDetailsEvent.ShowError(e.asAppError()))
            }
        }
    }

    private fun observeCoin() {
        val coinFlow = repository.observeCoinWithHistory(coinId)
            .catch { e ->
                reportError(e.asAppError())
                emit(null)
            }

        val favoritesFlow = repository.observeFavoriteIds()
            .catch { e ->
                reportError(e.asAppError())
                emit(emptySet())
            }

        viewModelScope.launch {
            combine(coinFlow, favoritesFlow) { data, favoriteIds ->
                data?.copy(coin = data.coin.copy(isFavorite = data.coin.id in favoriteIds))
            }.collect { data ->
                _uiState.update { state ->
                    state.copy(
                        coin = data?.coin,
                        history = data?.history.orEmpty(),
                        hasLoadedOnce = true
                    )
                }
            }
        }
    }

    fun load() {
        if (loadJob?.isActive == true) return

        loadJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                // Валюта берётся из настроек в момент загрузки
                val currency = settingsRepository.settings.first().currency
                loadIndependent(currency)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                reportLoadError(e.asAppError())
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    private suspend fun loadIndependent(currency: AppCurrency) {
        supervisorScope {
            val detailsDeferred = async { repository.fetchDetails(coinId, currency) }
            val historyDeferred = async { repository.refreshHistory(coinId, currency) }

            var firstError: AppError? = null

            try {
                val details = detailsDeferred.await()
                _uiState.update { it.copy(details = details) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                firstError = e.asAppError()
            }

            try {
                historyDeferred.await()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (firstError == null) firstError = e.asAppError()
            }

            firstError?.let { throw it }
        }
    }

    private suspend fun reportLoadError(error: AppError) {
        _uiState.first { it.hasLoadedOnce }
        reportError(error)
    }

    private fun reportError(error: AppError) {
        if (_uiState.value.coin != null) {
            _events.tryEmit(CoinDetailsEvent.ShowError(error))
        } else {
            _uiState.update { it.copy(error = error) }
        }
    }

    private fun Throwable.asAppError(): AppError = this as? AppError ?: AppError.Unknown(this)
}