package com.simats.nritahub.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.nritahub.data.repository.AttendanceRepository
import com.simats.nritahub.data.repository.AuthRepository
import com.simats.nritahub.data.repository.FeeRepository
import com.simats.nritahub.data.repository.HomeworkRepository
import com.simats.nritahub.ui.practice.mapHomeworkListToDailySadhana
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class StudentHomeViewModel(
    private val homeworkRepository: HomeworkRepository = HomeworkRepository(),
    private val authRepository: AuthRepository = AuthRepository(),
    private val attendanceRepository: AttendanceRepository = AttendanceRepository(),
    private val feeRepository: FeeRepository = FeeRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(StudentHomeUiState())
    val uiState: StateFlow<StudentHomeUiState> = _uiState.asStateFlow()

    init {
        loadStudentDashboard()
    }

    fun loadDailySadhana() {
        loadStudentDashboard()
    }

    fun loadStudentDashboard() {
        viewModelScope.launch {
            _uiState.update { it.copy(title = "Namaskaram", isSadhanaLoading = true) }

            coroutineScope {
                val profileDeferred = async { authRepository.fetchProfile() }
                val attendanceDeferred = async { attendanceRepository.getStudentAttendance() }
                val feesDeferred = async { feeRepository.listFees(type = "student_fee") }
                val homeworkDeferred = async { homeworkRepository.listHomework() }
                val submissionsDeferred = async { homeworkRepository.listSubmissions() }

                val profileResult = profileDeferred.await()
                val attendanceResult = attendanceDeferred.await()
                val feesResult = feesDeferred.await()
                val homeworkResult = homeworkDeferred.await()
                val submissionsResult = submissionsDeferred.await()

                _uiState.update { current ->
                    var next = current.copy(title = "Namaskaram", isSadhanaLoading = false)

                    profileResult.onSuccess { profile ->
                        val initials = profile.initials?.takeIf { it.isNotBlank() }
                            ?: computeInitials(profile.fullName)
                        val batches = profile.enrolledBatches
                        val tagline = when {
                            batches.size > 1 -> {
                                val style = batches.firstOrNull()?.danceStyle?.takeIf { it.isNotBlank() } ?: "Student"
                                val names = batches.mapNotNull { it.batchName?.takeIf { n -> n.isNotBlank() } }.joinToString(", ")
                                listOf(style, names).filter { it.isNotBlank() }.joinToString(" · ")
                            }
                            batches.size == 1 -> {
                                val b = batches.first()
                                listOfNotNull(
                                    b.danceStyle?.takeIf { it.isNotBlank() },
                                    b.batchName?.takeIf { it.isNotBlank() }
                                ).joinToString(" · ").ifBlank { "Enrolled Student" }
                            }
                            else -> {
                                listOfNotNull(
                                    profile.danceStyle?.takeIf { it.isNotBlank() },
                                    profile.batchName?.takeIf { it.isNotBlank() }
                                ).joinToString(" · ").ifBlank { "No batch assigned yet" }
                            }
                        }

                        val scheduleCards = when {
                            batches.isNotEmpty() -> batches.map { b ->
                                StudentScheduleCardItem(
                                    batchName = b.batchName?.takeIf { it.isNotBlank() } ?: "Enrolled Batch",
                                    classDaysText = formatRecurringDaysFull(b.days),
                                    timingText = formatTimeRange(b.startTime, b.endTime).orEmpty(),
                                    studioText = b.studio?.takeIf { it.isNotBlank() }.orEmpty(),
                                    instructorText = b.instructorName?.takeIf { it.isNotBlank() }?.let { "Instructor: $it" }.orEmpty()
                                )
                            }
                            !profile.batchName.isNullOrBlank() -> listOf(
                                StudentScheduleCardItem(
                                    batchName = profile.batchName,
                                    classDaysText = formatRecurringDaysFull(profile.days),
                                    timingText = formatTimeRange(profile.startTime, profile.endTime).orEmpty(),
                                    studioText = profile.studio?.takeIf { it.isNotBlank() }.orEmpty(),
                                    instructorText = profile.instructorName?.takeIf { it.isNotBlank() }?.let { "Instructor: $it" }.orEmpty()
                                )
                            )
                            else -> emptyList()
                        }

                        val primaryCard = scheduleCards.firstOrNull()
                        next = next.copy(
                            studentInitials = initials,
                            studentTagline = tagline,
                            nextClassBadge = "CLASS SCHEDULE",
                            nextClassDate = primaryCard?.classDaysText ?: "",
                            nextClassTitle = primaryCard?.batchName ?: "No class schedule assigned",
                            nextClassReminderText = primaryCard?.timingText ?: "",
                            nextClassNoteText = primaryCard?.let {
                                listOf(it.studioText, it.instructorText).filter { s -> s.isNotBlank() }.joinToString(" · ")
                            } ?: "Schedule information is not available for your account yet.",
                            scheduleCards = scheduleCards,
                            scheduleEmptyMessage = if (scheduleCards.isEmpty()) {
                                "No recurring class schedule assigned yet. Contact your academy administrator for batch details."
                            } else {
                                ""
                            }
                        )
                    }.onFailure {
                        next = next.copy(
                            studentTagline = "Student Dashboard",
                            nextClassBadge = "CLASS SCHEDULE",
                            nextClassDate = "",
                            nextClassTitle = "Unable to load schedule",
                            nextClassReminderText = "",
                            nextClassNoteText = "",
                            scheduleCards = emptyList(),
                            scheduleEmptyMessage = "Unable to load class schedule right now. Tap View class details to retry."
                        )
                    }

                    attendanceResult.onSuccess { att ->
                        if (att.totalClasses > 0) {
                            val pctText = att.percentageText.takeIf { it.isNotBlank() && it != "--" }
                                ?: "${att.percentage}%"
                            next = next.copy(
                                attendancePercentage = pctText,
                                attendanceRatio = "Attendance · ${att.presentClasses}/${att.totalClasses}",
                                attendanceSummaryText = "$pctText attendance · ${att.presentClasses} of ${att.totalClasses} classes attended"
                            )
                        } else {
                            next = next.copy(
                                attendancePercentage = "--",
                                attendanceRatio = "No classes yet",
                                attendanceSummaryText = "No attendance recorded yet"
                            )
                        }
                    }.onFailure {
                        next = next.copy(
                            attendancePercentage = "--",
                            attendanceRatio = "Attendance",
                            attendanceSummaryText = "Tap to view attendance record"
                        )
                    }

                    feesResult.onSuccess { feeResp ->
                        val allFees = feeResp.studentFees.ifEmpty { feeResp.records }
                        val currentPeriod = feeResp.billingPeriod?.takeIf { it.isNotBlank() } ?: "2026-12"
                        val currentLabel = feeResp.periodLabel?.takeIf { it.isNotBlank() } ?: "December 2026"
                        val currentPeriodFees = allFees.filter {
                            it.billingPeriod.equals(currentPeriod, ignoreCase = true) ||
                                it.title.contains(currentLabel, ignoreCase = true)
                        }
                        val scopeFees = if (currentPeriodFees.isNotEmpty()) currentPeriodFees else allFees
                        val unpaid = scopeFees.firstOrNull { !it.isPaid && !it.status.equals("paid", ignoreCase = true) }
                        val paid = scopeFees.firstOrNull { it.isPaid || it.status.equals("paid", ignoreCase = true) }
                        val summary = when {
                            unpaid != null -> {
                                val title = unpaid.title.takeIf { it.isNotBlank() } ?: "$currentLabel Tuition"
                                val duePart = if (!unpaid.dueDate.isNullOrBlank()) "due ${unpaid.dueDate}" else unpaid.status
                                "$title · ${unpaid.amount} · $duePart"
                            }
                            paid != null -> {
                                val title = paid.title.takeIf { it.isNotBlank() } ?: "$currentLabel Tuition"
                                "$title · ${paid.amount} · Paid"
                            }
                            else -> "No fee invoices for $currentLabel"
                        }
                        next = next.copy(feeSummaryText = summary)
                    }.onFailure {
                        next = next.copy(feeSummaryText = "Tap to view fee invoices")
                    }

                    homeworkResult.onSuccess { hwResp ->
                        val items = mapHomeworkListToDailySadhana(hwResp.homework)
                        val primary = items.firstOrNull()
                        val submittedCount = hwResp.homework.count { it.isSubmitted == true }
                        val totalHw = hwResp.homework.size
                        next = if (primary != null) {
                            val subtitle = listOf(primary.topicOrStyle, primary.metaLine)
                                .filter { it.isNotBlank() }
                                .joinToString(" · ")
                            next.copy(
                                sadhanaHomeworkId = primary.homeworkId,
                                sadhanaTitle = primary.title,
                                sadhanaSubtitle = subtitle.ifBlank { primary.description },
                                sadhanaStatus = primary.submissionStatus ?: "Assigned",
                                practiceWeeklyScore = "$submittedCount/$totalHw",
                                practiceWeeklyLabel = "Practice completed"
                            )
                        } else {
                            next.copy(
                                sadhanaHomeworkId = null,
                                sadhanaTitle = "No practice tasks assigned yet.",
                                sadhanaSubtitle = "Your instructor's assigned practice will appear here.",
                                sadhanaStatus = null,
                                practiceWeeklyScore = "0/0",
                                practiceWeeklyLabel = "No tasks assigned"
                            )
                        }
                    }

                    submissionsResult.onSuccess { subResp ->
                        val latestReviewed = subResp.submissions.firstOrNull {
                            it.hasReview == true || (!it.feedback.isNullOrBlank() && it.status.equals("Reviewed", ignoreCase = true))
                        }
                        val feedbackDisplay = if (latestReviewed != null && !latestReviewed.feedback.isNullOrBlank()) {
                            val cleanFeedback = latestReviewed.feedback
                                .substringBefore("[AI-Observed")
                                .trim()
                                .ifBlank { latestReviewed.feedback.trim() }
                            val reviewer = latestReviewed.reviewerName?.takeIf { it.isNotBlank() } ?: "Instructor"
                            "$reviewer: \"$cleanFeedback\""
                        } else {
                            "No instructor feedback yet. Submit your practice video to receive guidance."
                        }
                        next = next.copy(instructorFeedback = feedbackDisplay)
                    }

                    next
                }
            }
        }
    }

    private fun computeInitials(fullName: String): String {
        val parts = fullName.trim().split("\\s+".toRegex()).filter { it.isNotBlank() }
        return when {
            parts.size >= 2 -> "${parts[0].first().uppercase()}${parts[1].first().uppercase()}"
            parts.isNotEmpty() -> parts[0].take(2).uppercase()
            else -> "ST"
        }
    }

    private fun formatTimeRange(start: String?, end: String?): String? {
        val s = start?.takeIf { it.isNotBlank() }
        val e = end?.takeIf { it.isNotBlank() }
        return when {
            s != null && e != null -> "$s – $e"
            s != null -> s
            else -> null
        }
    }

    private fun formatRecurringDaysFull(rawDays: String?): String {
        val cleaned = rawDays?.trim().orEmpty()
        if (cleaned.isEmpty()) return ""
        val dayMap = mapOf(
            "mon" to "Monday", "monday" to "Monday",
            "tue" to "Tuesday", "tues" to "Tuesday", "tuesday" to "Tuesday",
            "wed" to "Wednesday", "wednesday" to "Wednesday",
            "thu" to "Thursday", "thur" to "Thursday", "thurs" to "Thursday", "thursday" to "Thursday",
            "fri" to "Friday", "friday" to "Friday",
            "sat" to "Saturday", "saturday" to "Saturday",
            "sun" to "Sunday", "sunday" to "Sunday"
        )
        return cleaned.split(",", "·", "&", "/")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .joinToString(" · ") { token ->
                dayMap[token.lowercase()] ?: token
            }
    }

    fun onTabSelected(tab: HomeTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun onViewClassDetailsClicked() {
        _uiState.update { it.copy(navigationEvent = StudentHomeNavigationEvent.ViewClassDetails) }
    }

    fun onOpenSadhanaClicked() {
        val hwId = _uiState.value.sadhanaHomeworkId
        _uiState.update { it.copy(navigationEvent = StudentHomeNavigationEvent.OpenSadhana(hwId)) }
    }

    fun onExploreEventsClicked() {
        _uiState.update { it.copy(navigationEvent = StudentHomeNavigationEvent.ExploreEvents) }
    }

    fun onNotificationsClicked() {
        _uiState.update { it.copy(navigationEvent = StudentHomeNavigationEvent.NotificationsClicked) }
    }

    fun onNavigationHandled() {
        _uiState.update { it.copy(navigationEvent = StudentHomeNavigationEvent.None) }
    }
}
