package com.simats.nritahub.ui.notifications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.nritahub.data.repository.AnnouncementRepository
import com.simats.nritahub.data.repository.AuthRepository
import com.simats.nritahub.data.repository.FeeRepository
import com.simats.nritahub.data.repository.HomeworkRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class NotificationsViewModel(
    private val authRepository: AuthRepository = AuthRepository(),
    private val homeworkRepository: HomeworkRepository = HomeworkRepository(),
    private val feeRepository: FeeRepository = FeeRepository(),
    private val announcementRepository: AnnouncementRepository = AnnouncementRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(NotificationsUiState())
    val uiState: StateFlow<NotificationsUiState> = _uiState.asStateFlow()

    init {
        loadNotifications()
    }

    fun loadNotifications() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            coroutineScope {
                val profileDeferred = async { authRepository.fetchProfile() }
                val homeworkDeferred = async { homeworkRepository.listHomework() }
                val submissionsDeferred = async { homeworkRepository.listSubmissions() }
                val feesDeferred = async { feeRepository.listFees(type = "student_fee") }
                val eventsDeferred = async { announcementRepository.listAnnouncements(status = "Active") }

                val profile = profileDeferred.await().getOrNull()
                val homework = homeworkDeferred.await().getOrNull()?.homework.orEmpty()
                val submissions = submissionsDeferred.await().getOrNull()?.submissions.orEmpty()
                val feesResp = feesDeferred.await().getOrNull()
                val fees = feesResp?.studentFees?.ifEmpty { feesResp.records }.orEmpty()
                val announcements = eventsDeferred.await().getOrNull()?.announcements.orEmpty()

                val items = mutableListOf<NotificationItem>()

                // 1. Enrolled batch schedule reminders
                profile?.enrolledBatches.orEmpty().forEach { batch ->
                    val timing = listOfNotNull(batch.startTime, batch.endTime)
                        .filter { !it.isNullOrBlank() }
                        .joinToString(" – ")
                    items.add(
                        NotificationItem(
                            id = "batch_${batch.batchId}",
                            categoryBadge = "CLASS",
                            title = "${batch.batchName ?: "Class"} Schedule",
                            body = listOfNotNull(
                                batch.days?.takeIf { it.isNotBlank() },
                                timing.takeIf { it.isNotBlank() },
                                batch.studio?.takeIf { it.isNotBlank() }
                            ).joinToString(" · ").ifBlank { "Enrolled class session active." },
                            timestampText = batch.instructorName?.let { "Instructor: $it" } ?: "Batch Schedule",
                            isUnread = false,
                            category = NotificationCategory.CLASSES
                        )
                    )
                }

                // 2. Unsubmitted / pending homework items
                homework.filter { it.isSubmitted != true }.forEach { hw ->
                    items.add(
                        NotificationItem(
                            id = "hw_${hw.id}",
                            categoryBadge = "PRACTICE",
                            title = "${hw.instructorName ?: "Instructor"} assigned ${hw.title}",
                            body = listOfNotNull(
                                hw.topic?.takeIf { it.isNotBlank() },
                                hw.dueDate?.takeIf { it.isNotBlank() }?.let { "Due $it" }
                            ).joinToString(" · ").ifBlank { hw.description ?: "New practice assignment." },
                            timestampText = "Pending submission · Unread",
                            isUnread = true,
                            category = NotificationCategory.PRACTICE
                        )
                    )
                }

                // 3. Published instructor feedback on submissions
                submissions.filter {
                    it.hasReview == true || (!it.feedback.isNullOrBlank() && it.status.equals("Reviewed", ignoreCase = true))
                }.forEach { sub ->
                    val cleanFeedback = sub.feedback.orEmpty().substringBefore("[AI-Observed").trim()
                    items.add(
                        NotificationItem(
                            id = "rev_${sub.id}",
                            categoryBadge = "FEEDBACK",
                            title = "Review for ${sub.topic}",
                            body = "${sub.reviewerName ?: "Instructor"}: \"$cleanFeedback\"",
                            timestampText = "${sub.reviewedAt ?: sub.submittedAt} · Read",
                            isUnread = false,
                            category = NotificationCategory.PRACTICE
                        )
                    )
                }

                // 4. Unpaid or overdue fee invoices
                fees.filter { !it.isPaid && !it.status.equals("paid", ignoreCase = true) }.forEach { fee ->
                    items.add(
                        NotificationItem(
                            id = "fee_${fee.id}",
                            categoryBadge = "FEES",
                            title = "${fee.title ?: "Fee Due"} (${fee.status})",
                            body = "${fee.amount}${fee.dueDate?.let { " · Due $it" } ?: ""}",
                            timestampText = "Action required · Unread",
                            isUnread = true,
                            category = NotificationCategory.FEES
                        )
                    )
                }

                // 5. Academy upcoming events / announcements
                announcements.take(3).forEach { ann ->
                    items.add(
                        NotificationItem(
                            id = "ann_${ann.id}",
                            categoryBadge = "ACADEMY",
                            title = ann.title,
                            body = ann.body,
                            timestampText = listOfNotNull(ann.eventDate, ann.venue).joinToString(" · ").ifBlank { "Academy Update" },
                            isUnread = false,
                            category = NotificationCategory.ALL
                        )
                    )
                }

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        unreadCount = items.count { n -> n.isUnread },
                        notifications = items
                    )
                }
            }
        }
    }

    fun onCategorySelected(category: NotificationCategory) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun markAllAsRead() {
        _uiState.update { currentState ->
            val readNotifications = currentState.notifications.map {
                it.copy(
                    isUnread = false,
                    timestampText = it.timestampText.replace("Unread", "Read")
                )
            }
            currentState.copy(
                unreadCount = 0,
                notifications = readNotifications
            )
        }
    }

    fun onNotificationClicked(item: NotificationItem) {
        _uiState.update { currentState ->
            val updated = currentState.notifications.map {
                if (it.id == item.id) it.copy(isUnread = false, timestampText = it.timestampText.replace("Unread", "Read")) else it
            }
            val newUnread = updated.count { it.isUnread }
            currentState.copy(
                unreadCount = newUnread,
                notifications = updated,
                navigationEvent = NotificationsNavigationEvent.NotificationClicked(item)
            )
        }
    }

    fun onBackClicked() {
        _uiState.update { it.copy(navigationEvent = NotificationsNavigationEvent.NavigateBack) }
    }

    fun onNavigationHandled() {
        _uiState.update { it.copy(navigationEvent = NotificationsNavigationEvent.None) }
    }
}
