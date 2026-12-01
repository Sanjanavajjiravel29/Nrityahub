package com.simats.nritahub.ui.admin

enum class AdminTab { OVERVIEW, BATCHES, FEES, PROFILE }

data class AttentionItem(
    val title: String,
    val subtitle: String,
    val actionType: String
)

sealed interface AdministratorDashboardNavigationEvent {
    data object None : AdministratorDashboardNavigationEvent
    data object NavigateBack : AdministratorDashboardNavigationEvent
    data object ManageCollections : AdministratorDashboardNavigationEvent
    data object ManageSchedules : AdministratorDashboardNavigationEvent
    data object PublishProgramClicked : AdministratorDashboardNavigationEvent
    data object TimetableClicked : AdministratorDashboardNavigationEvent
    data class AttentionItemClicked(val actionType: String) : AdministratorDashboardNavigationEvent
}

data class AdministratorDashboardUiState(
    val headerNumber: String = "29",
    val title: String = "Your academy, in focus",
    val academyAndDateText: String = "Sri Kanchi Shethira Kala Mandir",
    val roleSummaryText: String = "Academy Overview",
    val enrolledStudentsCount: String = "--",
    val batchEnrollmentsCount: String = "--",
    val activeInstructorsCount: String = "--",
    val activeStaffCount: String = "--",
    val activeBatchesCount: String = "--",
    val calculatedSalaryTotal: String = "${RUPEE_SYMBOL}--",
    val payrollPeriodLabel: String = "December 2026",
    val feeCollectionTitle: String = "Fee collection summary",
    val feePercentageText: String = "-- collected",
    val totalCollectedAmount: String = "${RUPEE_SYMBOL}--",
    val totalBilledText: String = "Loading billing summary...",
    val collectionProgress: Float = 0f,
    val pendingAmountText: String = "Pending ${RUPEE_SYMBOL}--",
    val overdueAmountText: String = "Overdue ${RUPEE_SYMBOL}--",
    val attentionTitle: String = "Admin Quick Controls",
    val attentionItems: List<AttentionItem> = listOf(
        AttentionItem("Reference Video Library", "Foundation Adavu demonstration videos & AI references", "reference_library"),
        AttentionItem("Manage Batches & Name Lists", "Student & staff rosters", "nav_page_30"),
        AttentionItem("Mark & Review Attendance", "Batch student attendance records", "attendance"),
        AttentionItem("Fees & Salary Calculation", "Fee management & staff payout calculations", "nav_page_31"),
        AttentionItem("Publish Program Announcement", "Create, schedule & publish academy programs", "add_announcement"),
        AttentionItem("View Class Schedule & Timetable", "Academy class schedule and studio availability", "nav_schedule")
    ),
    val recitalNotice: String = "Loading latest academy program...",
    val selectedTab: AdminTab = AdminTab.OVERVIEW,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val navigationEvent: AdministratorDashboardNavigationEvent = AdministratorDashboardNavigationEvent.None
)
