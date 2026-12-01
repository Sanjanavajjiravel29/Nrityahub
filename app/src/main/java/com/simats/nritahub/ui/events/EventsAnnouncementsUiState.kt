package com.simats.nritahub.ui.events

sealed interface EventsAnnouncementsNavigationEvent {
    data object None : EventsAnnouncementsNavigationEvent
    data object NavigateBack : EventsAnnouncementsNavigationEvent
}

data class UpcomingEventItem(
    val id: Int,
    val title: String,
    val eventDate: String,
    val description: String,
    val registrationInfo: String? = null,
    val status: String? = null,
    val authorName: String? = null
)

data class EventsAnnouncementsUiState(
    val headerNumber: String = "19",
    val title: String = "Upcoming Events",
    val subtitle: String = "Academy programmes, performances, workshops and notices published by your administration.",
    val events: List<UpcomingEventItem> = emptyList(),
    val timeZoneFooter: String = "All academy event dates are in India Standard Time.",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val navigationEvent: EventsAnnouncementsNavigationEvent = EventsAnnouncementsNavigationEvent.None
)
