package com.simats.nritahub.ui.roster

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.nritahub.data.remote.dto.UserDto
import com.simats.nritahub.data.repository.AdminRepository
import com.simats.nritahub.data.repository.AttendanceRepository
import com.simats.nritahub.data.repository.HomeworkRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal fun mapUserDtoToStudentDetailState(
    user: UserDto,
    current: StudentDetailUiState = StudentDetailUiState()
): StudentDetailUiState {
    val scheduleParts = listOfNotNull(
        user.days?.takeIf { it.isNotBlank() },
        listOfNotNull(
            user.startTime?.takeIf { it.isNotBlank() },
            user.endTime?.takeIf { it.isNotBlank() }
        ).joinToString("–").takeIf { it.isNotBlank() }
    )
    val computedInitials = user.initials?.takeIf { it.isNotBlank() } ?: run {
        val parts = user.fullName.trim().split("\\s+".toRegex()).filter { it.isNotBlank() }
        when {
            parts.isEmpty() -> "NH"
            parts.size == 1 -> parts[0].take(2).uppercase()
            else -> "${parts[0].first()}${parts[1].first()}".uppercase()
        }
    }
    return current.copy(
        studentId = user.id,
        initials = computedInitials,
        fullName = user.fullName,
        email = user.email,
        mobile = user.mobile.orEmpty(),
        username = user.username.orEmpty(),
        status = user.status?.replaceFirstChar { it.uppercase() } ?: "Active",
        batchName = user.batchName.orEmpty(),
        danceStyle = user.danceStyle.orEmpty(),
        level = user.level.orEmpty(),
        studio = user.studio.orEmpty(),
        scheduleText = scheduleParts.joinToString(" · "),
        attendancePercentageText = user.attendancePct?.let { "$it%" } ?: current.attendancePercentageText,
        attendanceClassesText = user.attendanceClassesText ?: current.attendanceClassesText,
        submissionsCount = user.submissionsCount ?: current.submissionsCount
    )
}

class StudentDetailViewModel(
    private val studentId: Int,
    private val adminRepository: AdminRepository = AdminRepository(),
    private val attendanceRepository: AttendanceRepository = AttendanceRepository(),
    private val homeworkRepository: HomeworkRepository = HomeworkRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(StudentDetailUiState(studentId = studentId, isLoading = true))
    val uiState: StateFlow<StudentDetailUiState> = _uiState.asStateFlow()

    init {
        loadStudentDetails()
    }

    fun loadStudentDetails() {
        if (studentId <= 0) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    errorMessage = "Invalid student ID."
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, isAccessDenied = false, errorMessage = null) }

            val userDeferred = async { adminRepository.getUser(studentId) }
            val attendanceDeferred = async { attendanceRepository.getStudentAttendance(studentId) }
            val submissionsDeferred = async { homeworkRepository.listSubmissions(studentId = studentId) }

            val userResult = userDeferred.await()
            val attendanceResult = attendanceDeferred.await()
            val submissionsResult = submissionsDeferred.await()

            userResult.onFailure { error ->
                val msg = error.localizedMessage ?: "Failed to load student details."
                val denied = msg.contains("Access denied", ignoreCase = true) ||
                    msg.contains("403", ignoreCase = true)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isAccessDenied = denied,
                        errorMessage = msg
                    )
                }
                return@launch
            }

            val user = userResult.getOrThrow()
            var nextState = mapUserDtoToStudentDetailState(user, _uiState.value).copy(
                isLoading = false,
                isAccessDenied = false,
                errorMessage = null
            )

            attendanceResult.onSuccess { att ->
                val records = att.records.take(6).map { rec ->
                    StudentAttendanceRecordSummary(
                        date = rec.attendanceDate,
                        status = rec.status,
                        batchName = rec.batchName ?: att.batchName ?: ""
                    )
                }
                val classesText = if (att.totalClasses > 0) {
                    "${att.presentClasses}/${att.totalClasses} classes attended"
                } else {
                    "No attendance classes recorded yet"
                }
                nextState = nextState.copy(
                    attendancePercentageText = if (att.totalClasses > 0) att.percentageText else "--",
                    attendanceClassesText = classesText,
                    presentCount = att.presentClasses,
                    absentCount = att.absentClasses,
                    excusedCount = att.excusedClasses,
                    recentAttendance = records
                )
            }

            submissionsResult.onSuccess { subResp ->
                val subs = subResp.submissions.map { sub ->
                    StudentSubmissionSummaryItem(
                        id = sub.id,
                        topic = sub.topic,
                        status = sub.status,
                        submittedAt = sub.submittedTimeFormatted ?: sub.submittedAt,
                        feedbackPreview = sub.feedback?.trim()?.takeIf { it.isNotEmpty() }
                    )
                }
                nextState = nextState.copy(
                    submissionsCount = subs.size,
                    submissions = subs
                )
            }

            _uiState.value = nextState
        }
    }

    fun onSubmissionClicked(submissionId: Int) {
        _uiState.update {
            it.copy(navigationEvent = StudentDetailNavigationEvent.OpenSubmissionReview(submissionId))
        }
    }

    fun onBackClicked() {
        _uiState.update {
            it.copy(navigationEvent = StudentDetailNavigationEvent.NavigateBack)
        }
    }

    fun onNavigationHandled() {
        _uiState.update {
            it.copy(navigationEvent = StudentDetailNavigationEvent.None)
        }
    }
}
