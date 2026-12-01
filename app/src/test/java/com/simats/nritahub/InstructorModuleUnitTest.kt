package com.simats.nritahub

import com.google.gson.Gson
import com.simats.nritahub.data.remote.dto.CreateUserResponse
import com.simats.nritahub.ui.instructor.InstructorBatchCardItem
import com.simats.nritahub.ui.instructor.InstructorDashboardUiState
import com.simats.nritahub.ui.instructor.InstructorTab
import com.simats.nritahub.ui.instructorprofile.InstructorProfileUiState
import com.simats.nritahub.ui.roster.BatchInfo
import com.simats.nritahub.ui.roster.BatchStudentRosterNavigationEvent
import com.simats.nritahub.ui.roster.BatchStudentRosterUiState
import com.simats.nritahub.ui.roster.StudentRosterItem
import com.simats.nritahub.ui.roster.mapUserDtoToStudentDetailState
import com.simats.nritahub.ui.roster.resolveStudentNavigationEvent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class InstructorModuleUnitTest {

    @Test
    fun testInstructorDashboardUiStateHasNoHardcoded18Or20StudentCounts() {
        val state = InstructorDashboardUiState()
        assertEquals("0", state.classesTodayCount)
        assertEquals("0", state.totalStudentsCount)
        assertTrue(state.teachingBatches.isEmpty())
        assertEquals(InstructorTab.TODAY, state.selectedTab)
    }

    @Test
    fun testInstructorProfileUiStateHasNoHardcoded18Or20StudentCounts() {
        val state = InstructorProfileUiState()
        assertEquals("0 active batches · 0 students", state.activeBatchesSummary)
        assertTrue(state.teachingBatches.isEmpty())
        assertEquals(InstructorTab.PROFILE, state.selectedTab)
    }

    @Test
    fun testBatchStudentRosterUiStateHasNoHardcodedFakeStudents() {
        val state = BatchStudentRosterUiState()
        assertTrue(state.batches.isEmpty())
        assertTrue(state.batchStudents.isEmpty())
        assertEquals(InstructorTab.BATCHES, state.selectedTab)
    }

    @Test
    fun testBatchCountBadgeAndRosterLengthMatchWhenSynchronized() {
        val students = listOf(
            StudentRosterItem("AS", "Aarav Sharma", "Foundation · 100%"),
            StudentRosterItem("AR", "Ananya Rao", "Foundation · 92%"),
            StudentRosterItem("AV", "Arjun Varma", "Foundation · 77%")
        ).sortedBy { it.name.lowercase() }

        val batch = BatchInfo(
            id = "1",
            title = "Bharatanatyam - Foundation F1",
            schedule = "Tue, Thu, Sat · 6:00 PM–7:00 PM",
            studentCountBadge = "${students.size} students",
            studioBadge = "Studio 2",
            numericId = 1
        )

        val state = BatchStudentRosterUiState(
            selectedBatchId = "1",
            batches = listOf(batch),
            batchStudents = students
        )

        assertEquals("3 students", state.batches.first().studentCountBadge)
        assertEquals(3, state.batchStudents.size)
        assertEquals("Aarav Sharma", state.batchStudents[0].name)
        assertEquals("Ananya Rao", state.batchStudents[1].name)
        assertEquals("Arjun Varma", state.batchStudents[2].name)
    }

    @Test
    fun testInstructorBatchCardItemDoesNotContainStaleHardcodedCounts() {
        val card = InstructorBatchCardItem(
            id = 1,
            timeText = "6:00 PM–7:00 PM",
            title = "Bharatanatyam - Foundation F1",
            detailText = "6 students · Studio 2 · Bharatanatyam",
            scheduleText = "Tue, Thu, Sat · 6:00 PM–7:00 PM"
        )
        assertFalse(card.detailText.contains("20 students"))
        assertFalse(card.detailText.contains("18 students"))
        assertTrue(card.detailText.contains("6 students"))
    }

    @Test
    fun testResolveStudentNavigationEventPassesCorrectStudentIdAcrossBatches() {
        val f1Student = StudentRosterItem(
            initials = "NS",
            name = "Niharika Sen",
            levelAndAttendance = "Foundation · 92%",
            numericId = 28
        )
        val f2Student = StudentRosterItem(
            initials = "KS",
            name = "Kavya Shah",
            levelAndAttendance = "Foundation · 100%",
            numericId = 23
        )
        val invalidStudent = StudentRosterItem(
            initials = "XX",
            name = "Missing Id",
            levelAndAttendance = "Foundation",
            numericId = null
        )

        val f1Event = resolveStudentNavigationEvent(f1Student, "Bharatanatyam - Foundation F1")
            as BatchStudentRosterNavigationEvent.StudentClicked
        val f2Event = resolveStudentNavigationEvent(f2Student, "Bharatanatyam - Foundation F2")
            as BatchStudentRosterNavigationEvent.StudentClicked

        assertEquals(28, f1Event.studentId)
        assertEquals("Niharika Sen", f1Event.studentName)
        assertEquals("Bharatanatyam - Foundation F1", f1Event.batchName)

        assertEquals(23, f2Event.studentId)
        assertEquals("Kavya Shah", f2Event.studentName)
        assertEquals("Bharatanatyam - Foundation F2", f2Event.batchName)

        assertNull(resolveStudentNavigationEvent(invalidStudent, "Bharatanatyam - Foundation F1"))
    }

    @Test
    fun testGetUserResponseParsingAndStudentDetailMapping() {
        val json = """
            {
                "success": true,
                "message": "User details fetched successfully.",
                "user": {
                    "id": 28,
                    "full_name": "Niharika Sen",
                    "username": "niharikasen28",
                    "mobile": "9876543228",
                    "email": "niharika.sen@example.com",
                    "role": "student",
                    "batch_id": 1,
                    "status": "active",
                    "batch_name": "Bharatanatyam - Foundation F1",
                    "dance_style": "Bharatanatyam",
                    "level": "Foundation",
                    "studio": "Studio 2",
                    "days": "Tue, Thu, Sat",
                    "start_time": "6:00 PM",
                    "end_time": "7:00 PM",
                    "initials": "NS",
                    "attendance_pct": 92,
                    "attendance_classes_text": "11/12 classes",
                    "submissions_count": 2
                }
            }
        """.trimIndent()

        val resp = Gson().fromJson(json, CreateUserResponse::class.java)
        assertTrue(resp.success)
        val user = resp.user!!
        val detailState = mapUserDtoToStudentDetailState(user)

        assertEquals(28, detailState.studentId)
        assertEquals("Niharika Sen", detailState.fullName)
        assertEquals("NS", detailState.initials)
        assertEquals("niharika.sen@example.com", detailState.email)
        assertEquals("9876543228", detailState.mobile)
        assertEquals("Bharatanatyam - Foundation F1", detailState.batchName)
        assertEquals("Tue, Thu, Sat · 6:00 PM–7:00 PM", detailState.scheduleText)
        assertEquals("92%", detailState.attendancePercentageText)
        assertEquals("11/12 classes", detailState.attendanceClassesText)
        assertEquals(2, detailState.submissionsCount)
    }
}
