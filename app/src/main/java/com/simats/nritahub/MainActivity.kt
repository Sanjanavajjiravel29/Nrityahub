package com.simats.nritahub

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import com.simats.nritahub.data.repository.AuthRepository
import com.simats.nritahub.data.repository.NotificationRepository
import com.simats.nritahub.notifications.NotificationBackStack
import com.simats.nritahub.notifications.NotificationHelper
import com.simats.nritahub.notifications.NotificationNavigationPayload
import com.simats.nritahub.notifications.NotificationSyncManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.simats.nritahub.data.session.UserSessionManager
import com.simats.nritahub.ui.academy.JoinAcademyScreen
import com.simats.nritahub.ui.adavu.AdavuDetailScreen
import com.simats.nritahub.ui.adavu.AdavuPathScreen
import com.simats.nritahub.ui.admin.AdministratorDashboardScreen
import com.simats.nritahub.ui.adminprofile.AdministratorProfileScreen
import com.simats.nritahub.ui.adminprograms.AdminProgramsScreen
import com.simats.nritahub.ui.admintimetable.AdminTimetableScreen
import com.simats.nritahub.ui.attendance.AttendanceHistoryScreen
import com.simats.nritahub.ui.batches.ManageBatchesScreen
import com.simats.nritahub.ui.events.EventsAnnouncementsScreen
import com.simats.nritahub.ui.feemanagement.FeeManagementScreen
import com.simats.nritahub.ui.fees.FeesInvoicesScreen
import com.simats.nritahub.ui.home.HomeScreen
import com.simats.nritahub.ui.home.StudentHomeScreen
import com.simats.nritahub.ui.instructor.InstructorDashboardScreen
import com.simats.nritahub.ui.instructorprofile.InstructorProfileScreen
import com.simats.nritahub.ui.markattendance.MarkAttendanceScreen
import com.simats.nritahub.ui.notifications.NotificationsScreen
import com.simats.nritahub.ui.practice.PracticeLibraryScreen
import com.simats.nritahub.ui.progress.MyProgressScreen
import com.simats.nritahub.ui.reference.ReferenceLibraryScreen
import com.simats.nritahub.ui.review.ReviewPracticeScreen
import com.simats.nritahub.ui.roster.BatchStudentRosterScreen
import com.simats.nritahub.ui.roster.StudentDetailScreen
import com.simats.nritahub.ui.schedule.ClassScheduleScreen
import com.simats.nritahub.ui.splash.SplashScreen
import com.simats.nritahub.ui.submit.SubmitAssignmentScreen
import com.simats.nritahub.ui.theme.NritahubTheme

enum class Screen {
    Splash,                 // Page 1
    JoinAcademy,            // Page 2
    StudentHome,            // Page 7
    ClassSchedule,          // Page 8
    PracticeLibrary,        // Page 10
    AdavuPath,              // Guided Adavu Learning progression
    AdavuDetail,            // Guided Adavu lesson details & criteria
    SubmitAssignment,       // Page 13
    MyProgress,             // Page 14
    AttendanceHistory,      // Page 15
    FeesInvoices,           // Page 16
    EventsAnnouncements,    // Page 19
    Notifications,          // Page 21
    InstructorDashboard,    // Page 24
    BatchStudentRoster,     // Page 25
    StudentDetail,          // Instructor Student Profile / Details
    MarkAttendance,         // Page 26
    ReviewPractice,         // Page 27
    InstructorProfile,      // Page 28
    AdministratorDashboard, // Page 29
    ManageBatches,          // Page 30
    FeeManagement,          // Page 31
    AdministratorProfile,   // Page 32
    AdminPrograms,          // Admin Create & Manage Programs
    AdminTimetable,         // Admin Academy Class Schedule & Timetable
    ReferenceLibrary,       // Stage 2C
    Home
}

