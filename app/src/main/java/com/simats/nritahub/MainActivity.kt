package com.simats.nritahub

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.rememberCoroutineScope
import com.simats.nritahub.data.repository.AuthRepository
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
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Ensure UserSessionManager singleton is eagerly initialized with application context
        UserSessionManager.getInstance(applicationContext)
        enableEdgeToEdge()
        setContent {
            NritahubTheme {
                NrityaHubApp()
            }
        }
    }
}

@Composable
fun NrityaHubApp() {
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

    var currentScreen by remember { mutableStateOf(initialScreen) }
    var selectedReviewSubmissionId by remember { mutableStateOf<Int?>(null) }
    var selectedPracticeHomeworkId by remember { mutableStateOf<Int?>(null) }
    var selectedRosterBatchId by remember { mutableStateOf<Int?>(null) }
    var selectedRosterStudentId by remember { mutableStateOf<Int?>(null) }
    var reviewPracticeOrigin by remember { mutableStateOf(Screen.InstructorDashboard) }
    var submitAssignmentOrigin by remember { mutableStateOf(Screen.StudentHome) }
    val coroutineScope = rememberCoroutineScope()
    val authRepository = remember { AuthRepository() }

    // Shared secure logout routine across all user roles
    val handleLogout: () -> Unit = {
        coroutineScope.launch {
            try {
                authRepository.logout()
            } catch (_: Exception) {
                // Safely handle network error or server offline
            } finally {
                sessionManager.clearSession()
                selectedPracticeHomeworkId = null
                selectedReviewSubmissionId = null
                selectedRosterBatchId = null
                selectedRosterStudentId = null
                currentScreen = Screen.JoinAcademy
            }
        }
    }

    // Prevent hardware back button from navigating back to authenticated screens after logout
    BackHandler(enabled = (currentScreen == Screen.JoinAcademy)) {
        (context as? ComponentActivity)?.finish()
    }

    // Admin system back button returns to Admin Overview from Admin sub-screens
    BackHandler(
        enabled = currentScreen in setOf(
            Screen.ManageBatches,
            Screen.FeeManagement,
            Screen.AdministratorProfile,
            Screen.AdminPrograms,
            Screen.AdminTimetable
        )
    ) {
        currentScreen = Screen.AdministratorDashboard
    }

    when (currentScreen) {
        Screen.Splash -> {
            SplashScreen(
                onNavigateToHome = { currentScreen = Screen.JoinAcademy },
                onNavigateToSignIn = { currentScreen = Screen.JoinAcademy }
            )
        }
        Screen.JoinAcademy -> {
            JoinAcademyScreen(
                onBackToSplash = { currentScreen = Screen.Splash },
                onSignInSuccess = { role ->
                    currentScreen = when (role.lowercase().trim()) {
                        "admin" -> Screen.AdministratorDashboard
                        "instructor" -> Screen.InstructorDashboard
                        "student" -> Screen.StudentHome
                        else -> Screen.StudentHome
                    }
                },
                onNavigateToSignUp = { /* Disabled: accounts are created by administrator */ }
            )
        }
        Screen.StudentHome -> {
            val activeUserId = sessionManager.getUserId()
            androidx.compose.runtime.key(activeUserId) {
                StudentHomeScreen(
                    onNavigateToClassDetails = { currentScreen = Screen.ClassSchedule },
                    onNavigateToSadhana = { hwId ->
                        selectedPracticeHomeworkId = hwId
                        submitAssignmentOrigin = Screen.StudentHome
                        currentScreen = Screen.SubmitAssignment
                    },
                    onNavigateToEvents = { currentScreen = Screen.EventsAnnouncements },
                    onNavigateToNotifications = { currentScreen = Screen.Notifications },
                    onNavigateToFees = { currentScreen = Screen.FeesInvoices },
                    onNavigateToAttendance = { currentScreen = Screen.AttendanceHistory },
                    onNavigateToSchedule = { currentScreen = Screen.ClassSchedule },
                    onNavigateToPractice = { currentScreen = Screen.PracticeLibrary },
                    onNavigateToProgress = { currentScreen = Screen.MyProgress },
                    onLogout = handleLogout
                )
            }
        }
        Screen.ClassSchedule -> {
            val activeUserId = sessionManager.getUserId()
            androidx.compose.runtime.key(activeUserId) {
                ClassScheduleScreen(
                    onNavigateToHome = { currentScreen = Screen.StudentHome },
                    onNavigateToClassDetail = { currentScreen = Screen.ClassSchedule },
                    onNavigateToPractice = { currentScreen = Screen.PracticeLibrary },
                    onNavigateToProgress = { currentScreen = Screen.MyProgress }
                )
            }
        }
        Screen.PracticeLibrary -> {
            val activeUserId = sessionManager.getUserId()
            androidx.compose.runtime.key(activeUserId) {
                PracticeLibraryScreen(
                    onNavigateToHome = { currentScreen = Screen.StudentHome },
                    onNavigateToAssignment = { hwId ->
                        selectedPracticeHomeworkId = hwId
                        submitAssignmentOrigin = Screen.PracticeLibrary
                        currentScreen = Screen.SubmitAssignment
                    },
                    onNavigateToSchedule = { currentScreen = Screen.ClassSchedule },
                    onNavigateToProgress = { currentScreen = Screen.MyProgress }
                )
            }
        }
        Screen.SubmitAssignment -> {
            val activeUserId = sessionManager.getUserId()
            androidx.compose.runtime.key(activeUserId) {
                SubmitAssignmentScreen(
                    initialHomeworkId = selectedPracticeHomeworkId,
                    onBackToPrevious = { currentScreen = submitAssignmentOrigin },
                    onSubmitSuccess = { currentScreen = submitAssignmentOrigin }
                )
            }
        }
        Screen.MyProgress -> {
            val activeUserId = sessionManager.getUserId()
            androidx.compose.runtime.key(activeUserId) {
                MyProgressScreen(
                    onNavigateToHome = { currentScreen = Screen.StudentHome },
                    onNavigateToSchedule = { currentScreen = Screen.ClassSchedule },
                    onNavigateToPractice = { currentScreen = Screen.PracticeLibrary },
                    onNavigateToAttendanceHistory = { currentScreen = Screen.AttendanceHistory }
                )
            }
        }
        Screen.AttendanceHistory -> {
            val activeUserId = sessionManager.getUserId()
            androidx.compose.runtime.key(activeUserId) {
                AttendanceHistoryScreen(
                    onBackToPrevious = { currentScreen = Screen.StudentHome }
                )
            }
        }
        Screen.FeesInvoices -> {
            val activeUserId = sessionManager.getUserId()
            androidx.compose.runtime.key(activeUserId) {
                FeesInvoicesScreen(
                    onBackToPrevious = { currentScreen = Screen.StudentHome }
                )
            }
        }
        Screen.EventsAnnouncements -> {
            EventsAnnouncementsScreen(
                onBackToPrevious = { currentScreen = Screen.StudentHome }
            )
        }
        Screen.Notifications -> {
            val activeUserId = sessionManager.getUserId()
            androidx.compose.runtime.key(activeUserId) {
                NotificationsScreen(
                    onBackToPrevious = { currentScreen = Screen.StudentHome }
                )
            }
        }
        Screen.InstructorDashboard -> {
            InstructorDashboardScreen(
                onNavigateToNotifications = { currentScreen = Screen.Notifications },
                onMarkAttendanceClicked = { currentScreen = Screen.MarkAttendance },
                onReviewClicked = { subId ->
                    selectedReviewSubmissionId = subId
                    reviewPracticeOrigin = Screen.InstructorDashboard
                    currentScreen = Screen.ReviewPractice
                },
                onNavigateToBatches = {
                    selectedRosterBatchId = null
                    currentScreen = Screen.BatchStudentRoster
                },
                onNavigateToProfile = { currentScreen = Screen.InstructorProfile },
                onNavigateToReferenceLibrary = { currentScreen = Screen.ReferenceLibrary }
            )
        }
        Screen.BatchStudentRoster -> {
            BatchStudentRosterScreen(
                initialBatchId = selectedRosterBatchId,
                onNavigateToToday = { currentScreen = Screen.InstructorDashboard },
                onNavigateToReviews = {
                    selectedReviewSubmissionId = null
                    reviewPracticeOrigin = Screen.BatchStudentRoster
                    currentScreen = Screen.ReviewPractice
                },
                onNavigateToProfile = { currentScreen = Screen.InstructorProfile },
                onNavigateToStudentDetail = { studentId, batchId ->
                    selectedRosterStudentId = studentId
                    selectedRosterBatchId = batchId
                    currentScreen = Screen.StudentDetail
                },
                onNavigateToAttendance = { currentScreen = Screen.MarkAttendance }
            )
        }
        Screen.StudentDetail -> {
            val targetStudentId = selectedRosterStudentId
            if (targetStudentId == null || targetStudentId <= 0) {
                currentScreen = Screen.BatchStudentRoster
            } else {
                StudentDetailScreen(
                    studentId = targetStudentId,
                    onBackToPrevious = { currentScreen = Screen.BatchStudentRoster },
                    onOpenSubmissionReview = { subId ->
                        selectedReviewSubmissionId = subId
                        reviewPracticeOrigin = Screen.StudentDetail
                        currentScreen = Screen.ReviewPractice
                    }
                )
            }
        }
        Screen.MarkAttendance -> {
            MarkAttendanceScreen(
                onBackToPrevious = {
                    currentScreen = if (sessionManager.getUserRole()?.lowercase()?.trim() == "admin") {
                        Screen.AdministratorDashboard
                    } else {
                        Screen.InstructorDashboard
                    }
                }
            )
        }
        Screen.ReviewPractice -> {
            val isInstructorRole = sessionManager.getUserRole()?.lowercase()?.trim() != "admin"
            ReviewPracticeScreen(
                initialSubmissionId = selectedReviewSubmissionId,
                showInstructorBottomBar = isInstructorRole,
                onNavigateToToday = {
                    selectedReviewSubmissionId = null
                    currentScreen = Screen.InstructorDashboard
                },
                onNavigateToBatches = {
                    selectedReviewSubmissionId = null
                    currentScreen = Screen.BatchStudentRoster
                },
                onNavigateToProfile = {
                    selectedReviewSubmissionId = null
                    currentScreen = Screen.InstructorProfile
                },
                onBackToPrevious = {
                    selectedReviewSubmissionId = null
                    currentScreen = if (sessionManager.getUserRole()?.lowercase()?.trim() == "admin") {
                        Screen.AdministratorDashboard
                    } else if (reviewPracticeOrigin == Screen.StudentDetail && selectedRosterStudentId != null) {
                        Screen.StudentDetail
                    } else {
                        Screen.InstructorDashboard
                    }
                }
            )
        }
        Screen.InstructorProfile -> {
            InstructorProfileScreen(
                onNavigateToToday = { currentScreen = Screen.InstructorDashboard },
                onNavigateToBatches = { batchId ->
                    selectedRosterBatchId = batchId
                    currentScreen = Screen.BatchStudentRoster
                },
                onNavigateToReviews = {
                    selectedReviewSubmissionId = null
                    reviewPracticeOrigin = Screen.InstructorProfile
                    currentScreen = Screen.ReviewPractice
                },
                onSignOut = handleLogout
            )
        }
        Screen.AdministratorDashboard -> {
            AdministratorDashboardScreen(
                onNavigateToPrograms = { currentScreen = Screen.AdminPrograms },
                onNavigateToFees = { currentScreen = Screen.FeeManagement },
                onNavigateToSchedule = { currentScreen = Screen.AdminTimetable },
                onNavigateToProfile = { currentScreen = Screen.AdministratorProfile },
                onNavigateToBatches = { currentScreen = Screen.ManageBatches },
                onNavigateToAttendance = { currentScreen = Screen.MarkAttendance },
                onNavigateToReferenceLibrary = { currentScreen = Screen.ReferenceLibrary }
            )
        }
        Screen.AdminPrograms -> {
            AdminProgramsScreen(
                onBackToPrevious = { currentScreen = Screen.AdministratorDashboard }
            )
        }
        Screen.AdminTimetable -> {
            AdminTimetableScreen(
                onBackToPrevious = { currentScreen = Screen.AdministratorDashboard }
            )
        }
        Screen.ReferenceLibrary -> {
            ReferenceLibraryScreen(
                onBackToPrevious = {
                    currentScreen = when (sessionManager.getUserRole()?.lowercase()?.trim()) {
                        "admin" -> Screen.AdministratorDashboard
                        "instructor" -> Screen.InstructorDashboard
                        else -> Screen.StudentHome
                    }
                }
            )
        }
        Screen.ManageBatches -> {
            ManageBatchesScreen(
                onNavigateToOverview = { currentScreen = Screen.AdministratorDashboard },
                onNavigateToFees = { currentScreen = Screen.FeeManagement },
                onNavigateToProfile = { currentScreen = Screen.AdministratorProfile }
            )
        }
        Screen.FeeManagement -> {
            FeeManagementScreen(
                onNavigateToOverview = { currentScreen = Screen.AdministratorDashboard },
                onNavigateToBatches = { currentScreen = Screen.ManageBatches },
                onNavigateToProfile = { currentScreen = Screen.AdministratorProfile }
            )
        }
        Screen.AdministratorProfile -> {
            AdministratorProfileScreen(
                onNavigateToOverview = { currentScreen = Screen.AdministratorDashboard },
                onNavigateToBatches = { currentScreen = Screen.ManageBatches },
                onNavigateToFees = { currentScreen = Screen.FeeManagement },
                onSignOut = handleLogout
            )
        }
        Screen.Home -> {
            HomeScreen(
                onBackToSplash = { currentScreen = Screen.StudentHome }
            )
        }
    }
}
