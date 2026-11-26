package com.example.cryptocurrencytracker.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cryptocurrencytracker.domain.model.AppCurrency
import com.example.cryptocurrencytracker.domain.model.AppError
import com.example.cryptocurrencytracker.domain.model.AppSettings
import com.example.cryptocurrencytracker.domain.model.Coin
import com.example.cryptocurrencytracker.domain.model.SortOrder
import com.example.cryptocurrencytracker.domain.repository.CoinRepository
import com.example.cryptocurrencytracker.domain.repository.SettingsRepository
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val SEARCH_DEBOUNCE_MS = 300L
private const val MILLIS_IN_SECOND = 1_000L

// Всё, что список берёт из базы и настроек, одним снимком
private data class ListSnapshot(
    val coins: List<Coin>,
    val favoritesOnly: Boolean,
    val hasAnyData: Boolean
)

class CoinListViewModel(
    private val repository: CoinRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CoinListUiState())
    val uiState: StateFlow<CoinListUiState> = _uiState.asStateFlow()

    // Одноразовые события: ошибки для Snackbar и команды навигации
    private val _events = MutableSharedFlow<CoinListEvent>(
        replay = 0,
        extraBufferCapacity = 1
    )
    val events: SharedFlow<CoinListEvent> = _events.asSharedFlow()

    // Валюта, по которой идёт загрузка; обновляется из настроек
    private var currency: AppCurrency = AppCurrency.USD

    private var refreshJob: Job? = null

    init {
        observeCoins()
        observeCurrency()
    }

    fun onQueryChange(value: String) {
        _uiState.update { it.copy(query = value) }
    }

    // ViewModel решает, куда идти, и сообщает об этом событием. NavController она не знает.
    fun onCoinClick(coinId: String) {
        _events.tryEmit(CoinListEvent.NavigateToDetails(coinId))
    }

    fun onSettingsClick() {
        _events.tryEmit(CoinListEvent.NavigateToSettings)
    }

    // isFavorite: какое значение нужно установить (а не «переключить»)
    fun onFavoriteClick(coinId: String, isFavorite: Boolean) {
        viewModelScope.launch {
            try {
                repository.setFavorite(coinId, isFavorite)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _events.tryEmit(CoinListEvent.ShowError(e.asAppError()))
            }
        }
    }

    // Подписка на Room и настройки: монеты, избранное, поиск, валюта, сортировка, фильтр
    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    private fun observeCoins() {
        val settingsFlow = settingsRepository.settings
            .catch { e ->
                reportError(e.asAppError())
                emit(AppSettings())
            }

        val currencyFlow = settingsFlow
            .map { it.currency }
            .distinctUntilChanged()

        val queryFlow = _uiState
            .map { it.query.trim() }
            .distinctUntilChanged()
            // пустой запрос (старт или очистка поля) применяется сразу
            .debounce { searchQuery -> if (searchQuery.isEmpty()) 0L else SEARCH_DEBOUNCE_MS }

        // Валюта входит в ключ подписки: при её смене старая подписка отменяется
        val coinsFlow = combine(queryFlow, currencyFlow) { searchQuery, selectedCurrency ->
            searchQuery to selectedCurrency
        }.flatMapLatest { (searchQuery, selectedCurrency) ->
            repository.observeCoins(searchQuery, selectedCurrency)
                .catch { e ->
                    reportError(e.asAppError())
                    emit(emptyList())
                }
        }

        val hasDataFlow = currencyFlow
            .flatMapLatest { selectedCurrency -> repository.observeHasCoins(selectedCurrency) }
            .catch { e ->
                reportError(e.asAppError())
                emit(false)
            }

        // Если таблица избранного недоступна, список всё равно показываем (без звёзд)
        val favoriteIdsFlow = repository.observeFavoriteIds()
            .catch { e ->
                reportError(e.asAppError())
                emit(emptySet())
            }

        viewModelScope.launch {
            combine(
                coinsFlow,
                favoriteIdsFlow,
                settingsFlow,
                hasDataFlow
            ) { coins, favoriteIds, settings, hasAnyData ->
                val marked = coins.map { coin -> coin.copy(isFavorite = coin.id in favoriteIds) }
                val filtered = if (settings.favoritesOnly) marked.filter { it.isFavorite } else marked
                ListSnapshot(
                    coins = filtered.sortedWith(settings.sortOrder.comparator()),
                    favoritesOnly = settings.favoritesOnly,
                    hasAnyData = hasAnyData
                )
            }.collect { snapshot ->
                _uiState.update { state ->
                    state.copy(
                        coins = snapshot.coins,
                        favoritesOnly = snapshot.favoritesOnly,
                        hasAnyData = snapshot.hasAnyData,
                        hasLoadedOnce = true,
                        // данные появились: полноэкранная ошибка больше не нужна
                        error = if (snapshot.hasAnyData) null else state.error
                    )
                }
            }
        }
    }

    // Каждая смена валюты (и первое значение при старте) запускает новую загрузку
    private fun observeCurrency() {
        viewModelScope.launch {
            settingsRepository.settings
                .map { it.currency }
                .catch { emit(AppCurrency.USD) }
                .distinctUntilChanged()
                .collect { selectedCurrency ->
                    currency = selectedCurrency
                    startRefresh(restart = true)
                }
        }
    }

    // Автообновление. Функция не возвращается: её запускает экран внутри
    // repeatOnLifecycle(STARTED), и она отменяется, когда список перестаёт быть виден
    // (детали, настройки, фон), а при возврате запускается заново.
    @OptIn(ExperimentalCoroutinesApi::class)
    suspend fun runAutoRefresh() {
        settingsRepository.settings
            .map { it.refreshInterval }
            .catch { emit(AppSettings().refreshInterval) }
            .distinctUntilChanged()
            // новый интервал отменяет старый таймер и запускает новый
            .flatMapLatest { interval -> tickerFlow(interval.seconds * MILLIS_IN_SECOND) }
            .collect { startRefresh(restart = false, silent = true) }
    }

    // Бесконечный поток «тиков» с паузой между ними. Останавливается отменой.
    private fun tickerFlow(periodMs: Long): Flow<Unit> = flow {
        while (true) {
            delay(periodMs)
            emit(Unit)
        }
    }

    // Повторная загрузка (Retry, Snackbar): уже идущая загрузка не дублируется
    fun refresh() {
        startRefresh(restart = false)
    }

    // silent = true для фоновых тиков: не трогают показанную ошибку и не беспокоят
    // пользователя Snackbar, пока на экране есть данные
    private fun startRefresh(restart: Boolean, silent: Boolean = false) {
        if (!restart && refreshJob?.isActive == true) return

        val previous = refreshJob
        refreshJob = viewModelScope.launch {
            // cancelAndJoin: отменённая загрузка должна полностью завершиться, включая finally,
            // иначе она сбросит isLoading уже после того, как новая его включила
            previous?.cancelAndJoin()

            _uiState.update { state ->
                if (silent) state.copy(isLoading = true) else state.copy(isLoading = true, error = null)
            }
            try {
                repository.refresh(currency)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                reportRefreshError(e.asAppError(), silent)
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    // Ждём первый снимок, чтобы не принять «ещё не пришло» за «данных нет»
    private suspend fun reportRefreshError(error: AppError, silent: Boolean) {
        _uiState.first { it.hasLoadedOnce }
        // фоновое обновление молчит, пока на экране есть данные
        if (silent && _uiState.value.hasAnyData) return
        reportError(error)
    }

    private fun reportError(error: AppError) {
        if (_uiState.value.hasAnyData) {
            _events.tryEmit(CoinListEvent.ShowError(error))
        } else {
            _uiState.update { it.copy(error = error) }
        }
    }

    private fun SortOrder.comparator(): Comparator<Coin> = when (this) {
        SortOrder.MARKET_CAP -> compareBy<Coin> { it.marketCapRank == 0 }.thenBy { it.marketCapRank }
        SortOrder.PRICE -> compareByDescending<Coin> { it.price }
        SortOrder.NAME -> compareBy<Coin, String>(String.CASE_INSENSITIVE_ORDER) { it.name }
    }

    private fun Throwable.asAppError(): AppError = this as? AppError ?: AppError.Unknown(this)
}