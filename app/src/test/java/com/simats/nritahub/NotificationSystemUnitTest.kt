package com.simats.nritahub

import com.google.gson.Gson
import com.simats.nritahub.Screen
import com.simats.nritahub.data.remote.api.NotificationApiService
import com.simats.nritahub.data.remote.dto.MarkAllReadResponse
import com.simats.nritahub.data.remote.dto.MarkNotificationReadRequest
import com.simats.nritahub.data.remote.dto.MarkNotificationReadResponse
import com.simats.nritahub.data.remote.dto.NotificationDto
import com.simats.nritahub.data.remote.dto.NotificationsListResponse
import com.simats.nritahub.data.remote.dto.RegisterDeviceRequest
import com.simats.nritahub.data.remote.dto.RegisterDeviceResponse
import com.simats.nritahub.data.remote.dto.UnreadCountResponse
import com.simats.nritahub.data.repository.NotificationBadgeStore
import com.simats.nritahub.data.repository.NotificationRepository
import com.simats.nritahub.notifications.NotificationBackStack
import com.simats.nritahub.notifications.NotificationHelper
import com.simats.nritahub.ui.notifications.NotificationsViewModel
import kotlinx.coroutines.runBlocking
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Response

class NotificationSystemUnitTest {

    private val gson = Gson()

    @Before
    fun setUp() {
        NotificationBadgeStore.reset()
    }

    @After
    fun tearDown() {
        NotificationBadgeStore.reset()
    }

    private class FakeNotificationApiService(
        var listResponse: NotificationsListResponse = NotificationsListResponse(
            success = true,
            unreadCount = 1,
            count = 1,
            notifications = listOf(
                NotificationDto(
                    id = 37,
                    recipientUserId = 20,
                    recipientRole = "student",
                    batchId = 1,
                    type = "fee_due",
                    category = "FEES",
                    title = "Fee Due Reminder",
                    body = "November 2026 Monthly Tuition",
                    referenceType = "fee",
                    referenceId = 44,
                    isRead = false,
                    isUnread = true,
                    timestampText = "7 Dec · Unread"
                )
            )
        ),
        var failMarkRead: Boolean = false,
        var failMarkAll: Boolean = false
    ) : NotificationApiService {
        var listCalls = 0
        var markReadCalls = 0
        var markAllCalls = 0

        override suspend fun listNotifications(category: String?, unreadOnly: Int?): Response<NotificationsListResponse> {
            listCalls++
            return Response.success(listResponse)
        }

        override suspend fun getUnreadCount(sinceId: Int?): Response<UnreadCountResponse> {
            return Response.success(UnreadCountResponse(success = true, unreadCount = listResponse.unreadCount))
        }

        override suspend fun markRead(request: MarkNotificationReadRequest): Response<MarkNotificationReadResponse> {
            markReadCalls++
            return if (failMarkRead) {
                Response.error(500, """{"success":false,"message":"DB failure"}""".toResponseBody())
            } else {
                Response.success(MarkNotificationReadResponse(success = true, id = request.id, unreadCount = 0))
            }
        }

        override suspend fun markAllRead(): Response<MarkAllReadResponse> {
            markAllCalls++
            return if (failMarkAll) {
                Response.error(500, """{"success":false,"message":"Server error marking all read"}""".toResponseBody())
            } else {
                Response.success(MarkAllReadResponse(success = true, updatedCount = 1, unreadCount = 0))
            }
        }

        override suspend fun registerDevice(request: RegisterDeviceRequest): Response<RegisterDeviceResponse> {
            return Response.success(RegisterDeviceResponse(success = true, registered = true))
        }
    }

