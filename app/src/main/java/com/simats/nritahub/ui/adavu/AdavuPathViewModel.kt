package com.simats.nritahub.ui.adavu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.nritahub.data.remote.dto.AdavuItemDto
import com.simats.nritahub.data.repository.AdavuRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AdavuPathViewModel(
    private val adavuRepository: AdavuRepository = AdavuRepository(),
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.Main.immediate,
    autoLoad: Boolean = true
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdavuPathUiState())
    val uiState: StateFlow<AdavuPathUiState> = _uiState.asStateFlow()

    init {
        if (autoLoad) {
            loadAdavuProgression()
        }
    }

    fun loadAdavuProgression() {
        viewModelScope.launch(ioDispatcher) {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, lockAlertMessage = null) }
            adavuRepository.listAdavus()
                .onSuccess { response ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = null,
                            summary = response.summary,
                            adavus = response.adavus
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.localizedMessage ?: "Failed to load guided Adavus."
                        )
                    }
                }
        }
    }

    fun onAdavuClicked(item: AdavuItemDto) {
        if (item.isUnlocked && item.isActive) {
            _uiState.update {
                it.copy(
                    lockAlertMessage = null,
                    navigationEvent = AdavuPathNavigationEvent.OpenAdavuDetail(item.id)
                )
            }
        } else {
            val msg = item.unlockReason.ifBlank {
                "Earn at least ${item.minStarsToUnlock} stars on the previous Adavu to unlock ${item.name}."
            }
            _uiState.update { it.copy(lockAlertMessage = msg) }
        }
    }

    fun onBackClicked() {
        _uiState.update { it.copy(navigationEvent = AdavuPathNavigationEvent.NavigateBack) }
    }

    fun onNavigationHandled() {
        _uiState.update { it.copy(navigationEvent = AdavuPathNavigationEvent.None) }
    }
}
