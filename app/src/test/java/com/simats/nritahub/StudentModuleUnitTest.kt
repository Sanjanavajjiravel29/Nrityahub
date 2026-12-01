package com.simats.nritahub

import com.google.gson.Gson
import com.simats.nritahub.data.remote.api.AuthApiService
import com.simats.nritahub.data.remote.api.HomeworkApiService
import com.simats.nritahub.data.remote.dto.AiMovementAnalysisDto
import com.simats.nritahub.data.remote.dto.CreateHomeworkRequest
import com.simats.nritahub.data.remote.dto.CreateHomeworkResponse
import com.simats.nritahub.data.remote.dto.FeesListResponse
import com.simats.nritahub.data.remote.dto.HomeworkListResponse
import com.simats.nritahub.data.remote.dto.LoginRequest
import com.simats.nritahub.data.remote.dto.LoginResponse
import com.simats.nritahub.data.remote.dto.ProfileResponse
import com.simats.nritahub.data.remote.dto.RetryAiAnalysisRequest
import com.simats.nritahub.data.remote.dto.RetryAiAnalysisResponse
import com.simats.nritahub.data.remote.dto.ReviewSubmissionRequest
import com.simats.nritahub.data.remote.dto.ReviewSubmissionResponse
import com.simats.nritahub.data.remote.dto.StudentAttendanceResponse
import com.simats.nritahub.data.remote.dto.SubmissionDetailsResponse
import com.simats.nritahub.data.remote.dto.SubmissionsListResponse
import com.simats.nritahub.data.remote.dto.SubmitHomeworkJsonRequest
import com.simats.nritahub.data.remote.dto.SubmitHomeworkResponse
import com.simats.nritahub.data.repository.AuthRepository
import com.simats.nritahub.data.repository.HomeworkRepository
import com.simats.nritahub.ui.admin.AdministratorDashboardUiState
import com.simats.nritahub.ui.attendance.AttendanceHistoryUiState
import com.simats.nritahub.ui.feemanagement.FeeManagementUiState
import com.simats.nritahub.ui.fees.FeesInvoicesUiState
import com.simats.nritahub.ui.home.StudentHomeUiState
import com.simats.nritahub.ui.home.StudentScheduleCardItem
import com.simats.nritahub.ui.notifications.NotificationsUiState
import com.simats.nritahub.ui.progress.MyProgressUiState
import com.simats.nritahub.ui.review.ReviewPracticeUiState
import com.simats.nritahub.ui.schedule.ClassScheduleUiState
import com.simats.nritahub.ui.submit.SubmitAssignmentUiState
import kotlinx.coroutines.runBlocking
import okhttp3.MultipartBody
import okhttp3.RequestBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response

class StudentModuleUnitTest {

    private val gson = Gson()

    @Test
    fun testStudentHomeGreetingIsStrictlyNamaskaramWithoutHardcodedAnanyaData() {
        val state = StudentHomeUiState()
        assertEquals("Namaskaram", state.title)
        assertFalse(state.title.contains("Namaste", ignoreCase = true))
        assertFalse(state.title.contains("Ananya", ignoreCase = true))
        assertFalse(state.studentInitials.equals("AR", ignoreCase = true))
        assertFalse(state.studentTagline.contains("Foundation F1", ignoreCase = true))
        assertFalse(state.attendancePercentage.contains("92"))
        assertFalse(state.attendanceRatio.contains("12/13"))
        assertFalse(state.attendanceSummaryText.contains("12 of 13"))
        assertFalse(state.feeSummaryText.contains("2,400"))
        assertFalse(state.instructorFeedback.contains("Meera", ignoreCase = true))
    }

    @Test
    fun testAllStudentScreensHaveNoHardcodedAnanyaMeeraOrSampleDefaults() {
        val progress = MyProgressUiState()
        assertFalse(progress.instructorName.contains("Meera", ignoreCase = true))
        assertFalse(progress.instructorInitials.equals("MI", ignoreCase = true))
        assertFalse(progress.instructorComment.contains("Ananya", ignoreCase = true))
        assertFalse(progress.attendancePercentage.contains("92"))
        assertEquals("0", progress.totalClassesAttended)
        assertEquals("0", progress.totalSessionsInMonth)
        assertEquals("--", progress.attendancePercentage)

        val fees = FeesInvoicesUiState()
        assertFalse(fees.hasPaidFee)
        assertEquals("₹0", fees.paidFeeAmount)
        assertEquals("₹0", fees.outstandingFeeAmount)
        assertFalse(fees.studentId.equals("STU001", ignoreCase = true))

        val notifications = NotificationsUiState()
        assertTrue(notifications.notifications.isEmpty())
        assertEquals(0, notifications.unreadCount)

        val schedule = ClassScheduleUiState()
        assertTrue(schedule.scheduleItems.isEmpty())

        val attendance = AttendanceHistoryUiState()
        assertEquals("--", attendance.attendancePercentage)
        assertTrue(attendance.classRecords.isEmpty())

        val submit = SubmitAssignmentUiState()
        assertFalse(submit.subtitle.contains("Meera", ignoreCase = true))
        assertNull(submit.selectedSubmissionId)

        val review = ReviewPracticeUiState()
        assertFalse(review.studentNameAndBatch.contains("Ananya", ignoreCase = true))
        assertFalse(review.studentNameAndBatch.contains("Foundation F1", ignoreCase = true))
        assertFalse(review.studentInitials.equals("AR", ignoreCase = true))
        assertEquals("", review.feedbackText)
    }

