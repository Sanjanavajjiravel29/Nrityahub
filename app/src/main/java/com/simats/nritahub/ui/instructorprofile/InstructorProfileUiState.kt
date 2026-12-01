package com.simats.nritahub.ui.instructorprofile

import com.simats.nritahub.ui.instructor.InstructorBatchCardItem
import com.simats.nritahub.ui.instructor.InstructorTab

data class InstructorSettingOption(
    val title: String,
    val subtitle: String,
    val actionType: String
)

sealed interface InstructorProfileNavigationEvent {
    data object None : InstructorProfileNavigationEvent
    data object NavigateToToday : InstructorProfileNavigationEvent
    data class NavigateToBatches(val batchId: Int? = null) : InstructorProfileNavigationEvent
    data object NavigateToReviews : InstructorProfileNavigationEvent
    data object EditProfileClicked : InstructorProfileNavigationEvent
    data object SignOutClicked : InstructorProfileNavigationEvent
}

data class InstructorProfileUiState(
    val headerNumber: String = "28",
    val title: String = "Your instructor profile",
    val instructorName: String = "Meera Iyer",
    val instructorTitle: String = "Bharatanatyam Instructor",
    val roleBadge: String = "Instructor",
    val academyName: String = "Sri Kanchi Shethira Kala Mandir",
    val yearsExperienceText: String = "8 years of teaching experience",
    val bioText: String = "I help young dancers build a strong foundation in Bharatanatyam, with care for posture, rhythm and expression. Every class is a small step towards confident, joyful practice.",
    val specialisations: List<String> = listOf("Bharatanatyam", "Adavu & posture", "Hasta basics"),
    val activeBatchesSummary: String = "0 active batches · 0 students",
    val teachingBatches: List<InstructorBatchCardItem> = emptyList(),
    val settingsOptions: List<InstructorSettingOption> = listOf(
        InstructorSettingOption("Account & security", "Contact details and password", "account"),
        InstructorSettingOption("Notification preferences", "Class reminders & submission alerts · On", "notifications"),
        InstructorSettingOption("Privacy & data consent", "Recording and student sharing settings", "privacy"),
        InstructorSettingOption("Help & academy contact", "office@srikanchikalamandir.example", "help")
    ),
    val appVersionFooter: String = "NrityaHub · Version 1.0 · Learning, together",
    val selectedTab: InstructorTab = InstructorTab.PROFILE,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val navigationEvent: InstructorProfileNavigationEvent = InstructorProfileNavigationEvent.None
)
