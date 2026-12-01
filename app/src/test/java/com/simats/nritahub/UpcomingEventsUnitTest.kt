package com.simats.nritahub

import com.google.gson.Gson
import com.simats.nritahub.data.remote.dto.AnnouncementItemDto
import com.simats.nritahub.data.remote.dto.AnnouncementsListResponse
import com.simats.nritahub.ui.events.EventsAnnouncementsUiState
import com.simats.nritahub.ui.events.filterUpcomingPublishedEvents
import com.simats.nritahub.ui.events.parseEventDateMillis
import com.simats.nritahub.ui.home.StudentHomeUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UpcomingEventsUnitTest {

    private val gson = Gson()

    @Test
    fun testStudentHomeUiStateUsesUpcomingEventsInsteadOfOutdatedAnnouncement() {
        val state = StudentHomeUiState()
        assertEquals("UPCOMING EVENTS", state.upcomingEventsHeading)
        assertEquals(
            "Stay updated with upcoming academy programmes, performances, workshops and registrations.",
            state.upcomingEventsDescription
        )
        assertFalse(state.upcomingEventsHeading.contains("Autumn", ignoreCase = true))
        assertFalse(state.upcomingEventsDescription.contains("18 Oct", ignoreCase = true))
    }

    @Test
    fun testEventsAnnouncementsUiStateHasNoHardcodedSampleEvents() {
        val state = EventsAnnouncementsUiState()
        assertEquals("Upcoming Events", state.title)
        assertTrue(state.events.isEmpty())
    }

    @Test
    fun testFilterUpcomingPublishedEventsExcludesExpiredAndUnpublished() {
        val today = parseEventDateMillis("30 Nov 2026")!!
        val items = listOf(
            AnnouncementItemDto(
                id = 1,
                title = "Autumn Recital 2026",
                body = "Expired October event",
                eventDate = "18 Oct 2026"
            ),
            AnnouncementItemDto(
                id = 2,
                title = "Workshop on Navarasas",
                body = "Expired November event",
                eventDate = "20 Nov 2026"
            ),
            AnnouncementItemDto(
                id = 3,
                title = "Draft Future Event",
                body = "Should stay hidden when draft",
                eventDate = "15 Dec 2026",
                status = "Draft"
            ),
            AnnouncementItemDto(
                id = 4,
                title = "Unpublished Event",
                body = "Should stay hidden when unpublished",
                eventDate = "18 Dec 2026",
                isPublished = false
            ),
            AnnouncementItemDto(
                id = 5,
                title = "Winter Showcase",
                body = "Later upcoming event",
                eventDate = "20 Dec 2026",
                authorName = "Dr. Rukmini Devi"
            ),
            AnnouncementItemDto(
                id = 6,
                title = "Today Academy Assembly",
                body = "Same-day upcoming event",
                eventDate = "30 Nov 2026",
                registrationInfo = "Open to enrolled students",
                status = "Published"
            )
        )

        val upcoming = filterUpcomingPublishedEvents(items, todayStartMillis = today)
        assertEquals(2, upcoming.size)
        assertEquals("Today Academy Assembly", upcoming[0].title)
        assertEquals("Open to enrolled students", upcoming[0].registrationInfo)
        assertEquals("Published", upcoming[0].status)
        assertEquals("Winter Showcase", upcoming[1].title)
        assertNull(upcoming[1].registrationInfo)
        assertEquals("Dr. Rukmini Devi", upcoming[1].authorName)
    }

    @Test
    fun testAnnouncementsListResponseParsing() {
        val json = """
            {
                "success": true,
                "message": "Announcements fetched successfully.",
                "count": 1,
                "announcements": [
                    {
                        "id": 4,
                        "title": "Margazhi Lec-Dem",
                        "body": "Lecture demonstration on Korvais.",
                        "event_date": "14 Dec 2026",
                        "created_by": 10,
                        "author_name": "Dr. Rukmini Devi"
                    }
                ]
            }
        """.trimIndent()

        val parsed = gson.fromJson(json, AnnouncementsListResponse::class.java)
        assertTrue(parsed.success)
        assertEquals(1, parsed.announcements.size)
        assertEquals("14 Dec 2026", parsed.announcements[0].eventDate)
        assertNotNull(parseEventDateMillis(parsed.announcements[0].eventDate))
    }
}
