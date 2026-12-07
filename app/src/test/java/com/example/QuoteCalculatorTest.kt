package com.example

import com.example.model.ConditionOption
import com.example.model.QuoteAddon
import com.example.model.QuoteCalculator
import com.example.model.QuoteInput
import com.example.model.ScheduleDate
import com.example.model.ServiceType
import com.example.model.StoriesOption
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class QuoteCalculatorTest {

    @Test
    fun defaultInputMatchesReferenceFormula() {
        val result = QuoteCalculator.calculate(QuoteInput())
        // base = 75 + 36 + 50 + 0 = 161; scaled = 177.1; +20 stair = 197.1 -> nearest $5 = $195
        assertEquals(161, result.baseCore)
        assertEquals(195, result.total)
        assertEquals(4.1, result.estimatedHours, 0.01)
        assertEquals(48, result.effectiveHourlyRate)
        assertFalse(result.showOngoingBiweekly)
        assertEquals(
            "Hi! Based on a 2-story, 3 bed / 2 bath home, your estimated flat rate for a Bi-Weekly Maintenance is $195 (all supplies & equipment included). Let me know if you'd like to lock in a date!",
            result.clientMessage
        )
        // 4.1 hrs = 246 mins -> rounded up to nearest 30 mins = 270 mins (4.5 hrs)
        assertEquals(270, result.calendarEvent.durationMinutes)
        assertEquals("FREQ=WEEKLY;INTERVAL=2", result.calendarEvent.rrule)
    }

    @Test
    fun deepCleanIncludesOngoingBiweeklyRateInMessageAndCalendar() {
        val input = QuoteInput(
            clientName = "Sarah M.",
            serviceType = ServiceType.DEEP,
            bedrooms = 3,
            fullBaths = 2,
            halfBaths = 1,
            stories = StoriesOption.TWO_STORY,
            condition = ConditionOption.MODERATE,
            selectedAddons = setOf(QuoteAddon.FRIDGE, QuoteAddon.PETS, QuoteAddon.WINDOWS),
            jobDate = ScheduleDate(year = 2026, month = 12, dayOfMonth = 15),
            startHour = 9,
            startMinute = 0,
            jobAddress = "1234 Sage St, Reno, NV",
            entryNotes = "Lockbox #4821"
        )
        val result = QuoteCalculator.calculate(input)
        // base = 173; scaled = 311.4; addons = 25 + 20 + 45 + 30 + 75 = 195; raw = 506.4 -> $505
        assertEquals(505, result.total)
        assertEquals(240, result.ongoingBiweekly)
        assertTrue(result.showOngoingBiweekly)
        assertTrue(result.clientMessage.startsWith("Hi Sarah M.! Based on a 2-story, 3 bed / 2.5 bath home"))
        assertTrue(result.clientMessage.contains("First-Time Deep Clean is $505"))
        assertTrue(result.clientMessage.contains("ongoing bi-weekly maintenance would be $240/visit."))

        val event = result.calendarEvent
        assertEquals("House Cleaning: Sarah M. ($505 - First-Time Deep Clean)", event.title)
        assertEquals("1234 Sage St, Reno, NV", event.location)
        assertNull(event.rrule)
        assertTrue(event.description.contains("Add-Ons: Inside Fridge, Interior Windows, Heavy Pet Hair"))
        assertTrue(event.description.contains("Access / Notes: Lockbox #4821"))
        assertTrue(event.description.contains("Follow-Up Bi-Weekly Rate: $240/visit"))
        assertTrue(event.googleCalendarWebUrl.contains("20261215T090000"))
        assertFalse(event.googleCalendarWebUrl.contains("&recur="))
    }

    @Test
    fun recurringWeeklyCalendarUrlIncludesRrule() {
        val input = QuoteInput(
            clientName = "Alex",
            serviceType = ServiceType.WEEKLY,
            jobDate = ScheduleDate(year = 2026, month = 12, dayOfMonth = 10),
            startHour = 13,
            startMinute = 30
        )
        val result = QuoteCalculator.calculate(input)
        assertEquals("FREQ=WEEKLY", result.calendarEvent.rrule)
        assertTrue(result.calendarEvent.googleCalendarWebUrl.contains("recur=RRULE%3AFREQ%3DWEEKLY"))
        assertTrue(result.calendarEvent.googleCalendarWebUrl.contains("20261210T133000"))
    }

    @Test
    fun minimumQuoteFloorIsEnforced() {
        val input = QuoteInput(
            serviceType = ServiceType.WEEKLY,
            bedrooms = 0,
            fullBaths = 0,
            halfBaths = 0,
            stories = StoriesOption.ONE_STORY,
            condition = ConditionOption.LIGHT,
            selectedAddons = setOf(QuoteAddon.CLIENT_SUPPLIES)
        )
        val result = QuoteCalculator.calculate(input)
        // raw = 75 - 15 = 60 -> clamped to $100 minimum
        assertEquals(100, result.total)
    }
}
