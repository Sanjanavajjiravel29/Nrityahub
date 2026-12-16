package com.simats.nritahub.ui.adavu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.nritahub.data.repository.AdavuRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AdavuDetailViewModel(
    private val adavuRepository: AdavuRepository = AdavuRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdavuDetailUiState())
    val uiState: StateFlow<AdavuDetailUiState> = _uiState.asStateFlow()

    fun loadAdavuDetail(adavuId: Int) {
        if (adavuId <= 0) {
            _uiState.update { it.copy(errorMessage = "Invalid Adavu selection.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(adavuId = adavuId, isLoading = true, errorMessage = null) }
            adavuRepository.getAdavuDetail(adavuId)
                .onSuccess { response ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = null,
                            adavu = response.adavu,
                            steps = response.steps,
                            criteria = response.criteria,
                            recentAttempts = response.recentAttempts
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.localizedMessage ?: "Failed to load Adavu lesson details."
                        )
                    }
                }
        }
    }

    fun onBackClicked() {
        _uiState.update { it.copy(navigationEvent = AdavuDetailNavigationEvent.NavigateBack) }
    }

    fun onNavigationHandled() {
        _uiState.update { it.copy(navigationEvent = AdavuDetailNavigationEvent.None) }
    }
}