    @Test
    fun testNotificationsListResponseParsing() {
        val json = """
            {
                "success": true,
                "message": "Notifications retrieved successfully.",
                "unread_count": 2,
                "count": 2,
                "notifications": [
                    {
                        "id": 101,
                        "recipient_user_id": 20,
                        "recipient_role": "student",
                        "batch_id": 1,
                        "type": "ai_feedback_approved",
                        "category": "PRACTICE",
                        "title": "Instructor Feedback & AI Evaluation Approved: Tatta Adavu",
                        "body": "Great Aramandi posture.",
                        "reference_type": "submission",
                        "reference_id": 23,
                        "is_read": false,
                        "is_unread": true,
                        "timestamp_text": "7 Dec, 8:30 AM · Unread"
                    },
                    {
                        "id": 100,
                        "recipient_user_id": 20,
                        "recipient_role": "student",
                        "batch_id": null,
                        "type": "program_announcement",
                        "category": "PROGRAMS",
                        "title": "Programme Announcement: Autumn Recital",
                        "body": "Join us on stage.",
                        "reference_type": "announcement",
                        "reference_id": 1,
                        "is_read": true,
                        "is_unread": false,
                        "timestamp_text": "6 Dec, 4:00 PM · Read"
                    }
                ]
            }
        """.trimIndent()

        val resp = gson.fromJson(json, NotificationsListResponse::class.java)
        assertTrue(resp.success)
        assertEquals(2, resp.unreadCount)
        assertEquals(2, resp.notifications.size)
        assertFalse(resp.notifications[0].isRead)
        assertEquals("submission", resp.notifications[0].referenceType)
        assertEquals(23, resp.notifications[0].referenceId)
        assertTrue(resp.notifications[1].isRead)
    }

    @Test
    fun testUnreadCountResponseParsing() {
        val json = """
            {
                "success": true,
                "unread_count": 3,
                "latest_id": 45,
                "recent_unread": []
            }
        """.trimIndent()
        val resp = gson.fromJson(json, UnreadCountResponse::class.java)
        assertTrue(resp.success)
        assertEquals(3, resp.unreadCount)
        assertEquals(45, resp.latestId)
    }

    @Test
    fun testChannelMappingAndBadgeStore() {
        assertEquals(NotificationHelper.CHANNEL_CLASSES, NotificationHelper.channelForCategory("CLASSES"))
        assertEquals(NotificationHelper.CHANNEL_PRACTICE, NotificationHelper.channelForCategory("PRACTICE"))
        assertEquals(NotificationHelper.CHANNEL_FEES, NotificationHelper.channelForCategory("FEES"))
        assertEquals(NotificationHelper.CHANNEL_PROGRAMS, NotificationHelper.channelForCategory("PROGRAMS"))
        assertEquals(NotificationHelper.CHANNEL_SYSTEM, NotificationHelper.channelForCategory("OTHER"))

        NotificationBadgeStore.update(5)
        assertEquals(5, NotificationBadgeStore.unreadCount.value)
        NotificationBadgeStore.reset()
        assertEquals(0, NotificationBadgeStore.unreadCount.value)
    }

    @Test
    fun testViewModelNoInitDuplicateAndRepositoryMarkReadServerConfirmation() = runBlocking {
        val fakeApi = FakeNotificationApiService(failMarkRead = true, failMarkAll = true)
        val repo = NotificationRepository(fakeApi)

        // Fix 4: constructing NotificationsViewModel must NOT fire init fetch (only LaunchedEffect triggers load)
        val vm = NotificationsViewModel(repo)
        assertEquals(0, fakeApi.listCalls)
        assertFalse(vm.uiState.value.isLoading)

        val listRes = repo.listNotifications()
        assertTrue(listRes.isSuccess)
        assertEquals(1, fakeApi.listCalls)
        assertEquals(1, NotificationBadgeStore.unreadCount.value)

        // Fix 5: failed markRead/markAllRead MUST fail and preserve badge count
        val failSingle = repo.markRead(37)
        assertTrue(failSingle.isFailure)
        assertEquals("DB failure", failSingle.exceptionOrNull()?.message)
        assertEquals(1, NotificationBadgeStore.unreadCount.value)

        val failAll = repo.markAllRead()
        assertTrue(failAll.isFailure)
        assertEquals("Server error marking all read", failAll.exceptionOrNull()?.message)
        assertEquals(1, NotificationBadgeStore.unreadCount.value)

        // Fix 5: only on server success does NotificationBadgeStore update to server's unreadCount
        fakeApi.failMarkRead = false
        val okSingle = repo.markRead(37)
        assertTrue(okSingle.isSuccess)
        assertEquals(0, NotificationBadgeStore.unreadCount.value)

        NotificationBadgeStore.update(1)
        fakeApi.failMarkAll = false
        val okAll = repo.markAllRead()
        assertTrue(okAll.isSuccess)
        assertEquals(0, NotificationBadgeStore.unreadCount.value)
    }

