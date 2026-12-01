package com.simats.nritahub.ui.events

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.nritahub.data.remote.dto.AnnouncementItemDto
import com.simats.nritahub.data.repository.AnnouncementRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val INACTIVE_EVENT_STATUSES = setOf(
    "draft",
    "unpublished",
    "inactive",
    "archived",
    "cancelled",
    "canceled",
    "expired"
)

private val EVENT_DATE_PATTERNS = listOf(
    "d MMM yyyy",
    "dd MMM yyyy",
    "d MMMM yyyy",
    "dd MMMM yyyy",
    "yyyy-MM-dd",
    "dd-MM-yyyy",
    "dd/MM/yyyy",
    "MMM d, yyyy",
    "MMMM d, yyyy"
)

internal fun currentDayStartMillis(): Long {
    val cal = Calendar.getInstance()
    cal.set(Calendar.HOUR_OF_DAY, 0)
    cal.set(Calendar.MINUTE, 0)
    cal.set(Calendar.SECOND, 0)
    cal.set(Calendar.MILLISECOND, 0)
    return cal.timeInMillis
}

internal fun parseEventDateMillis(rawDate: String?): Long? {
    val trimmed = rawDate?.trim().orEmpty()
    if (trimmed.isEmpty()) return null

    for (pattern in EVENT_DATE_PATTERNS) {
        try {
            val sdf = SimpleDateFormat(pattern, Locale.ENGLISH).apply {
                isLenient = false
            }
            val parsed: Date = sdf.parse(trimmed) ?: continue
            val cal = Calendar.getInstance().apply {
                time = parsed
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            return cal.timeInMillis
        } catch (_: Exception) {
            // Try next supported date pattern
        }
    }
    return null
}

/**
 * Filters backend-published announcements/events so only active, non-expired
 * upcoming events with valid dates appear on the Student Upcoming Events screen.
 */
internal fun filterUpcomingPublishedEvents(
    items: List<AnnouncementItemDto>,
    todayStartMillis: Long = currentDayStartMillis()
): List<UpcomingEventItem> {
    return items.mapNotNull { item ->
        val title = item.title.trim()
        val body = item.body.trim()
        val rawDate = item.eventDate?.trim().orEmpty()

        if (title.isEmpty() || body.isEmpty() || rawDate.isEmpty()) return@mapNotNull null
        if (item.isPublished == false) return@mapNotNull null

        val statusClean = item.status?.trim()?.takeIf { it.isNotEmpty() }
        if (statusClean != null && statusClean.lowercase(Locale.ENGLISH) in INACTIVE_EVENT_STATUSES) {
            return@mapNotNull null
        }

        val eventMillis = parseEventDateMillis(rawDate) ?: return@mapNotNull null
        if (eventMillis < todayStartMillis) return@mapNotNull null

        eventMillis to UpcomingEventItem(
            id = item.id,
            title = title,
            eventDate = rawDate,
            description = body,
            registrationInfo = item.registrationInfo?.trim()?.takeIf { it.isNotEmpty() },
            status = statusClean,
            authorName = item.authorName?.trim()?.takeIf { it.isNotEmpty() }
        )
    }
        .sortedBy { it.first }
        .map { it.second }
}

class EventsAnnouncementsViewModel(
    private val announcementRepository: AnnouncementRepository = AnnouncementRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(EventsAnnouncementsUiState())
    val uiState: StateFlow<EventsAnnouncementsUiState> = _uiState.asStateFlow()

    init {
        loadUpcomingEvents()
    }

    fun loadUpcomingEvents() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = announcementRepository.listAnnouncements()
            result.onSuccess { response ->
                val upcoming = filterUpcomingPublishedEvents(response.announcements)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = null,
                        events = upcoming
                    )
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = error.localizedMessage ?: "Failed to load upcoming events."
                    )
                }
            }
        }
    }

    fun onBackClicked() {
        _uiState.update { it.copy(navigationEvent = EventsAnnouncementsNavigationEvent.NavigateBack) }
    }

    fun onNavigationHandled() {
        _uiState.update { it.copy(navigationEvent = EventsAnnouncementsNavigationEvent.None) }
    }
}