    @Test
    fun testProfileResponseDeserializesMultipleEnrolledBatchesAndFetchesCleanly() = runBlocking {
        val profileJson = """
            {
              "success": true,
              "message": "Profile fetched successfully.",
              "profile": {
                "id": 28,
                "full_name": "Niharika Sen",
                "email": "niharika@nritahub.com",
                "role": "student",
                "initials": "NS",
                "batch_id": 1,
                "batch_name": "Foundation F1",
                "dance_style": "Bharatanatyam",
                "enrolled_batches": [
                  {"batch_id": 1, "batch_name": "Foundation F1", "dance_style": "Bharatanatyam", "days": "Mon, Wed", "start_time": "5:00 PM", "end_time": "6:00 PM", "studio": "Studio 1", "instructor_name": "Meera Iyer"},
                  {"batch_id": 7, "batch_name": "Dance Dynamos", "dance_style": "Contemporary", "days": "Sat, Sun", "start_time": "10:00 AM", "end_time": "11:30 AM", "studio": "Studio 2", "instructor_name": "Sana Kapoor"}
                ]
              }
            }
        """.trimIndent()
        val parsed = gson.fromJson(profileJson, ProfileResponse::class.java)
        val fakeApi = object : AuthApiService {
            override suspend fun login(request: LoginRequest): Response<LoginResponse> =
                Response.success(LoginResponse(success = true, message = "ok"))

            override suspend fun logout(): Response<Map<String, Any>> =
                Response.success(mapOf("success" to true))

            override suspend fun fetchProfile(): Response<ProfileResponse> =
                Response.success(parsed)
        }

        val repo = AuthRepository(fakeApi)
        val profile = repo.fetchProfile().getOrThrow()
        assertEquals(28, profile.id)
        assertEquals("Niharika Sen", profile.fullName)
        assertEquals("NS", profile.initials)
        assertEquals(2, profile.enrolledBatches.size)
        assertEquals("Foundation F1", profile.enrolledBatches[0].batchName)
        assertEquals("Dance Dynamos", profile.enrolledBatches[1].batchName)
    }

    @Test
    fun testZeroAttendanceDoesNotClaim100Percent() {
        val zeroAttJson = """
            {
              "success": true,
              "student_name": "Sanjana",
              "batch_name": "Dance Dynamos",
              "percentage": 0,
              "percentage_text": "--",
              "present_classes": 0,
              "absent_classes": 0,
              "excused_classes": 0,
              "total_classes": 0,
              "records": []
            }
        """.trimIndent()
        val att = gson.fromJson(zeroAttJson, StudentAttendanceResponse::class.java)
        assertEquals(0, att.totalClasses)
        assertEquals(0, att.percentage)
        assertEquals("--", att.percentageText)
    }

    @Test
    fun testAiQueuedFailedAndCompletedStatesDeserializeAndRetryWorks() = runBlocking {
        val queuedDto = gson.fromJson(
            """{"id": 5, "submission_id": 22, "reference_id": 5, "status": "QUEUED"}""",
            AiMovementAnalysisDto::class.java
        )
        assertEquals("QUEUED", queuedDto.status)
        assertNull(queuedDto.overallScore)

        val failedDto = gson.fromJson(
            """{"id": 4, "submission_id": 21, "reference_id": 3, "status": "FAILED", "error_message": "Student video file not found"}""",
            AiMovementAnalysisDto::class.java
        )
        assertEquals("FAILED", failedDto.status)
        assertEquals("Student video file not found", failedDto.errorMessage)
        assertNull(failedDto.overallScore)

        val completedDto = gson.fromJson(
            """{"id": 5, "submission_id": 22, "reference_id": 5, "status": "COMPLETED", "overall_score": 26.8}""",
            AiMovementAnalysisDto::class.java
        )
        assertEquals("COMPLETED", completedDto.status)
        assertEquals(26.8f, completedDto.overallScore ?: 0f, 0.01f)

        val fakeHomeworkApi = object : HomeworkApiService {
            override suspend fun listHomework(batchId: Int?, instructorId: Int?, studentId: Int?): Response<HomeworkListResponse> =
                Response.success(HomeworkListResponse(success = true))

            override suspend fun createHomework(request: CreateHomeworkRequest): Response<CreateHomeworkResponse> =
                Response.success(CreateHomeworkResponse(success = true))

            override suspend fun listSubmissions(batchId: Int?, instructorId: Int?, studentId: Int?, status: String?): Response<SubmissionsListResponse> =
                Response.success(SubmissionsListResponse(success = true))

            override suspend fun getSubmission(id: Int): Response<SubmissionDetailsResponse> =
                Response.success(SubmissionDetailsResponse(success = true))

            override suspend fun retryAiAnalysis(request: RetryAiAnalysisRequest): Response<RetryAiAnalysisResponse> =
                Response.success(
                    RetryAiAnalysisResponse(
                        success = true,
                        message = "AI analysis completed successfully.",
                        status = "COMPLETED",
                        aiAnalysis = completedDto
                    )
                )

            override suspend fun reviewSubmission(request: ReviewSubmissionRequest): Response<ReviewSubmissionResponse> =
                Response.success(ReviewSubmissionResponse(success = true))

            override suspend fun submitHomeworkJson(request: SubmitHomeworkJsonRequest): Response<SubmitHomeworkResponse> =
                Response.success(SubmitHomeworkResponse(success = true))

            override suspend fun submitHomeworkMultipart(
                homeworkId: RequestBody?,
                batchId: RequestBody?,
                studentId: RequestBody?,
                topic: RequestBody,
                studentNote: RequestBody?,
                file: MultipartBody.Part?
            ): Response<SubmitHomeworkResponse> = Response.success(SubmitHomeworkResponse(success = true))
        }

        val repo = HomeworkRepository(fakeHomeworkApi)
        val retryResult = repo.retryAiAnalysis(22).getOrThrow()
        assertTrue(retryResult.success)
        assertEquals("COMPLETED", retryResult.status)
        assertEquals(26.8f, retryResult.aiAnalysis?.overallScore ?: 0f, 0.01f)
    }