    @Test
    fun testNotificationBackStackAcrossAllRolesAndTrayDeepLinks() {
        // Student: Home -> Notifications -> FeesInvoices -> Back -> Notifications -> Back -> Home
        var stack = listOf(NotificationBackStack.homeScreenForRole("student"))
        assertEquals(listOf(Screen.StudentHome), stack)
        stack = NotificationBackStack.push(stack, Screen.Notifications)
        stack = NotificationBackStack.openFromNotification(stack, Screen.StudentHome, Screen.FeesInvoices, fromTrayDeepLink = false)
        assertEquals(listOf(Screen.StudentHome, Screen.Notifications, Screen.FeesInvoices), stack)
        stack = NotificationBackStack.pop(stack)
        assertEquals(Screen.Notifications, stack.last())
        stack = NotificationBackStack.pop(stack)
        assertEquals(listOf(Screen.StudentHome), stack)

        // Instructor: Dashboard -> Notifications -> ReviewPractice -> Back -> Notifications -> Back -> Dashboard
        var instStack = listOf(NotificationBackStack.homeScreenForRole("instructor"))
        instStack = NotificationBackStack.push(instStack, Screen.Notifications)
        instStack = NotificationBackStack.openFromNotification(instStack, Screen.InstructorDashboard, Screen.ReviewPractice, fromTrayDeepLink = false)
        assertEquals(listOf(Screen.InstructorDashboard, Screen.Notifications, Screen.ReviewPractice), instStack)
        instStack = NotificationBackStack.pop(instStack)
        assertEquals(Screen.Notifications, instStack.last())
        instStack = NotificationBackStack.pop(instStack)
        assertEquals(listOf(Screen.InstructorDashboard), instStack)

        // Admin: Dashboard -> Notifications -> FeeManagement -> Back -> Notifications -> Back -> Dashboard
        var admStack = listOf(NotificationBackStack.homeScreenForRole("admin"))
        admStack = NotificationBackStack.push(admStack, Screen.Notifications)
        admStack = NotificationBackStack.openFromNotification(admStack, Screen.AdministratorDashboard, Screen.FeeManagement, fromTrayDeepLink = false)
        assertEquals(listOf(Screen.AdministratorDashboard, Screen.Notifications, Screen.FeeManagement), admStack)
        admStack = NotificationBackStack.pop(admStack)
        assertEquals(Screen.Notifications, admStack.last())
        admStack = NotificationBackStack.pop(admStack)
        assertEquals(listOf(Screen.AdministratorDashboard), admStack)

        // Tray/Deep-link repeated opens must never duplicate screens
        var trayStack = NotificationBackStack.openFromNotification(listOf(Screen.StudentHome), Screen.StudentHome, Screen.PracticeLibrary, fromTrayDeepLink = true)
        trayStack = NotificationBackStack.openFromNotification(trayStack, Screen.StudentHome, Screen.PracticeLibrary, fromTrayDeepLink = true)
        assertEquals(listOf(Screen.StudentHome, Screen.Notifications, Screen.PracticeLibrary), trayStack)
        trayStack = NotificationBackStack.pop(trayStack)
        assertEquals(Screen.Notifications, trayStack.last())
        trayStack = NotificationBackStack.pop(trayStack)
        assertEquals(listOf(Screen.StudentHome), trayStack)

        // Bottom-bar top-level switching does not stack infinitely
        val tabStack = NotificationBackStack.switchTopLevel(Screen.InstructorDashboard, Screen.BatchStudentRoster)
        assertEquals(listOf(Screen.InstructorDashboard, Screen.BatchStudentRoster), tabStack)
        assertEquals(listOf(Screen.InstructorDashboard), NotificationBackStack.pop(tabStack))
    }
}
