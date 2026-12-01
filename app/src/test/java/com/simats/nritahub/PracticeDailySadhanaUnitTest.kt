package com.simats.nritahub

import com.simats.nritahub.data.remote.dto.HomeworkItemDto
import com.simats.nritahub.data.remote.dto.ReferenceVideoDto
import com.simats.nritahub.data.remote.dto.StudentSubmissionSummaryDto
import com.simats.nritahub.ui.home.StudentHomeUiState
import com.simats.nritahub.ui.practice.PracticeLibraryUiState
import com.simats.nritahub.ui.practice.mapHomeworkListToDailySadhana
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PracticeDailySadhanaUnitTest {

    @Test
    fun testPracticeLibraryUiStateHasCleanTitleAndNoHardcodedSlokasOrReferences() {
        val state = PracticeLibraryUiState()
        assertEquals("Practice at your pace", state.title)
        assertFalse(state.title.contains(","))
        assertEquals("Your daily sadhana", state.subtitle)
        assertTrue(state.assignedItems.isEmpty())
    }

    @Test
    fun testStudentHomeUiStateUsesEmptySadhanaFallbackBeforeLiveLoad() {
        val state = StudentHomeUiState()
        assertEquals("No practice tasks assigned yet.", state.sadhanaTitle)
        assertEquals("Your instructor's assigned practice will appear here.", state.sadhanaSubtitle)
        assertFalse(state.sadhanaTitle.contains("Steady steps", ignoreCase = true))
    }

    @Test
    fun testMapHomeworkListToDailySadhanaSharesSingleSourceWithReviewAndReferenceStatus() {
        val assignments = listOf(
            HomeworkItemDto(
                id = 11,
                batchId = 1,
                instructorId = 11,
                title = "Tattadavu",
                topic = "1 - 8 steps",
                description = "Record all thattadavu in one full video",
                dueDate = "2026-11-23",
                batchName = "Bharatanatyam - Foundation F1",
                instructorName = "Meera Iyer",
                isSubmitted = true,
                mySubmission = StudentSubmissionSummaryDto(
                    id = 19,
                    status = "Reviewed"
                ),
                reference = ReferenceVideoDto(
                    id = 3,
                    title = "Tattadavu 1 - 8 steps",
                    category = "Tatta Adavu"
                )
            ),
            HomeworkItemDto(
                id = 10,
                batchId = 1,
                instructorId = 11,
                title = "Tatta Adavu Posture & Rhythm"
            ),
            HomeworkItemDto(
                id = 9,
                batchId = 1,
                instructorId = 11,
                title = "Tattadavu 1 Practice"
            )
        )

        val mapped = mapHomeworkListToDailySadhana(assignments)

        assertEquals(1, mapped.size)
        val item = mapped[0]
        assertEquals(11, item.homeworkId)
        assertEquals("Tattadavu", item.title)
        assertEquals("1 - 8 steps", item.topicOrStyle)
        assertEquals("Record all thattadavu in one full video", item.description)
        assertEquals(
            "Assigned by Meera Iyer · Bharatanatyam - Foundation F1 · Due 2026-11-23",
            item.metaLine
        )
        assertTrue(item.isSubmitted)
        assertEquals("Reviewed", item.submissionStatus)
        assertTrue(item.hasReferenceVideo)
    }

    @Test
    fun testMapHomeworkListToDailySadhanaReturnsEmptyWhenNoAssignmentsExist() {
        val mapped = mapHomeworkListToDailySadhana(emptyList())
        assertTrue(mapped.isEmpty())
    }
}
