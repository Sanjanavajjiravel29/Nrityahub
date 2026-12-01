package com.simats.nritahub

import com.google.gson.Gson
import com.simats.nritahub.data.remote.dto.AdminDashboardStatsResponse
import com.simats.nritahub.data.remote.dto.BatchDto
import com.simats.nritahub.data.remote.dto.CreateAnnouncementRequest
import com.simats.nritahub.data.remote.dto.FeesListResponse
import com.simats.nritahub.ui.admin.AdminTab
import com.simats.nritahub.ui.admin.AdministratorDashboardNavigationEvent
import com.simats.nritahub.ui.admin.AdministratorDashboardUiState
import com.simats.nritahub.ui.admin.RUPEE_SYMBOL
import com.simats.nritahub.ui.admin.computeClassDurationText
import com.simats.nritahub.ui.admin.formatRupeeDisplay
import com.simats.nritahub.ui.admin.formatRupeeInt
import com.simats.nritahub.ui.admin.parseMoneyDigits
import com.simats.nritahub.ui.admin.resolveAdminAttentionEvent
import com.simats.nritahub.ui.adminprofile.AdministratorProfileNavigationEvent
import com.simats.nritahub.ui.adminprofile.AdministratorProfileUiState
import com.simats.nritahub.ui.adminprofile.resolveAdminProfileTabEvent
import com.simats.nritahub.ui.admintimetable.toAdminTimetableBatchItem
import com.simats.nritahub.ui.batches.ManageBatchesNavigationEvent
import com.simats.nritahub.ui.batches.resolveManageBatchesTabEvent
import com.simats.nritahub.ui.feemanagement.FeeManagementNavigationEvent
import com.simats.nritahub.ui.feemanagement.FeeManagementUiState
import com.simats.nritahub.ui.feemanagement.resolveFeeManagementTabEvent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AdminModuleUnitTest {

    private val gson = Gson()

    @Test
    fun testAdminControlPanelTextIsRemovedFromUiStates() {
        val dashboardState = AdministratorDashboardUiState()
        val feesState = FeeManagementUiState()
        val profileState = AdministratorProfileUiState()

        assertFalse(dashboardState.title.contains("Control Panel", ignoreCase = true))
        assertFalse(dashboardState.academyAndDateText.contains("Control Panel", ignoreCase = true))
        assertFalse(feesState.subtitle.contains("Control Panel", ignoreCase = true))
        assertFalse(profileState.academySummaryBadge.contains("156 enrolled"))
    }

    @Test
    fun testRupeeFormattingNormalizesQuestionMarksAndRawNumbers() {
        assertEquals("${RUPEE_SYMBOL}2,400", formatRupeeDisplay("?2,400"))
        assertEquals("${RUPEE_SYMBOL}45,000 / mo", formatRupeeDisplay("?45,000 / mo"))
        assertEquals("${RUPEE_SYMBOL}3000", formatRupeeDisplay("3000"))
        assertEquals("Pending ${RUPEE_SYMBOL}2,400", formatRupeeDisplay("Pending ?2,400"))
        assertEquals("${RUPEE_SYMBOL}15,500", formatRupeeInt(15500))
        assertEquals(2400, parseMoneyDigits("${RUPEE_SYMBOL}2,400"))
        assertEquals(45000, parseMoneyDigits("${RUPEE_SYMBOL}45,000 / mo"))
    }

    @Test
    fun testDashboardAndFeesJsonParsingMatchesUnifiedSummary() {
        val dashboardJson = """
            {
              "success": true,
              "enrolled_students_count": "9",
              "batch_enrollments_count": "11",
              "active_instructors_count": "6",
              "active_staff_count": "8",
              "active_batches_count": "5",
              "calculated_salary_total": "₹242,000",
              "fee_collection": {
                "title": "Fee collection summary",
                "fee_percentage_text": "69% collected",
                "total_collected_amount": "₹10,700",
                "total_billed_text": "of ₹15,500 billed · 6 invoices",
                "collection_progress": 0.69,
                "pending_amount_text": "Pending ₹2,400",
                "overdue_amount_text": "Overdue ₹2,400"
              }
            }
        """.trimIndent()

        val parsedDash = gson.fromJson(dashboardJson, AdminDashboardStatsResponse::class.java)
        assertEquals("9", parsedDash.enrolledStudentsCount)
        assertEquals("11", parsedDash.batchEnrollmentsCount)
        assertEquals("6", parsedDash.activeInstructorsCount)
        assertEquals("8", parsedDash.activeStaffCount)
        assertEquals("${RUPEE_SYMBOL}242,000", parsedDash.calculatedSalaryTotal)
        assertEquals("${RUPEE_SYMBOL}10,700", parsedDash.feeCollection?.totalCollectedAmount)

        val feesJson = """
            {
              "success": true,
              "total_records": 12,
              "fee_summary": {
                "total_billed": 15500,
                "total_billed_display": "₹15,500",
                "total_collected": 10700,
                "total_collected_display": "₹10,700",
                "pending_amount": 2400,
                "pending_amount_display": "₹2,400",
                "overdue_amount": 2400,
                "overdue_amount_display": "₹2,400",
                "outstanding_amount": 4800,
                "outstanding_amount_display": "₹4,800",
                "total_invoices": 6,
                "paid_count": 4,
                "pending_count": 1,
                "overdue_count": 1,
                "collection_pct": 69,
                "collection_progress": 0.69,
                "batch_summaries": [
                  {
                    "batch_id": 1,
                    "batch_name": "Bharatanatyam - Foundation F1",
                    "total_billed": 10700,
                    "total_billed_text": "₹10,700",
                    "total_collected": 8300,
                    "total_collected_text": "₹8,300",
                    "outstanding_amount": 2400,
                    "outstanding_amount_text": "₹2,400",
                    "invoice_count": 4,
                    "paid_count": 3,
                    "unpaid_count": 1
                  }
                ]
              },
              "salary_summary": {
                "total_payable": 242000,
                "total_payable_display": "₹242,000",
                "total_paid": 0,
                "total_paid_display": "₹0",
                "outstanding_salary": 242000,
                "outstanding_salary_display": "₹242,000",
                "staff_count": 6,
                "paid_count": 0,
                "pending_count": 6
              }
            }
        """.trimIndent()

        val parsedFees = gson.fromJson(feesJson, FeesListResponse::class.java)
        assertEquals(parsedDash.feeCollection?.totalCollectedAmount, parsedFees.feeSummary?.totalCollectedDisplay)
        assertEquals(parsedDash.calculatedSalaryTotal, parsedFees.salarySummary?.totalPayableDisplay)
        assertEquals(1, parsedFees.feeSummary?.batchSummaries?.size)
        assertEquals(6, parsedFees.salarySummary?.staffCount)
    }

    @Test
    fun testAdminTimetableDurationAndUnscheduledBatchHandling() {
        assertEquals("1 hr", computeClassDurationText("6:00 PM", "7:00 PM"))
        assertEquals("1 hr 30 min", computeClassDurationText("5:00 PM", "6:30 PM"))
        assertEquals("Not specified", computeClassDurationText("", "7:00 PM"))

        val scheduledBatch = BatchDto(
            id = 1,
            batchName = "Bharatanatyam - Foundation F1",
            danceStyle = "Bharatanatyam",
            level = "Foundation",
            instructorName = "Meera Iyer",
            capacity = 24,
            studio = "Studio 2",
            days = "Tue, Thu, Sat",
            startTime = "6:00 PM",
            endTime = "7:00 PM",
            status = "Active",
            enrolledCount = 6,
            daysList = listOf("Tue", "Thu", "Sat")
        ).toAdminTimetableBatchItem()

        assertTrue(scheduledBatch.hasSchedule)
        assertEquals("1 hr", scheduledBatch.durationText)
        assertEquals("Studio 2", scheduledBatch.venue)

        val unscheduledBatch = BatchDto(
            id = 99,
            batchName = "Weekend Special",
            days = "",
            startTime = "",
            endTime = "",
            status = "Inactive"
        ).toAdminTimetableBatchItem()

        assertFalse(unscheduledBatch.hasSchedule)
        assertEquals("No days assigned", unscheduledBatch.daysText)
        assertEquals("Schedule not assigned", unscheduledBatch.durationText)
    }

    @Test
    fun testAllAdminBottomNavigationAndQuickControlRoutes() {
        assertEquals(
            AdministratorDashboardNavigationEvent.PublishProgramClicked,
            resolveAdminAttentionEvent("add_announcement")
        )
        assertEquals(
            AdministratorDashboardNavigationEvent.TimetableClicked,
            resolveAdminAttentionEvent("nav_schedule")
        )

        assertEquals(ManageBatchesNavigationEvent.NavigateToOverview, resolveManageBatchesTabEvent(AdminTab.OVERVIEW))
        assertEquals(ManageBatchesNavigationEvent.NavigateToFees, resolveManageBatchesTabEvent(AdminTab.FEES))
        assertEquals(ManageBatchesNavigationEvent.NavigateToProfile, resolveManageBatchesTabEvent(AdminTab.PROFILE))
        assertEquals(ManageBatchesNavigationEvent.None, resolveManageBatchesTabEvent(AdminTab.BATCHES))

        assertEquals(FeeManagementNavigationEvent.NavigateToOverview, resolveFeeManagementTabEvent(AdminTab.OVERVIEW))
        assertEquals(FeeManagementNavigationEvent.NavigateToBatches, resolveFeeManagementTabEvent(AdminTab.BATCHES))
        assertEquals(FeeManagementNavigationEvent.NavigateToProfile, resolveFeeManagementTabEvent(AdminTab.PROFILE))
        assertEquals(FeeManagementNavigationEvent.None, resolveFeeManagementTabEvent(AdminTab.FEES))

        assertEquals(AdministratorProfileNavigationEvent.NavigateToOverview, resolveAdminProfileTabEvent(AdminTab.OVERVIEW))
        assertEquals(AdministratorProfileNavigationEvent.NavigateToBatches, resolveAdminProfileTabEvent(AdminTab.BATCHES))
        assertEquals(AdministratorProfileNavigationEvent.NavigateToFees, resolveAdminProfileTabEvent(AdminTab.FEES))
        assertEquals(AdministratorProfileNavigationEvent.None, resolveAdminProfileTabEvent(AdminTab.PROFILE))
    }

    @Test
    fun testCreateAnnouncementRequestSerialization() {
        val req = CreateAnnouncementRequest(
            title = "Margazhi Showcase",
            body = "Annual Bharatanatyam recital showcase",
            category = "Recital",
            eventDate = "22 Dec 2026",
            startTime = "6:00 PM",
            endTime = "8:30 PM",
            venue = "Kalamandir Main Auditorium",
            targetBatches = "Bharatanatyam - Foundation F1, Dance Dynamos",
            additionalInfo = "Costume check at 5:00 PM",
            status = "Published"
        )
        val json = gson.toJson(req)
        assertTrue(json.contains("\"category\":\"Recital\""))
        assertTrue(json.contains("\"start_time\":\"6:00 PM\""))
        assertTrue(json.contains("\"venue\":\"Kalamandir Main Auditorium\""))
        assertTrue(json.contains("\"target_batches\":\"Bharatanatyam - Foundation F1, Dance Dynamos\""))
        assertTrue(json.contains("\"status\":\"Published\""))
    }
}
