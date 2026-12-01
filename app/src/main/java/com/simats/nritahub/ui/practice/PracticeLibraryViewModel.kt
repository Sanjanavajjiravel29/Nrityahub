package com.simats.nritahub.ui.practice

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.nritahub.data.repository.HomeworkRepository
import com.simats.nritahub.ui.home.HomeTab
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PracticeLibraryViewModel(
    private val homeworkRepository: HomeworkRepository = HomeworkRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(PracticeLibraryUiState())
    val uiState: StateFlow<PracticeLibraryUiState> = _uiState.asStateFlow()

    init {
        loadDailySadhana()
    }

    fun loadDailySadhana() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = homeworkRepository.listHomework()
            result.onSuccess { response ->
                val items = mapHomeworkListToDailySadhana(response.homework)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = null,
                        assignedItems = items
                    )
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = error.localizedMessage ?: "Failed to load assigned practice."
                    )
                }
            }
        }
    }

    fun onAssignmentClicked(homeworkId: Int) {
        _uiState.update {
            it.copy(navigationEvent = PracticeLibraryNavigationEvent.OpenAssignment(homeworkId))
        }
    }

    fun onTabSelected(tab: HomeTab) {
        if (tab == HomeTab.HOME) {
            _uiState.update { it.copy(navigationEvent = PracticeLibraryNavigationEvent.NavigateToHome) }
        } else {
            _uiState.update { it.copy(selectedTab = tab) }
        }
    }

    fun onNavigationHandled() {
        _uiState.update { it.copy(navigationEvent = PracticeLibraryNavigationEvent.None) }
    }
}
