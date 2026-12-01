package com.simats.nritahub.ui.practice

import com.simats.nritahub.data.remote.dto.HomeworkItemDto
import com.simats.nritahub.ui.home.HomeTab
import com.simats.nritahub.ui.submit.filterStudentPracticeAssignments

/**
 * Assigned learning item shared between Your Daily Sadhana and the Practice section.
 */
data class DailySadhanaItem(
    val homeworkId: Int,
    val title: String,
    val topicOrStyle: String,
    val description: String,
    val metaLine: String,
    val submissionStatus: String? = null,
    val isSubmitted: Boolean = false,
    val hasReferenceVideo: Boolean = false
)

internal fun mapHomeworkToDailySadhanaItem(item: HomeworkItemDto): DailySadhanaItem {
    val topic = item.topic?.trim()?.takeIf { it.isNotEmpty() }
        ?: item.danceStyle?.trim()?.takeIf { it.isNotEmpty() }
        ?: "Practice"

    val metaParts = buildList {
        item.instructorName?.trim()?.takeIf { it.isNotEmpty() }?.let { add("Assigned by $it") }
        item.batchName?.trim()?.takeIf { it.isNotEmpty() }?.let { add(it) }
        item.dueDate?.trim()?.takeIf { it.isNotEmpty() }?.let { add("Due $it") }
    }

    val status = if (item.isSubmitted == true) {
        item.mySubmission?.status?.trim()?.takeIf { it.isNotEmpty() } ?: "Submitted"
    } else {
        null
    }

    val hasRef = !item.referenceVideoFullUrl.isNullOrBlank() ||
        !item.referenceMediaFullUrl.isNullOrBlank() ||
        item.reference != null

    return DailySadhanaItem(
        homeworkId = item.id,
        title = item.title,
        topicOrStyle = topic,
        description = item.description?.trim().orEmpty(),
        metaLine = metaParts.joinToString(" · "),
        submissionStatus = status,
        isSubmitted = item.isSubmitted == true,
        hasReferenceVideo = hasRef
    )
}

internal fun mapHomeworkListToDailySadhana(assignments: List<HomeworkItemDto>): List<DailySadhanaItem> {
    return filterStudentPracticeAssignments(assignments).map(::mapHomeworkToDailySadhanaItem)
}

sealed interface PracticeLibraryNavigationEvent {
    data object None : PracticeLibraryNavigationEvent
    data object NavigateToHome : PracticeLibraryNavigationEvent
    data class OpenAssignment(val homeworkId: Int) : PracticeLibraryNavigationEvent
}

data class PracticeLibraryUiState(
    val headerNumber: String = "10",
    val title: String = "Practice at your pace",
    val subtitle: String = "Your daily sadhana",
    val assignedItems: List<DailySadhanaItem> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val selectedTab: HomeTab = HomeTab.PRACTICE,
    val navigationEvent: PracticeLibraryNavigationEvent = PracticeLibraryNavigationEvent.None
)
