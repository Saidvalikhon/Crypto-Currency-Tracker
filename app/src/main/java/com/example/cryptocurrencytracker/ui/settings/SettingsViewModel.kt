package com.example.cryptocurrencytracker.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cryptocurrencytracker.domain.model.AppCurrency
import com.example.cryptocurrencytracker.domain.model.AppError
import com.example.cryptocurrencytracker.domain.model.RefreshInterval
import com.example.cryptocurrencytracker.domain.model.SortOrder
import com.example.cryptocurrencytracker.domain.model.ThemeMode
import com.example.cryptocurrencytracker.domain.repository.SettingsRepository
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<SettingsEvent>(
        replay = 0,
        extraBufferCapacity = 1
    )
    val events: SharedFlow<SettingsEvent> = _events.asSharedFlow()

    init {
        viewModelScope.launch {
            settingsRepository.settings.collect { settings ->
                _uiState.update { it.copy(settings = settings, isLoaded = true) }
            }
        }
    }

    fun onCurrencySelected(currency: AppCurrency) = write {
        settingsRepository.setCurrency(currency)
    }

    fun onIntervalSelected(interval: RefreshInterval) = write {
        settingsRepository.setRefreshInterval(interval)
    }

    fun onSortOrderSelected(order: SortOrder) = write {
        settingsRepository.setSortOrder(order)
    }

    fun onThemeSelected(mode: ThemeMode) = write {
        settingsRepository.setThemeMode(mode)
    }

    fun onFavoritesOnlyChange(enabled: Boolean) = write {
        settingsRepository.setFavoritesOnly(enabled)
    }

    private fun write(block: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                block()
            } catch (e: CancellationException) {
                throw e
            } catch (e: AppError) {
                _events.tryEmit(SettingsEvent.ShowError(e))
            } catch (e: Exception) {
                _events.tryEmit(SettingsEvent.ShowError(AppError.Unknown(e)))
            }
        }
    }
}