package com.simats.nritahub.ui.adavu

import com.simats.nritahub.data.remote.dto.AdavuAttemptDto
import com.simats.nritahub.data.remote.dto.AdavuCriterionDto
import com.simats.nritahub.data.remote.dto.AdavuItemDto
import com.simats.nritahub.data.remote.dto.AdavuStepDto

sealed interface AdavuDetailNavigationEvent {
    data object None : AdavuDetailNavigationEvent
    data object NavigateBack : AdavuDetailNavigationEvent
}

data class AdavuDetailUiState(
    val adavuId: Int = 0,
    val adavu: AdavuItemDto? = null,
    val steps: List<AdavuStepDto> = emptyList(),
    val criteria: List<AdavuCriterionDto> = emptyList(),
    val recentAttempts: List<AdavuAttemptDto> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val navigationEvent: AdavuDetailNavigationEvent = AdavuDetailNavigationEvent.None
)
