package com.simats.nritahub.ui.adavu

import com.simats.nritahub.data.remote.dto.AdavuCurriculumSummaryDto
import com.simats.nritahub.data.remote.dto.AdavuItemDto

sealed interface AdavuPathNavigationEvent {
    data object None : AdavuPathNavigationEvent
    data object NavigateBack : AdavuPathNavigationEvent
    data class OpenAdavuDetail(val adavuId: Int) : AdavuPathNavigationEvent
}

data class AdavuPathUiState(
    val title: String = "Guided Adavu Learning",
    val subtitle: String = "Master foundational Bharatanatyam adavus step by step",
    val summary: AdavuCurriculumSummaryDto? = null,
    val adavus: List<AdavuItemDto> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val lockAlertMessage: String? = null,
    val navigationEvent: AdavuPathNavigationEvent = AdavuPathNavigationEvent.None
)
