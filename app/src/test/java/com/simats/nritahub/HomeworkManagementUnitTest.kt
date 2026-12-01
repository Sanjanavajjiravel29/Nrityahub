package com.simats.nritahub

import com.google.gson.Gson
import com.simats.nritahub.data.remote.dto.ChecklistItemDto
import com.simats.nritahub.data.remote.dto.CreateHomeworkRequest
import com.simats.nritahub.data.remote.dto.HomeworkItemDto
import com.simats.nritahub.data.remote.dto.HomeworkListResponse
import com.simats.nritahub.data.remote.dto.ReferenceVideoDto
import com.simats.nritahub.data.remote.dto.ReviewSubmissionRequest
import com.simats.nritahub.data.remote.dto.SubmissionDetailsResponse
import com.simats.nritahub.data.remote.dto.SubmissionsListResponse
import com.simats.nritahub.data.remote.dto.SubmitHomeworkJsonRequest
import com.simats.nritahub.ui.review.ChecklistItem
import com.simats.nritahub.ui.review.ReviewPracticeUiState
import com.simats.nritahub.ui.submit.SubmitAssignmentUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeworkManagementUnitTest {

    private val gson = Gson()

    @Test
    fun testHomeworkListResponseParsing() {
        val json = """
            {
                "success": true,
                "count": 2,
                "homework": [
                    {
                        "id": 1,
                        "batch_id": 1,
                        "instructor_id": 11,
                        "title": "Tatta Adavu Speed Sets 1-4",
                        "topic": "Tatta Adavu",
                        "description": "Record steady aramandi execution in 3 speeds.",
                        "due_date": "2026-11-15",
                        "reference_media_url": "media/tatta_adavu.mp4",
                        "batch_name": "Bharatanatyam - Foundation F1",
                        "instructor_name": "Meera Iyer",
                        "is_submitted": true,
                        "my_submission": {
                            "id": 1,
                            "status": "Reviewed",
                            "video_url": "uploads/submissions/ananya_tatta.mp4",
                            "submitted_at": "2026-11-04 18:30:00"
                        }
                    },
                    {
                        "id": 2,
                        "batch_id": 1,
                        "instructor_id": 11,
                        "title": "Natta Adavu Practice",
                        "topic": "Natta Adavu",
                        "description": "Focus on stretch and sitting posture.",
                        "due_date": "2026-11-20",
                        "is_submitted": false,
                        "my_submission": null
                    }
                ]
            }
        """.trimIndent()

        val response = gson.fromJson(json, HomeworkListResponse::class.java)

        assertTrue(response.success)
        assertEquals(2, response.count)
        assertEquals(2, response.homework.size)

        val hw1 = response.homework[0]
        assertEquals(1, hw1.id)
        assertEquals("Tatta Adavu Speed Sets 1-4", hw1.title)
        assertEquals("Tatta Adavu", hw1.topic)
        assertEquals("Meera Iyer", hw1.instructorName)
        assertEquals(true, hw1.isSubmitted)
        assertNotNull(hw1.mySubmission)
        assertEquals(1, hw1.mySubmission?.id)
        assertEquals("Reviewed", hw1.mySubmission?.status)

        val hw2 = response.homework[1]
        assertEquals(2, hw2.id)
        assertEquals("Natta Adavu Practice", hw2.title)
        assertEquals(false, hw2.isSubmitted)
        assertNull(hw2.mySubmission)
    }

    @Test
    fun testCreateHomeworkRequestSerialization() {
        val request = CreateHomeworkRequest(
            batchId = 1,
            title = "Kuditta Mettu Step 1",
            topic = "Kuditta Mettu",
            description = "Maintain rhythm on tat-tai-ta-ha.",
            dueDate = "2026-11-25"
        )

        val json = gson.toJson(request)
        assertTrue(json.contains("\"batch_id\":1"))
        assertTrue(json.contains("\"title\":\"Kuditta Mettu Step 1\""))
        assertTrue(json.contains("\"topic\":\"Kuditta Mettu\""))
        assertTrue(json.contains("\"due_date\":\"2026-11-25\""))
    }

    @Test
    fun testSubmissionsListResponseParsing() {
        val json = """
            {
                "success": true,
                "count": 1,
                "submissions": [
                    {
                        "id": 5,
                        "homework_id": 1,
                        "batch_id": 1,
                        "student_id": 20,
                        "student_name": "Ananya Rao",
                        "student_initials": "AR",
                        "batch_name": "Bharatanatyam - Foundation F1",
                        "topic": "Tatta Adavu",
                        "file_name": "ananya_practice.mp4",
                        "file_details": "01:20 · 18 MB",
                        "status": "Pending",
                        "submitted_at": "2026-11-05 08:30:00",
                        "has_review": false
                    }
                ]
            }
        """.trimIndent()

        val response = gson.fromJson(json, SubmissionsListResponse::class.java)

        assertTrue(response.success)
        assertEquals(1, response.count)
        assertEquals(1, response.submissions.size)

        val sub = response.submissions[0]
        assertEquals(5, sub.id)
        assertEquals("Ananya Rao", sub.studentName)
        assertEquals("AR", sub.studentInitials)
        assertEquals("Tatta Adavu", sub.topic)
        assertEquals("Pending", sub.status)
        assertEquals(false, sub.hasReview)
    }

    @Test
    fun testSubmissionDetailsWithChecklistParsing() {
        val json = """
            {
                "success": true,
                "submission": {
                    "id": 1,
                    "homework_id": 1,
                    "student_id": 20,
                    "student_name": "Ananya Rao",
                    "student_initials": "AR",
                    "batch_name": "Bharatanatyam - Foundation F1",
                    "topic": "Tatta Adavu",
                    "student_note": "Felt better in second speed.",
                    "status": "Reviewed",
                    "submitted_at": "2026-11-04 18:30:00",
                    "reviewer_name": "Meera Iyer",
                    "feedback": "Excellent posture. Keep shoulders relaxed.",
                    "next_step": "Practice araimandi 2 mins daily.",
                    "has_review": true,
                    "checklist_items": [
                        {
                            "id": "1",
                            "title": "Anga Shuddham",
                            "description": "Body posture and clarity of form",
                            "isChecked": true
                        },
                        {
                            "id": "2",
                            "title": "Aramandi",
                            "description": "Proper half-sitting stance maintenance",
                            "isChecked": true
                        },
                        {
                            "id": "4",
                            "title": "Bhavam",
                            "description": "Expressive facial and emotional engagement",
                            "isChecked": false
                        }
                    ]
                }
            }
        """.trimIndent()

        val response = gson.fromJson(json, SubmissionDetailsResponse::class.java)

        assertTrue(response.success)
        assertNotNull(response.submission)

        val sub = response.submission!!
        assertEquals(1, sub.id)
        assertEquals("Ananya Rao", sub.studentName)
        assertEquals("Meera Iyer", sub.reviewerName)
        assertEquals("Reviewed", sub.status)
        assertEquals(true, sub.hasReview)
        assertEquals("Excellent posture. Keep shoulders relaxed.", sub.feedback)

        val checklist = sub.checklistItems
        assertNotNull(checklist)
        assertEquals(3, checklist?.size)
        assertEquals("Anga Shuddham", checklist?.get(0)?.title)
        assertTrue(checklist?.get(0)?.isChecked ?: false)
        assertFalse(checklist?.get(2)?.isChecked ?: true)
    }

    @Test
    fun testReviewSubmissionRequestSerialization() {
        val checklist = listOf(
            ChecklistItemDto("1", "Anga Shuddham", "Posture", isChecked = true),
            ChecklistItemDto("2", "Aramandi", "Half-sitting", isChecked = false)
        )
        val request = ReviewSubmissionRequest(
            submissionId = 1,
            feedback = "Great execution!",
            nextStep = "Focus on speed 3.",
            checklist = checklist,
            status = "Published"
        )

        val json = gson.toJson(request)
        assertTrue(json.contains("\"submission_id\":1"))
        assertTrue(json.contains("\"feedback\":\"Great execution!\""))
        assertTrue(json.contains("\"status\":\"Published\""))
        assertTrue(json.contains("\"title\":\"Anga Shuddham\""))
        assertTrue(json.contains("\"isChecked\":true"))
    }

    @Test
    fun testSubmitHomeworkJsonRequestSerialization() {
        val request = SubmitHomeworkJsonRequest(
            homeworkId = 2,
            batchId = 1,
            studentId = 21,
            topic = "Natta Adavu",
            studentNote = "Here is my recording",
            fileName = "practice_video.mp4",
            fileDetails = "01:45 · 25 MB"
        )

        val json = gson.toJson(request)
        assertTrue(json.contains("\"homework_id\":2"))
        assertTrue(json.contains("\"batch_id\":1"))
        assertTrue(json.contains("\"topic\":\"Natta Adavu\""))
        assertTrue(json.contains("\"file_name\":\"practice_video.mp4\""))
    }

    @Test
    fun testSubmitAssignmentUiStateFileHandling() {
        var state = SubmitAssignmentUiState(
            isFileAttached = false,
            isConsentChecked = true
        )

        // Attach file
        state = state.copy(
            isFileAttached = true,
            attachedFileName = "practice.mp4",
            attachedFileDetails = "24 MB · Ready to submit"
        )
        assertTrue(state.isFileAttached)
        assertEquals("practice.mp4", state.attachedFileName)

        // Toggle consent
        state = state.copy(isConsentChecked = !state.isConsentChecked)
        assertFalse(state.isConsentChecked)

        // Remove file
        state = state.copy(
            isFileAttached = false,
            attachedFileName = "",
            attachedFileDetails = ""
        )
        assertFalse(state.isFileAttached)
        assertTrue(state.attachedFileName.isEmpty())
    }

    @Test
    fun testSubmitAssignmentUiStateStreamingProgress() {
        var state = SubmitAssignmentUiState(
            isFileAttached = true,
            attachedFileName = "practice_large.mp4",
            selectedFileLength = 75_000_000L,
            isConsentChecked = true
        )

        // Upload starts
        state = state.copy(
            isSubmitting = true,
            uploadProgress = 0.35f,
            uploadProgressText = "Uploading: 35%"
        )
        assertTrue(state.isSubmitting)
        assertEquals(0.35f, state.uploadProgress, 0.001f)
        assertEquals("Uploading: 35%", state.uploadProgressText)

        // Upload reaches 100%
        state = state.copy(
            uploadProgress = 1.0f,
            uploadProgressText = "Processing on server..."
        )
        assertEquals(1.0f, state.uploadProgress, 0.001f)
        assertEquals("Processing on server...", state.uploadProgressText)

        // Upload completes
        state = state.copy(
            isSubmitting = false,
            uploadProgress = 0f,
            uploadProgressText = null,
            successMessage = "Practice submitted successfully!"
        )
        assertFalse(state.isSubmitting)
        assertEquals(0f, state.uploadProgress, 0.001f)
        assertNull(state.uploadProgressText)
        assertEquals("Practice submitted successfully!", state.successMessage)
    }

    @Test
    fun testReviewPracticeUiStateChecklistToggle() {
        val initialItems = listOf(
            ChecklistItem("1", "Anga Shuddham", "Posture", isChecked = false),
            ChecklistItem("2", "Aramandi", "Half-sitting", isChecked = true)
        )

        var state = ReviewPracticeUiState(checklistItems = initialItems)
        assertFalse(state.checklistItems[0].isChecked)
        assertTrue(state.checklistItems[1].isChecked)

        // Toggle item 1
        val updated = state.checklistItems.map {
            if (it.id == "1") it.copy(isChecked = !it.isChecked) else it
        }
        state = state.copy(checklistItems = updated)

        assertTrue(state.checklistItems[0].isChecked)
        assertTrue(state.checklistItems[1].isChecked)
    }

    @Test
    fun testCreateHomeworkDialogState() {
        var state = ReviewPracticeUiState(showCreateHomeworkDialog = false)
        assertFalse(state.showCreateHomeworkDialog)

        // Open dialog
        state = state.copy(
            showCreateHomeworkDialog = true,
            newHomeworkBatchId = 1,
            newHomeworkTitle = "Aramandi Practice",
            newHomeworkTopic = "Aramandi",
            newHomeworkDescription = "Sit in aramandi for 2 minutes",
            newHomeworkDueDate = "2026-11-30"
        )
        assertTrue(state.showCreateHomeworkDialog)
        assertEquals(1, state.newHomeworkBatchId)
        assertEquals("Aramandi Practice", state.newHomeworkTitle)
        assertEquals("Aramandi", state.newHomeworkTopic)

        // Dismiss dialog
        state = state.copy(showCreateHomeworkDialog = false)
        assertFalse(state.showCreateHomeworkDialog)
    }

    @Test
    fun testReviewPracticeUiStateVideoPlayback() {
        var state = ReviewPracticeUiState(
            selectedSubmissionId = 14,
            fileName = "video_20261117_130101.mp4",
            videoUrl = "uploads/submissions/sub_20_868d5e5dee4899ef.mp4",
            videoFullUrl = "https://headcount-briskly-mockup.ngrok-free.dev/nrityahub_backend/uploads/submissions/sub_20_868d5e5dee4899ef.mp4"
        )

        assertEquals(14, state.selectedSubmissionId)
        assertEquals("video_20261117_130101.mp4", state.fileName)
        assertNotNull(state.videoFullUrl)
        assertTrue(state.videoFullUrl!!.contains("uploads/submissions/sub_20_868d5e5dee4899ef.mp4"))
    }

    @Test
    fun testReferenceVideoDtoParsing() {
        val json = """
            {
                "id": 1,
                "title": "Tatta Adavu - Steps 1 to 4",
                "category": "Tatta Adavu",
                "description": "Foundational flat-foot rhythmic stamping technique.",
                "sollukattu": "Tai Ya Tai Hi, Tai Hi Tai Hi",
                "difficulty_level": "Beginner",
                "video_path": "uploads/references/ref_tatta_adavu_demo.mp4",
                "video_filename": "ref_tatta_adavu_demo.mp4",
                "file_size": 5115801,
                "mime_type": "video/mp4",
                "reference_type": "ADMIN_COMMON",
                "batch_id": null,
                "status": "Active"
            }
        """.trimIndent()

        val ref = gson.fromJson(json, ReferenceVideoDto::class.java)
        assertEquals(1, ref.id)
        assertEquals("Tatta Adavu - Steps 1 to 4", ref.title)
        assertEquals("Tatta Adavu", ref.category)
        assertEquals("Tai Ya Tai Hi, Tai Hi Tai Hi", ref.sollukattu)
        assertEquals("ADMIN_COMMON", ref.referenceType)
        assertEquals("Active", ref.status)
        assertNull(ref.batchId)
    }

    @Test
    fun testCreateHomeworkRequestSerializationWithReference() {
        val request = CreateHomeworkRequest(
            batchId = 1,
            title = "Tatta Adavu Speed Test",
            topic = "Tatta Adavu",
            description = "Maintain steady araimandi in 3 speeds",
            dueDate = "2026-11-25",
            referenceId = 1,
            isAiEvaluable = true
        )

        val json = gson.toJson(request)
        assertTrue(json.contains("\"reference_id\":1"))
        assertTrue(json.contains("\"is_ai_evaluable\":true"))
        assertTrue(json.contains("\"batch_id\":1"))
    }

    @Test
    fun testHomeworkItemDtoNestedReferenceParsing() {
        val json = """
            {
                "id": 10,
                "batch_id": 1,
                "instructor_id": 11,
                "title": "Tatta Adavu Posture & Rhythm",
                "topic": "Tatta Adavu Step 1-4",
                "description": "Maintain steady araimandi in three speeds",
                "due_date": "2026-11-25",
                "reference_id": 1,
                "is_ai_evaluable": true,
                "reference_video_full_url": "http://localhost/nrityahub_backend/uploads/references/ref_tatta_adavu_demo.mp4",
                "reference": {
                    "id": 1,
                    "title": "Tatta Adavu - Steps 1 to 4",
                    "category": "Tatta Adavu",
                    "sollukattu": "Tai Ya Tai Hi, Tai Hi Tai Hi",
                    "difficulty_level": "Beginner",
                    "status": "Active"
                }
            }
        """.trimIndent()

        val hw = gson.fromJson(json, HomeworkItemDto::class.java)
        assertEquals(10, hw.id)
        assertEquals(1, hw.referenceId)
        assertEquals(true, hw.isAiEvaluable)
        assertNotNull(hw.reference)
        assertEquals("Tatta Adavu - Steps 1 to 4", hw.reference?.title)
        assertEquals("Tai Ya Tai Hi, Tai Hi Tai Hi", hw.reference?.sollukattu)
    }

    @Test
    fun testReviewPracticeUiStateReferenceManagement() {
        var state = ReviewPracticeUiState()
        assertFalse(state.isAiEvaluable)
        assertNull(state.selectedReferenceId)
        assertTrue(state.availableReferenceVideos.isEmpty())

        state = state.copy(
            isAiEvaluable = true,
            selectedReferenceId = 1
        )
        assertTrue(state.isAiEvaluable)
        assertEquals(1, state.selectedReferenceId)
    }

    @Test
    fun testAiMovementAnalysisDtoParsing() {
        val json = """
            {
                "id": 1,
                "submission_id": 19,
                "reference_id": 3,
                "status": "COMPLETED",
                "overall_score": 78.5,
                "posture_score": 82.0,
                "aramandi_score": 75.0,
                "arm_alignment_score": 80.0,
                "stability_score": 70.0,
                "timing_sync_score": 85.0,
                "strengths": [
                    "Strong erect spine posture maintained",
                    "Good arm height alignment at shoulder level"
                ],
                "areas_for_improvement": [
                    "Increase knee turnout angle in Araimandi",
                    "Maintain steady foot placement rhythm"
                ],
                "comparison_snapshot_url": "uploads/ai_reports/comp_sub_19.jpg",
                "comparison_snapshot_full_url": "http://localhost/nrityahub_backend/uploads/ai_reports/comp_sub_19.jpg",
                "completed_at": "2026-11-20 09:30:00"
            }
        """.trimIndent()

        val ai = gson.fromJson(json, com.simats.nritahub.data.remote.dto.AiMovementAnalysisDto::class.java)
        assertEquals(1, ai.id)
        assertEquals(19, ai.submissionId)
        assertEquals("COMPLETED", ai.status)
        assertEquals(78.5f, ai.overallScore ?: 0f, 0.01f)
        assertEquals(82.0f, ai.postureScore ?: 0f, 0.01f)
        assertEquals(75.0f, ai.aramandiScore ?: 0f, 0.01f)
        assertEquals(80.0f, ai.armAlignmentScore ?: 0f, 0.01f)
        assertEquals(2, ai.strengths.size)
        assertEquals("Strong erect spine posture maintained", ai.strengths[0])
        assertEquals("uploads/ai_reports/comp_sub_19.jpg", ai.comparisonSnapshotUrl)
        assertEquals("http://localhost/nrityahub_backend/uploads/ai_reports/comp_sub_19.jpg", ai.comparisonSnapshotFullUrl)
    }

    @Test
    fun testSubmissionItemDtoWithAiAnalysisParsing() {
        val json = """
            {
                "id": 19,
                "homework_id": 11,
                "student_id": 20,
                "student_name": "Ananya Rao",
                "topic": "1 - 8 steps",
                "status": "Reviewed",
                "submitted_at": "2026-11-19 14:00:00",
                "ai_analysis": {
                    "id": 1,
                    "submission_id": 19,
                    "status": "COMPLETED",
                    "overall_score": 78.5,
                    "posture_score": 82.0,
                    "aramandi_score": 75.0,
                    "arm_alignment_score": 80.0,
                    "stability_score": 70.0,
                    "timing_sync_score": 85.0,
                    "strengths": ["Good spine alignment"],
                    "areas_for_improvement": ["Deeper araimandi"],
                    "comparison_snapshot_url": "uploads/ai_reports/comp_sub_19.jpg"
                }
            }
        """.trimIndent()

        val sub = gson.fromJson(json, com.simats.nritahub.data.remote.dto.SubmissionItemDto::class.java)
        assertEquals(19, sub.id)
        assertNotNull(sub.aiAnalysis)
        assertEquals("COMPLETED", sub.aiAnalysis?.status)
        assertEquals(78.5f, sub.aiAnalysis?.overallScore ?: 0f, 0.01f)
    }

    @Test
    fun testUiStatesAiAnalysisHolding() {
        val ai = com.simats.nritahub.data.remote.dto.AiMovementAnalysisDto(
            id = 1,
            submissionId = 19,
            status = "COMPLETED",
            overallScore = 80f
        )

        // ReviewPracticeUiState
        var reviewState = ReviewPracticeUiState(aiAnalysis = ai, showAiSnapshotModal = false)
        assertEquals(80f, reviewState.aiAnalysis?.overallScore ?: 0f, 0.01f)
        assertFalse(reviewState.showAiSnapshotModal)
        reviewState = reviewState.copy(showAiSnapshotModal = true)
        assertTrue(reviewState.showAiSnapshotModal)

        // SubmitAssignmentUiState
        var submitState = SubmitAssignmentUiState(aiAnalysis = ai, isAiValidated = true, showAiSnapshotModal = false)
        assertEquals(80f, submitState.aiAnalysis?.overallScore ?: 0f, 0.01f)
        assertTrue(submitState.isAiValidated)
        submitState = submitState.copy(showAiSnapshotModal = true)
        assertTrue(submitState.showAiSnapshotModal)
    }

    @Test
    fun testParseStudentReviewDeduplicationAndSeparation() {
        // Feedback with prepended AI strengths and instructor comment
        val reviewedFeedback = "AI Strengths: Wide knee turnout in Araimandi.\nYour rhythm is steady! Keep shoulders relaxed."
        val reviewedNextStep = "Hold Araimandi for 2 minutes daily in front of a mirror."
        val aiStrengths = listOf("Wide knee turnout in Araimandi.", "Erect spine maintained.")
        val aiImprovements = listOf(
            "Hold Araimandi for 2 minutes daily in front of a mirror.", // Duplicate with nextStep
            "Lift elbows to shoulder line during transitions."
        )

        val result = com.simats.nritahub.ui.submit.parseStudentReview(
            reviewedFeedback = reviewedFeedback,
            reviewedNextStep = reviewedNextStep,
            aiStrengths = aiStrengths,
            aiImprovements = aiImprovements
        )

        // 1. Instructor comment must not contain "AI Strengths:" line
        assertEquals("Your rhythm is steady! Keep shoulders relaxed.", result.instructorComment)

        // 2. Actionable next step is preserved
        assertEquals("Hold Araimandi for 2 minutes daily in front of a mirror.", result.actionableNextStep)

        // 3. AI Strengths deduplicated
        assertEquals(2, result.approvedAiStrengths.size)
        assertTrue(result.approvedAiStrengths.contains("Wide knee turnout in Araimandi"))
        assertTrue(result.approvedAiStrengths.contains("Erect spine maintained"))

        // 4. Duplicate next step removed from AI improvements
        assertEquals(1, result.approvedAiImprovements.size)
        assertEquals("Lift elbows to shoulder line during transitions", result.approvedAiImprovements[0])
    }

    @Test
    fun testStudentNoteNotMixedWithInstructorComment() {
        val studentNote = "Steps feel much easier now! Thalam is good."
        val instructorFeedback = "Wonderful footwork! Keep your heels grounded."

        val result = com.simats.nritahub.ui.submit.parseStudentReview(
            reviewedFeedback = instructorFeedback,
            reviewedNextStep = "Practice step 4",
            aiStrengths = emptyList(),
            aiImprovements = emptyList()
        )

        // Instructor comment must match instructor feedback exactly and never contain student's note
        assertEquals(instructorFeedback, result.instructorComment)
        assertFalse(result.instructorComment.contains(studentNote))
    }

    @Test
    fun testFilterStudentPracticeAssignmentsRetainsOnlyTattadavu() {
        val assignments = listOf(
            HomeworkItemDto(
                id = 11,
                batchId = 1,
                instructorId = 11,
                title = "Tattadavu",
                topic = "1 - 8 steps",
                isSubmitted = true,
                mySubmission = com.simats.nritahub.data.remote.dto.StudentSubmissionSummaryDto(
                    id = 19,
                    status = "Reviewed"
                )
            ),
            HomeworkItemDto(
                id = 10,
                batchId = 1,
                instructorId = 11,
                title = "Tatta Adavu Posture & Rhythm",
                topic = "Tatta Adavu Step 1-4"
            ),
            HomeworkItemDto(
                id = 9,
                batchId = 1,
                instructorId = 11,
                title = "Tattadavu 1 Practice",
                topic = "Tattadavu step 1"
            )
        )

        val filtered = com.simats.nritahub.ui.submit.filterStudentPracticeAssignments(assignments)

        assertEquals(1, filtered.size)
        assertEquals(11, filtered[0].id)
        assertEquals("Tattadavu", filtered[0].title)
        assertEquals(true, filtered[0].isSubmitted)
        assertEquals("Reviewed", filtered[0].mySubmission?.status)
    }

    @Test
    fun testFilterStudentPracticeAssignmentsExcludesUnwantedWhenTattadavuAbsent() {
        val assignments = listOf(
            HomeworkItemDto(id = 10, batchId = 1, instructorId = 11, title = "Tatta Adavu Posture & Rhythm"),
            HomeworkItemDto(id = 9, batchId = 1, instructorId = 11, title = "Tattadavu 1 Practice")
        )

        val filtered = com.simats.nritahub.ui.submit.filterStudentPracticeAssignments(assignments)
        assertTrue(filtered.isEmpty())
    }
}