class MainActivity : ComponentActivity() {
    private val pendingNotificationState = mutableStateOf<NotificationNavigationPayload?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Ensure UserSessionManager & Notification Channels are initialized early
        UserSessionManager.getInstance(applicationContext)
        NotificationHelper.createNotificationChannels(applicationContext)
        pendingNotificationState.value = extractNotificationPayload(intent)
        enableEdgeToEdge()
        setContent {
            NritahubTheme {
                NrityaHubApp(
                    pendingNotification = pendingNotificationState.value,
                    onPendingNotificationConsumed = { pendingNotificationState.value = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        pendingNotificationState.value = extractNotificationPayload(intent)
    }

    private fun extractNotificationPayload(intent: Intent?): NotificationNavigationPayload? {
        if (intent == null || !intent.getBooleanExtra(NotificationHelper.EXTRA_FROM_NOTIFICATION, false)) {
            return null
        }
        val notifId = intent.getIntExtra(NotificationHelper.EXTRA_NOTIF_ID, 0)
        val type = intent.getStringExtra(NotificationHelper.EXTRA_NOTIF_TYPE) ?: ""
        val category = intent.getStringExtra(NotificationHelper.EXTRA_NOTIF_CATEGORY) ?: "SYSTEM"
        val refType = intent.getStringExtra(NotificationHelper.EXTRA_REF_TYPE)?.takeIf { it.isNotBlank() }
        val refId = intent.getIntExtra(NotificationHelper.EXTRA_REF_ID, -1).takeIf { it > 0 }
        val batchId = intent.getIntExtra(NotificationHelper.EXTRA_BATCH_ID, -1).takeIf { it > 0 }
        val role = intent.getStringExtra(NotificationHelper.EXTRA_RECIPIENT_ROLE)?.takeIf { it.isNotBlank() }
        return NotificationNavigationPayload(
            notificationId = notifId,
            type = type,
            category = category,
            referenceType = refType,
            referenceId = refId,
            batchId = batchId,
            recipientRole = role
        )
    }
}

@Composable
fun NrityaHubApp(
    pendingNotification: NotificationNavigationPayload? = null,
    onPendingNotificationConsumed: () -> Unit = {}
) {
    val context = LocalContext.current
    val sessionManager = remember { UserSessionManager.getInstance(context) }

    // Start screen: if user already has an active session, direct to their dashboard; otherwise default to JoinAcademy
    val initialScreen = remember {
        if (sessionManager.isLoggedIn()) {
            when (sessionManager.getUserRole()?.lowercase()?.trim()) {
                "admin" -> Screen.AdministratorDashboard
                "instructor" -> Screen.InstructorDashboard
                "student" -> Screen.StudentHome
                else -> Screen.JoinAcademy
            }
        } else {
            Screen.JoinAcademy
        }
    }

    var backStack by remember { mutableStateOf(listOf(initialScreen)) }
    val currentScreen = backStack.lastOrNull() ?: Screen.JoinAcademy
    var selectedReviewSubmissionId by remember { mutableStateOf<Int?>(null) }
    var selectedPracticeHomeworkId by remember { mutableStateOf<Int?>(null) }
    var selectedRosterBatchId by remember { mutableStateOf<Int?>(null) }
    var selectedRosterStudentId by remember { mutableStateOf<Int?>(null) }
    var selectedAdavuId by remember { mutableStateOf<Int?>(null) }
    val coroutineScope = rememberCoroutineScope()
    val authRepository = remember { AuthRepository() }
    val notificationRepository = remember { NotificationRepository() }

    val roleHome: () -> Screen = {
        NotificationBackStack.homeScreenForRole(sessionManager.getUserRole())
    }
    val pushScreen: (Screen) -> Unit = { target ->
        backStack = NotificationBackStack.push(backStack, target)
    }
    val switchTopLevel: (Screen) -> Unit = { target ->
        backStack = NotificationBackStack.switchTopLevel(roleHome(), target)
    }
    val replaceRoot: (Screen) -> Unit = { root ->
        backStack = listOf(root)
    }
    val popBack: () -> Unit = {
        if (currentScreen == Screen.ReviewPractice) {
            selectedReviewSubmissionId = null
        } else if (currentScreen == Screen.SubmitAssignment) {
            selectedPracticeHomeworkId = null
        } else if (currentScreen == Screen.AdavuDetail) {
            selectedAdavuId = null
        }
        backStack = NotificationBackStack.pop(backStack)
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ -> }

    // Shared secure logout routine across all user roles
    val handleLogout: () -> Unit = {
        coroutineScope.launch {
            try {
                NotificationSyncManager.unregisterAndClear(context, notificationRepository)
                authRepository.logout()
            } catch (_: Exception) {
                // Safely handle network error or server offline
            } finally {
                NotificationHelper.cancelAllNotifications(context)
                sessionManager.clearSession()
                selectedPracticeHomeworkId = null
                selectedReviewSubmissionId = null
                selectedRosterBatchId = null
                selectedRosterStudentId = null
                selectedAdavuId = null
                replaceRoot(Screen.JoinAcademy)
            }
        }
    }

    // Role-based deep navigation handler for both in-app notification taps and system tray intents
    val navigateFromNotification: (NotificationNavigationPayload, Boolean) -> Unit = { payload, alreadyMarkedRead ->
        val activeRole = sessionManager.getUserRole()?.lowercase()?.trim()
        if (sessionManager.isLoggedIn() && activeRole != null &&
            (payload.recipientRole.isNullOrBlank() || payload.recipientRole.lowercase().trim() == activeRole)
        ) {
            if (!alreadyMarkedRead && payload.notificationId > 0) {
                coroutineScope.launch {
                    notificationRepository.markRead(payload.notificationId)
                }
            }
            val typeLower = payload.type.lowercase().trim()
            val refLower = payload.referenceType?.lowercase()?.trim() ?: ""
            val catUpper = payload.category.uppercase().trim()

            val targetScreen = when (activeRole) {
                "student" -> {
                    when {
                        refLower == "homework" || typeLower in setOf("homework_assigned", "homework_deadline") ->
                            Screen.PracticeLibrary
                        refLower == "submission" || typeLower in setOf("instructor_feedback", "ai_feedback_approved") ->
                            Screen.MyProgress
                        refLower == "fee" || catUpper == "FEES" ->
                            Screen.FeesInvoices
                        refLower == "announcement" || catUpper == "PROGRAMS" ->
                            Screen.EventsAnnouncements
                        refLower == "batch" || typeLower in setOf("schedule_change", "batch_assigned") ->
                            Screen.ClassSchedule
                        else -> Screen.Notifications
                    }
                }
                "instructor" -> {
                    when {
                        refLower == "submission" || typeLower in setOf("homework_submitted", "video_uploaded", "ai_completed", "ai_failed") -> {
                            selectedReviewSubmissionId = payload.referenceId
                            Screen.ReviewPractice
                        }
                        refLower == "batch" || typeLower in setOf("student_assigned", "batch_assigned", "schedule_change") -> {
                            selectedRosterBatchId = payload.batchId ?: payload.referenceId
                            Screen.BatchStudentRoster
                        }
                        refLower == "announcement" || catUpper == "PROGRAMS" -> {
                            Screen.EventsAnnouncements
                        }
                        else -> Screen.Notifications
                    }
                }
                "admin" -> {
                    when {
                        refLower == "fee" || catUpper == "FEES" -> Screen.FeeManagement
                        refLower == "attendance" || typeLower == "attendance_alert" -> Screen.MarkAttendance
                        refLower == "announcement" || catUpper == "PROGRAMS" -> Screen.AdminPrograms
                        refLower in setOf("user", "batch") || typeLower in setOf("new_account", "batch_assignment", "schedule_change") ->
                            Screen.ManageBatches
                        else -> Screen.Notifications
                    }
                }
                else -> Screen.Notifications
            }

            backStack = NotificationBackStack.openFromNotification(
                currentStack = backStack,
                roleHome = roleHome(),
                target = targetScreen,
                fromTrayDeepLink = !alreadyMarkedRead
            )
        } else {
            // Logged-out or role mismatch -> never reveal protected screens
            NotificationHelper.cancelAllNotifications(context)
            if (!sessionManager.isLoggedIn()) {
                replaceRoot(Screen.JoinAcademy)
            }
        }
    }

    val isAuthenticated = sessionManager.isLoggedIn() && currentScreen !in setOf(Screen.Splash, Screen.JoinAcademy)
    LaunchedEffect(isAuthenticated) {
        if (isAuthenticated) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !NotificationHelper.hasNotificationPermission(context)) {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
            NotificationSyncManager.registerDevice(context, notificationRepository)
            while (isActive) {
                val tokenValid = NotificationSyncManager.syncOnce(context, notificationRepository)
                if (!tokenValid) {
                    sessionManager.clearSession()
                    replaceRoot(Screen.JoinAcademy)
                    break
                }
                delay(15_000L)
            }
        }
    }

    LaunchedEffect(pendingNotification, isAuthenticated) {
        if (pendingNotification != null) {
            navigateFromNotification(pendingNotification, false)
            onPendingNotificationConsumed()
        }
    }

    // Prevent hardware back button from navigating back to authenticated screens after logout
    BackHandler(enabled = (currentScreen == Screen.JoinAcademy)) {
        (context as? ComponentActivity)?.finish()
    }

    // Unified hardware Back navigation preserving Notifications & role back stacks cleanly
    BackHandler(enabled = (backStack.size > 1 && currentScreen != Screen.JoinAcademy && currentScreen != Screen.Splash)) {
        popBack()
    }

    when (currentScreen) {
        Screen.Splash -> {
            SplashScreen(
                onNavigateToHome = { replaceRoot(Screen.JoinAcademy) },
                onNavigateToSignIn = { replaceRoot(Screen.JoinAcademy) }
            )
        }
        Screen.JoinAcademy -> {
            JoinAcademyScreen(
                onBackToSplash = { replaceRoot(Screen.Splash) },
                onSignInSuccess = { role ->
                    replaceRoot(NotificationBackStack.homeScreenForRole(role))
                },
                onNavigateToSignUp = { /* Disabled: accounts are created by administrator */ }
            )
        }
        Screen.StudentHome -> {
            val activeUserId = sessionManager.getUserId()
            androidx.compose.runtime.key(activeUserId) {
                StudentHomeScreen(
                    onNavigateToClassDetails = { switchTopLevel(Screen.ClassSchedule) },
                    onNavigateToSadhana = { hwId ->
                        selectedPracticeHomeworkId = hwId
                        pushScreen(Screen.SubmitAssignment)
                    },
                    onNavigateToEvents = { pushScreen(Screen.EventsAnnouncements) },
                    onNavigateToNotifications = { pushScreen(Screen.Notifications) },
                    onNavigateToFees = { pushScreen(Screen.FeesInvoices) },
                    onNavigateToAttendance = { pushScreen(Screen.AttendanceHistory) },
                    onNavigateToSchedule = { switchTopLevel(Screen.ClassSchedule) },
                    onNavigateToPractice = { switchTopLevel(Screen.PracticeLibrary) },
                    onNavigateToProgress = { switchTopLevel(Screen.MyProgress) },
                    onLogout = handleLogout
                )
            }
        }
        Screen.ClassSchedule -> {
            val activeUserId = sessionManager.getUserId()
            androidx.compose.runtime.key(activeUserId) {
                ClassScheduleScreen(
                    onNavigateToHome = { replaceRoot(Screen.StudentHome) },
                    onNavigateToClassDetail = { switchTopLevel(Screen.ClassSchedule) },
                    onNavigateToPractice = { switchTopLevel(Screen.PracticeLibrary) },
                    onNavigateToProgress = { switchTopLevel(Screen.MyProgress) }
                )
            }
        }
        Screen.PracticeLibrary -> {
            val activeUserId = sessionManager.getUserId()
            androidx.compose.runtime.key(activeUserId) {
                PracticeLibraryScreen(
                    onNavigateToHome = { replaceRoot(Screen.StudentHome) },
                    onNavigateToAssignment = { hwId ->
                        selectedPracticeHomeworkId = hwId
                        pushScreen(Screen.SubmitAssignment)
                    },
                    onNavigateToSchedule = { switchTopLevel(Screen.ClassSchedule) },
                    onNavigateToProgress = { switchTopLevel(Screen.MyProgress) },
                    onNavigateToAdavuLearning = { pushScreen(Screen.AdavuPath) }
                )
            }
        }
        Screen.AdavuPath -> {
            val activeUserId = sessionManager.getUserId()
            androidx.compose.runtime.key(activeUserId) {
                AdavuPathScreen(
                    onBackToPrevious = popBack,
                    onNavigateToAdavuDetail = { adavuId ->
                        selectedAdavuId = adavuId
                        pushScreen(Screen.AdavuDetail)
                    }
                )
            }
        }
        Screen.AdavuDetail -> {
            val activeUserId = sessionManager.getUserId()
            val targetAdavuId = selectedAdavuId ?: 0
            androidx.compose.runtime.key(activeUserId, targetAdavuId) {
                AdavuDetailScreen(
                    adavuId = targetAdavuId,
                    onBackToPrevious = popBack
                )
            }
        }
        Screen.SubmitAssignment -> {
            val activeUserId = sessionManager.getUserId()
            androidx.compose.runtime.key(activeUserId) {
                SubmitAssignmentScreen(
                    initialHomeworkId = selectedPracticeHomeworkId,
                    onBackToPrevious = popBack,
                    onSubmitSuccess = popBack
                )
            }
        }
        Screen.MyProgress -> {
            val activeUserId = sessionManager.getUserId()
            androidx.compose.runtime.key(activeUserId) {
                MyProgressScreen(
                    onNavigateToHome = { replaceRoot(Screen.StudentHome) },
                    onNavigateToSchedule = { switchTopLevel(Screen.ClassSchedule) },
                    onNavigateToPractice = { switchTopLevel(Screen.PracticeLibrary) },
                    onNavigateToAttendanceHistory = { pushScreen(Screen.AttendanceHistory) }
                )
            }
        }
        Screen.AttendanceHistory -> {
            val activeUserId = sessionManager.getUserId()
            androidx.compose.runtime.key(activeUserId) {
                AttendanceHistoryScreen(
                    onBackToPrevious = popBack
                )
            }
        }
        Screen.FeesInvoices -> {
            val activeUserId = sessionManager.getUserId()
            androidx.compose.runtime.key(activeUserId) {
                FeesInvoicesScreen(
                    onBackToPrevious = popBack
                )
            }
        }
        Screen.EventsAnnouncements -> {
            EventsAnnouncementsScreen(
                onBackToPrevious = popBack
            )
        }
        Screen.Notifications -> {
            val activeUserId = sessionManager.getUserId()
            androidx.compose.runtime.key(activeUserId) {
                NotificationsScreen(
                    onBackToPrevious = popBack,
                    onNavigateToTarget = { item ->
                        navigateFromNotification(
                            NotificationNavigationPayload(
                                notificationId = item.numericId,
                                type = item.type,
                                category = item.category.name,
                                referenceType = item.referenceType,
                                referenceId = item.referenceId,
                                batchId = item.batchId,
                                recipientRole = item.recipientRole.ifBlank { sessionManager.getUserRole() }
                            ),
                            true
                        )
                    }
                )
            }
        }
        Screen.InstructorDashboard -> {
            InstructorDashboardScreen(
                onNavigateToNotifications = { pushScreen(Screen.Notifications) },
                onMarkAttendanceClicked = { pushScreen(Screen.MarkAttendance) },
                onReviewClicked = { subId ->
                    selectedReviewSubmissionId = subId
                    pushScreen(Screen.ReviewPractice)
                },
                onNavigateToBatches = {
                    selectedRosterBatchId = null
                    switchTopLevel(Screen.BatchStudentRoster)
                },
                onNavigateToProfile = { switchTopLevel(Screen.InstructorProfile) },
                onNavigateToReferenceLibrary = { pushScreen(Screen.ReferenceLibrary) }
            )
        }
        Screen.BatchStudentRoster -> {
            BatchStudentRosterScreen(
                initialBatchId = selectedRosterBatchId,
                onNavigateToToday = { replaceRoot(Screen.InstructorDashboard) },
                onNavigateToReviews = {
                    selectedReviewSubmissionId = null
                    switchTopLevel(Screen.ReviewPractice)
                },
                onNavigateToProfile = { switchTopLevel(Screen.InstructorProfile) },
                onNavigateToStudentDetail = { studentId, batchId ->
                    selectedRosterStudentId = studentId
                    selectedRosterBatchId = batchId
                    pushScreen(Screen.StudentDetail)
                },
                onNavigateToAttendance = { pushScreen(Screen.MarkAttendance) }
            )
        }
        Screen.StudentDetail -> {
            val targetStudentId = selectedRosterStudentId
            if (targetStudentId == null || targetStudentId <= 0) {
                popBack()
            } else {
                StudentDetailScreen(
                    studentId = targetStudentId,
                    onBackToPrevious = popBack,
                    onOpenSubmissionReview = { subId ->
                        selectedReviewSubmissionId = subId
                        pushScreen(Screen.ReviewPractice)
                    }
                )
            }
        }
        Screen.MarkAttendance -> {
            MarkAttendanceScreen(
                onBackToPrevious = popBack
            )
        }
        Screen.ReviewPractice -> {
            val isInstructorRole = sessionManager.getUserRole()?.lowercase()?.trim() != "admin"
            ReviewPracticeScreen(
                initialSubmissionId = selectedReviewSubmissionId,
                showInstructorBottomBar = isInstructorRole,
                onNavigateToToday = {
                    selectedReviewSubmissionId = null
                    replaceRoot(Screen.InstructorDashboard)
                },
                onNavigateToBatches = {
                    selectedReviewSubmissionId = null
                    switchTopLevel(Screen.BatchStudentRoster)
                },
                onNavigateToProfile = {
                    selectedReviewSubmissionId = null
                    switchTopLevel(Screen.InstructorProfile)
                },
                onBackToPrevious = popBack
            )
        }
        Screen.InstructorProfile -> {
            InstructorProfileScreen(
                onNavigateToToday = { replaceRoot(Screen.InstructorDashboard) },
                onNavigateToBatches = { batchId ->
                    selectedRosterBatchId = batchId
                    switchTopLevel(Screen.BatchStudentRoster)
                },
                onNavigateToReviews = {
                    selectedReviewSubmissionId = null
                    switchTopLevel(Screen.ReviewPractice)
                },
                onSignOut = handleLogout
            )
        }
        Screen.AdministratorDashboard -> {
            AdministratorDashboardScreen(
                onNavigateToPrograms = { pushScreen(Screen.AdminPrograms) },
                onNavigateToFees = { pushScreen(Screen.FeeManagement) },
                onNavigateToSchedule = { pushScreen(Screen.AdminTimetable) },
                onNavigateToProfile = { pushScreen(Screen.AdministratorProfile) },
                onNavigateToBatches = { pushScreen(Screen.ManageBatches) },
                onNavigateToAttendance = { pushScreen(Screen.MarkAttendance) },
                onNavigateToReferenceLibrary = { pushScreen(Screen.ReferenceLibrary) },
                onNavigateToNotifications = { pushScreen(Screen.Notifications) }
            )
        }
        Screen.AdminPrograms -> {
            AdminProgramsScreen(
                onBackToPrevious = popBack
            )
        }
        Screen.AdminTimetable -> {
            AdminTimetableScreen(
                onBackToPrevious = popBack
            )
        }
        Screen.ReferenceLibrary -> {
            ReferenceLibraryScreen(
                onBackToPrevious = popBack
            )
        }
        Screen.ManageBatches -> {
            ManageBatchesScreen(
                onNavigateToOverview = { replaceRoot(Screen.AdministratorDashboard) },
                onNavigateToFees = { switchTopLevel(Screen.FeeManagement) },
                onNavigateToProfile = { switchTopLevel(Screen.AdministratorProfile) }
            )
        }
        Screen.FeeManagement -> {
            FeeManagementScreen(
                onNavigateToOverview = { replaceRoot(Screen.AdministratorDashboard) },
                onNavigateToBatches = { switchTopLevel(Screen.ManageBatches) },
                onNavigateToProfile = { switchTopLevel(Screen.AdministratorProfile) }
            )
        }
        Screen.AdministratorProfile -> {
            AdministratorProfileScreen(
                onNavigateToOverview = { replaceRoot(Screen.AdministratorDashboard) },
                onNavigateToBatches = { switchTopLevel(Screen.ManageBatches) },
                onNavigateToFees = { switchTopLevel(Screen.FeeManagement) },
                onSignOut = handleLogout
            )
        }
        Screen.Home -> {
            HomeScreen(
                onBackToSplash = { replaceRoot(Screen.StudentHome) }
            )
        }
    }
}
