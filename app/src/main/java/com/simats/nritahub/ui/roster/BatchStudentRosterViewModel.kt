package com.simats.nritahub.ui.roster

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.nritahub.data.remote.dto.UserDto
import com.simats.nritahub.data.repository.AdminRepository
import com.simats.nritahub.ui.instructor.InstructorTab
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal fun resolveStudentNavigationEvent(
    student: StudentRosterItem,
    activeBatchName: String?
): BatchStudentRosterNavigationEvent? {
    val studentId = student.numericId ?: return null
    if (studentId <= 0) return null
    return BatchStudentRosterNavigationEvent.StudentClicked(
        studentId = studentId,
        studentName = student.name,
        batchName = activeBatchName
    )
}

class BatchStudentRosterViewModel(
    private val adminRepository: AdminRepository = AdminRepository(),
    initialBatchId: Int? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        BatchStudentRosterUiState(selectedBatchId = initialBatchId?.toString() ?: "")
    )
    val uiState: StateFlow<BatchStudentRosterUiState> = _uiState.asStateFlow()

    private var preferredBatchId: Int? = initialBatchId

    init {
        fetchInstructorBatches()
    }

    fun setInitialBatchIfNeeded(batchId: Int?) {
        if (batchId == null || batchId == preferredBatchId) return
        preferredBatchId = batchId
        val targetId = batchId.toString()
        val hasBatch = _uiState.value.batches.any { it.id == targetId }
        if (hasBatch && _uiState.value.selectedBatchId != targetId) {
            onBatchSelected(targetId)
        }
    }

    fun fetchInstructorBatches() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = adminRepository.listBatches()
            result.onSuccess { batches ->
                val batchInfos = batches.map { b ->
                    val count = b.enrolledCount ?: 0
                    val countWord = if (count == 1) "student" else "students"
                    BatchInfo(
                        id = b.id.toString(),
                        title = b.batchName,
                        schedule = b.schedule ?: "${b.days ?: ""} · ${b.startTime ?: ""}".trim(' ', '·'),
                        studentCountBadge = "$count $countWord",
                        studioBadge = b.studio ?: "Studio 1",
                        numericId = b.id
                    )
                }

                val desiredId = preferredBatchId?.toString() ?: _uiState.value.selectedBatchId
                val selectedBatch = batchInfos.find { it.id == desiredId } ?: batchInfos.firstOrNull()

                _uiState.update { current ->
                    current.copy(
                        batches = batchInfos,
                        selectedBatchId = selectedBatch?.id ?: "",
                        isLoading = false
                    )
                }

                selectedBatch?.numericId?.let { fetchBatchStudents(it) }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = error.localizedMessage ?: "Failed to load assigned batches."
                    )
                }
            }
        }
    }

    fun fetchBatchStudents(batchId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingStudents = true) }
            val result = adminRepository.getBatch(batchId)
            result.onSuccess { details ->
                val students = details.students
                    .map { it.toStudentRosterItem() }
                    .sortedBy { it.name.lowercase() }
                val countWord = if (students.size == 1) "student" else "students"
                _uiState.update { current ->
                    val updatedBatches = current.batches.map { b ->
                        if (b.numericId == batchId) {
                            b.copy(studentCountBadge = "${students.size} $countWord")
                        } else {
                            b
                        }
                    }
                    current.copy(
                        isLoadingStudents = false,
                        batches = updatedBatches,
                        batchStudents = students
                    )
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isLoadingStudents = false,
                        errorMessage = error.localizedMessage ?: "Failed to load batch students."
                    )
                }
            }
        }
    }

    fun onBatchSelected(batchId: String) {
        preferredBatchId = batchId.toIntOrNull()
        _uiState.update { it.copy(selectedBatchId = batchId, batchStudents = emptyList(), errorMessage = null) }
        val numId = batchId.toIntOrNull()
        if (numId != null) {
            fetchBatchStudents(numId)
        }
    }

    fun onStudentClicked(student: StudentRosterItem) {
        val activeBatchName = _uiState.value.batches.find { it.id == _uiState.value.selectedBatchId }?.title
        val event = resolveStudentNavigationEvent(student, activeBatchName)
        if (event != null) {
            _uiState.update { it.copy(navigationEvent = event) }
        } else {
            _uiState.update { it.copy(errorMessage = "Student ID is missing for ${student.name}.") }
        }
    }

    fun onOpenBatchAttendanceClicked() {
        _uiState.update { it.copy(navigationEvent = BatchStudentRosterNavigationEvent.OpenBatchAttendanceClicked) }
    }

    fun onTabSelected(tab: InstructorTab) {
        val navEvent = when (tab) {
            InstructorTab.TODAY -> BatchStudentRosterNavigationEvent.NavigateToToday
            InstructorTab.REVIEWS -> BatchStudentRosterNavigationEvent.NavigateToReviews
            InstructorTab.PROFILE -> BatchStudentRosterNavigationEvent.NavigateToProfile
            InstructorTab.BATCHES -> BatchStudentRosterNavigationEvent.None
        }
        if (navEvent != BatchStudentRosterNavigationEvent.None) {
            _uiState.update { it.copy(navigationEvent = navEvent) }
        }
    }

    fun onBackClicked() {
        _uiState.update { it.copy(navigationEvent = BatchStudentRosterNavigationEvent.NavigateBack) }
    }

    fun onNavigationHandled() {
        _uiState.update { it.copy(navigationEvent = BatchStudentRosterNavigationEvent.None) }
    }

    private fun extractInitials(fullName: String): String {
        val parts = fullName.trim().split("\\s+".toRegex()).filter { it.isNotBlank() }
        return when {
            parts.isEmpty() -> "NH"
            parts.size == 1 -> parts[0].take(2).uppercase()
            else -> "${parts[0].first()}${parts[1].first()}".uppercase()
        }
    }

    private fun UserDto.toStudentRosterItem(): StudentRosterItem {
        return StudentRosterItem(
            initials = initials ?: extractInitials(fullName),
            name = fullName,
            levelAndAttendance = levelAndAttendance ?: "${batchName ?: "Foundation"} · Active",
            numericId = id,
            email = email
        )
    }
}
