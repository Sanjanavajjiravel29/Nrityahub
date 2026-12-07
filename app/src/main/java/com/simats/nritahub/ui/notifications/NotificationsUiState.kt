package com.simats.nritahub.ui.notifications

enum class NotificationCategory { ALL, CLASSES, PRACTICE, FEES, PROGRAMS }

data class NotificationItem(
    val id: String,
    val categoryBadge: String,
    val title: String,
    val body: String,
    val timestampText: String,
    val isUnread: Boolean,
    val category: NotificationCategory,
    val numericId: Int = 0,
    val type: String = "",
    val referenceType: String? = null,
    val referenceId: Int? = null,
    val batchId: Int? = null,
    val recipientRole: String = ""
)

sealed interface NotificationsNavigationEvent {
    data object None : NotificationsNavigationEvent
    data object NavigateBack : NotificationsNavigationEvent
    data class NotificationClicked(val notification: NotificationItem) : NotificationsNavigationEvent
}

data class NotificationsUiState(
    val headerNumber: String = "21",
    val title: String = "Stay in the rhythm",
    val unreadCount: Int = 0,
    val selectedCategory: NotificationCategory = NotificationCategory.ALL,
    val notifications: List<NotificationItem> = emptyList(),
    val isLoading: Boolean = false,
    val isUpdating: Boolean = false,
    val errorMessage: String? = null,
    val navigationEvent: NotificationsNavigationEvent = NotificationsNavigationEvent.None
)
