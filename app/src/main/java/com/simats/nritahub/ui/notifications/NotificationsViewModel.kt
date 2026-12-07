package com.simats.nritahub.ui.notifications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.nritahub.data.remote.dto.NotificationDto
import com.simats.nritahub.data.repository.NotificationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class NotificationsViewModel(
    private val notificationRepository: NotificationRepository = NotificationRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(NotificationsUiState())
    val uiState: StateFlow<NotificationsUiState> = _uiState.asStateFlow()

    fun loadNotifications() {
        if (_uiState.value.isLoading) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = notificationRepository.listNotifications()
            result.onSuccess { response ->
                val mapped = response.notifications.map { it.toUiItem() }
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = null,
                        unreadCount = response.unreadCount,
                        notifications = mapped
                    )
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = error.localizedMessage ?: "Failed to load notifications."
                    )
                }
            }
        }
    }

    fun onCategorySelected(category: NotificationCategory) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun markAllAsRead() {
        val current = _uiState.value
        if (current.isUpdating) return
        val hasUnread = current.unreadCount > 0 || current.notifications.any { it.isUnread }
        if (!hasUnread) return

        _uiState.update { it.copy(isUpdating = true, errorMessage = null) }

        viewModelScope.launch {
            val result = notificationRepository.markAllRead()
            result.onSuccess { resp ->
                _uiState.update { state ->
                    val readNotifications = state.notifications.map {
                        it.copy(
                            isUnread = false,
                            timestampText = it.timestampText.replace("Unread", "Read")
                        )
                    }
                    state.copy(
                        isUpdating = false,
                        errorMessage = null,
                        unreadCount = resp.unreadCount,
                        notifications = readNotifications
                    )
                }
            }.onFailure { err ->
                _uiState.update { state ->
                    state.copy(
                        isUpdating = false,
                        errorMessage = err.localizedMessage ?: "Could not mark notifications as read. Please try again."
                    )
                }
            }
        }
    }

    fun onNotificationClicked(item: NotificationItem) {
        if (_uiState.value.isUpdating) return

        if (item.numericId > 0 && item.isUnread) {
            _uiState.update { it.copy(isUpdating = true, errorMessage = null) }
            viewModelScope.launch {
                val res = notificationRepository.markRead(item.numericId)
                res.onSuccess { resp ->
                    _uiState.update { state ->
                        val updated = state.notifications.map {
                            if (it.id == item.id) {
                                it.copy(
                                    isUnread = false,
                                    timestampText = it.timestampText.replace("Unread", "Read")
                                )
                            } else {
                                it
                            }
                        }
                        state.copy(
                            isUpdating = false,
                            errorMessage = null,
                            unreadCount = resp.unreadCount,
                            notifications = updated,
                            navigationEvent = NotificationsNavigationEvent.NotificationClicked(item)
                        )
                    }
                }.onFailure { err ->
                    _uiState.update { state ->
                        state.copy(
                            isUpdating = false,
                            errorMessage = err.localizedMessage ?: "Could not mark notification as read. Please try again."
                        )
                    }
                }
            }
        } else {
            _uiState.update {
                it.copy(navigationEvent = NotificationsNavigationEvent.NotificationClicked(item))
            }
        }
    }

    fun onBackClicked() {
        _uiState.update { it.copy(navigationEvent = NotificationsNavigationEvent.NavigateBack) }
    }

    fun onNavigationHandled() {
        _uiState.update { it.copy(navigationEvent = NotificationsNavigationEvent.None) }
    }

    private fun NotificationDto.toUiItem(): NotificationItem {
        val uiCat = when (category.uppercase().trim()) {
            "CLASSES" -> NotificationCategory.CLASSES
            "PRACTICE" -> NotificationCategory.PRACTICE
            "FEES" -> NotificationCategory.FEES
            "PROGRAMS" -> NotificationCategory.PROGRAMS
            else -> NotificationCategory.ALL
        }
        val badge = when (type.lowercase().trim()) {
            "ai_completed", "ai_failed" -> "AI EVAL"
            "ai_feedback_approved", "instructor_feedback" -> "FEEDBACK"
            "homework_assigned", "homework_deadline" -> "HOMEWORK"
            "homework_submitted", "video_uploaded" -> "SUBMISSION"
            "fee_due", "fee_overdue", "fee_overdue_alert", "fee_alert", "fee_cycle_generated" -> "FEES"
            "payment_confirmation", "fee_payment_confirmed" -> "PAYMENT"
            "program_announcement" -> "PROGRAM"
            "attendance_alert" -> "ATTENDANCE"
            "schedule_change", "batch_assignment", "batch_assigned", "student_assigned" -> "BATCH"
            "new_account" -> "ACCOUNT"
            else -> category.uppercase().ifBlank { "ALERT" }
        }
        return NotificationItem(
            id = "n_$id",
            categoryBadge = badge,
            title = title,
            body = body,
            timestampText = timestampText?.takeIf { it.isNotBlank() }
                ?: if (!isRead) "Unread" else "Read",
            isUnread = !isRead,
            category = uiCat,
            numericId = id,
            type = type,
            referenceType = referenceType,
            referenceId = referenceId,
            batchId = batchId,
            recipientRole = recipientRole
        )
    }
}