    @Test
    fun testDecember2026FeeAndSalaryStubDeserializationAndDefaults() {
        val feeAdminState = FeeManagementUiState()
        assertEquals("2026-12", feeAdminState.selectedPeriod)
        assertEquals("December 2026", feeAdminState.activePeriodLabel)
        assertEquals("December 2026", feeAdminState.salarySummary.periodLabel)

        val adminDashState = AdministratorDashboardUiState()
        assertEquals("December 2026", adminDashState.payrollPeriodLabel)

        val studentFeeState = FeesInvoicesUiState()
        assertEquals("December 2026", studentFeeState.currentPeriodLabel)

        val decJson = """
            {
              "success": true,
              "billing_period": "2026-12",
              "period_label": "December 2026",
              "payroll_generated": true,
              "fee_summary": {
                "billing_period": "2026-12",
                "period_label": "December 2026",
                "total_billed": 23400,
                "total_billed_display": "₹23,400",
                "total_collected": 2400,
                "total_collected_display": "₹2,400",
                "outstanding_amount": 21000,
                "outstanding_amount_display": "₹21,000",
                "paid_students_count": 1,
                "unpaid_students_count": 8
              },
              "salary_summary": {
                "billing_period": "2026-12",
                "period_label": "December 2026",
                "payroll_generated": true,
                "total_payable_display": "₹2,42,000",
                "staff_count": 6
              },
              "staff_salaries": [
                {
                  "id": 40,
                  "record_type": "staff_salary",
                  "user_id": 11,
                  "user_name": "Meera Iyer",
                  "billing_period": "2026-12",
                  "period_label": "December 2026",
                  "title": "December 2026 Salary Stub",
                  "amount": "₹45,000",
                  "basic_salary_display": "₹45,000",
                  "allowance_display": "₹0",
                  "deduction_display": "₹0",
                  "net_salary_display": "₹45,000",
                  "due_date": "31 Dec 2026",
                  "payment_date": null,
                  "status": "Pending",
                  "is_paid": false
                }
              ]
            }
        """.trimIndent()
        val parsed = gson.fromJson(decJson, FeesListResponse::class.java)
        assertEquals("December 2026", parsed.periodLabel)
        assertEquals(1, parsed.feeSummary?.paidStudentsCount)
        assertEquals(8, parsed.feeSummary?.unpaidStudentsCount)
        assertEquals("₹2,42,000", parsed.salarySummary?.totalPayableDisplay)
        assertEquals("December 2026 Salary Stub", parsed.staffSalaries.first().title)
        assertNull(parsed.staffSalaries.first().paymentDate)
    }

    @Test
    fun testStudentScheduleCardItemsSeparateRecurringDaysWithoutDatesAndSupportMultiBatch() {
        val f1 = StudentScheduleCardItem(
            batchName = "Bharatanatyam - Foundation F1",
            classDaysText = "Tuesday · Thursday · Saturday",
            timingText = "6:00 PM – 7:00 PM",
            studioText = "Studio 2",
            instructorText = "Instructor: Meera Iyer"
        )
        val dd = StudentScheduleCardItem(
            batchName = "Dance Dynamos",
            classDaysText = "Monday · Wednesday",
            timingText = "6:00 PM – 7:00 PM",
            studioText = "Studio 1",
            instructorText = "Instructor: Meera Iyer"
        )
        val state = StudentHomeUiState(scheduleCards = listOf(f1, dd))
        assertEquals(2, state.scheduleCards.size)
        assertFalse(f1.classDaysText.contains("Oct", ignoreCase = true))
        assertFalse(f1.classDaysText.contains("Dec", ignoreCase = true))
        assertEquals("Tuesday · Thursday · Saturday", f1.classDaysText)
        assertEquals("Monday · Wednesday", dd.classDaysText)
    }
}
