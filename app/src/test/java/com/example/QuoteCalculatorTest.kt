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
        assertFalse(result.isWalkthrough)
        assertEquals(161, result.baseCore)
        assertEquals(195, result.total)
        assertEquals(4.1, result.estimatedHours, 0.01)
        assertEquals(48, result.effectiveHourlyRate)
        assertFalse(result.showOngoingBiweekly)
        assertEquals(
            "Hi! Based on a 2-floor, 3 bed / 2 bath home, your estimated flat rate for a Bi-Weekly Cleaning is $195 (all supplies & equipment included). Let me know if you'd like to lock in a date!",
            result.clientMessage
        )
        assertEquals(270, result.calendarEvent.durationMinutes)
        assertEquals("FREQ=WEEKLY;INTERVAL=2", result.calendarEvent.rrule)
    }

    @Test
    fun freeWalkthroughBlocksOneHourAndProvidesBiweeklyBallpark() {
        val input = QuoteInput(
            clientName = "Megan",
            clientPhone = "775-555-0192",
            serviceType = ServiceType.WALKTHROUGH,
            bedrooms = 3,
            fullBaths = 2,
            halfBaths = 0,
            stories = StoriesOption.TWO_STORY,
            jobDate = ScheduleDate(2026, 12, 12),
            startHour = 10,
            startMinute = 0,
            jobAddress = "1234 Sage St, Reno, NV",
            entryNotes = "Side gate unlocked"
        )
        val result = QuoteCalculator.calculate(input)
        assertTrue(result.isWalkthrough)
        assertEquals(0, result.total)
        assertEquals(1.0, result.estimatedHours, 0.01)
        assertEquals(195, result.ongoingBiweekly)
        assertEquals(60, result.calendarEvent.durationMinutes)
        assertNull(result.calendarEvent.rrule)
        assertEquals("Walkthrough: Megan (FREE 1-Hr Meeting)", result.calendarEvent.title)
        assertTrue(result.clientMessage.contains("Hi Megan!"))
        assertTrue(result.clientMessage.contains("free 1-hour house cleaning walkthrough"))
        assertTrue(result.clientMessage.contains("1234 Sage St, Reno, NV"))
        assertTrue(result.calendarEvent.description.contains("Phone: 775-555-0192"))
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
        assertEquals(505, result.total)
        assertEquals(240, result.ongoingBiweekly)
        assertTrue(result.showOngoingBiweekly)
        assertTrue(result.clientMessage.startsWith("Hi Sarah M.! Based on a 2-floor, 3 bed / 2.5 bath home"))
        assertTrue(result.clientMessage.contains("First-Time Deep Clean is $505"))
        assertTrue(result.clientMessage.contains("ongoing bi-weekly cleaning would be $240/visit."))

        val event = result.calendarEvent
        assertEquals("House Cleaning: Sarah M. ($505 - First-Time Deep Clean)", event.title)
        assertEquals("1234 Sage St, Reno, NV", event.location)
        assertNull(event.rrule)
        assertTrue(event.description.contains("Extra Tasks: Inside Fridge, Inside Windows, Heavy Pet Hair"))
        assertTrue(event.description.contains("Notes: Lockbox #4821"))
        assertTrue(event.description.contains("Follow-Up Bi-Weekly Rate: $240/visit"))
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
        assertEquals(100, result.total)
    }
}
